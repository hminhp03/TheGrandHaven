# Coding Convention — The Grand Haven (SWP391-HOS-03 · FAL26-G4)

**Version:** 2.2
**Date:** 2026-10-07
**Áp dụng cho:** Toàn bộ source code trong `05-Development/`
**Schema tham chiếu:** `03-Design/Database/resort.sql` — 31 bảng, snake_case
**Kiến trúc gốc:** [ADR-001 — MVC Pattern](./ADR-001_MVC-Pattern.md)
**Đối tượng đọc:** Tất cả thành viên nhóm (kể cả người chưa quen viết code)
**Chuẩn tham chiếu:**
- [Oracle — Java Code Conventions](https://www.oracle.com/java/technologies/javase/codeconventions-introduction.html)
- [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- [Jakarta EE Servlet Specification](https://jakarta.ee/specifications/servlet/)
- [Oracle — DAO Design Pattern](https://www.oracle.com/java/technologies/data-access-object.html)

---

## CHANGELOG

| Ngày | Người thực hiện | Nội dung thay đổi |
|------|-----------------|-------------------|
| 2026-09-30 | AI Assistant — Role: SA | v1.0 — Tạo lần đầu |
| 2026-09-30 | AI Assistant — Role: SA | v2.0 — Sửa theo chuẩn quốc tế: đồng bộ tên bảng/cột với `resort.sql`, thêm DTO layer, thêm Interface cho DAO/Service, thêm Error Handling convention, thêm Logging convention |
| 2026-10-01 | Đức Cảnh | v2.1 — Đồng bộ lại với schema mới `03-Design/Database/resort.sql` (31 bảng, snake_case số ít, do Gia Huy thay ngày 30/09): viết lại §5.1 và Phụ lục B (31 dòng), đảo lại §10.4 (bản cũ dạy ngược), chuyển ví dụ UC11 từ `SpaBookings` sang `spa_session`, sửa `BookingStatus` enum (DB lưu `Checked-In` có gạch nên `valueOf()` ném exception), sửa 2 link tuyệt đối `file:///d:/` thành link tương đối |
| 2026-10-07 | Đức Cảnh | v2.2 — Đồng bộ với ADR-001 quy tắc 7, 10 và spec M1: §6.7 bỏ `@WebFilter`, `AuthFilter` khai báo trong `web.xml` để cố định thứ tự `EncodingFilter → AuthFilter → CsrfFilter`; §6.1 thêm quy tắc khai báo URL bằng `@WebServlet` |

---

## Mục lục

1. [Triết lý: Code Truy vết (Traceable Code)](#1-triết-lý-code-truy-vết-traceable-code)
2. [Chuẩn quốc tế áp dụng — Tóm tắt](#2-chuẩn-quốc-tế-áp-dụng--tóm-tắt)
3. [Cấu trúc thư mục dự án](#3-cấu-trúc-thư-mục-dự-án)
4. [Quy ước đặt tên](#4-quy-ước-đặt-tên)
5. [Mapping: Bảng SQL → Class Java (đồng bộ resort.sql)](#5-mapping-bảng-sql--class-java-đồng-bộ-resortsql)
6. [Quy tắc từng Layer](#6-quy-tắc-từng-layer)
7. [Quy tắc Comment truy vết](#7-quy-tắc-comment-truy-vết)
8. [Quy tắc Error Handling & Logging](#8-quy-tắc-error-handling--logging)
9. [Quy tắc Bảo mật](#9-quy-tắc-bảo-mật)
10. [Quy tắc Database & SQL](#10-quy-tắc-database--sql)
11. [Quy tắc JSP (View)](#11-quy-tắc-jsp-view)
12. [Quy tắc CSS / JS / Assets](#12-quy-tắc-css--js--assets)
13. [Quy tắc Git](#13-quy-tắc-git)
14. [Checklist trước khi tạo Merge Request](#14-checklist-trước-khi-tạo-merge-request)
15. [Bảng tra cứu nhanh](#15-bảng-tra-cứu-nhanh)
16. [Phụ lục A — Ví dụ mẫu hoàn chỉnh](#phụ-lục-a--ví-dụ-mẫu-hoàn-chỉnh)
17. [Phụ lục B — Bảng mapping toàn bộ resort.sql](#phụ-lục-b--bảng-mapping-toàn-bộ-resortsql)

---

## 1. Triết lý: Code Truy vết (Traceable Code)

### Code truy vết là gì?

**Code truy vết** nghĩa là: bất kỳ ai (kể cả người không viết code) đều có thể **nhìn vào 1 file code và biết ngay:**
- File này phục vụ **Use Case nào?** (UC01–UC30)
- File này thực hiện **Business Rule nào?** (BR-01–BR-07)
- File này nằm ở **layer nào?** (Controller / Service / DAO / Model / View)
- Nếu có bug, cần sửa **ở file nào?**

### Tại sao cần code truy vết?

| Không có truy vết | Có truy vết |
|---|---|
| "Bug ở tính năng đặt spa" → tìm trong 50+ file | "Bug ở UC11" → tìm đúng 5 file: `SelectTreatmentServlet` → `SpaSessionService` → `SpaSessionDAO` → `SpaSession.java` → `spa-session.jsp` |
| "BR-03 phân quyền ở đâu?" → không biết | Grep `// BR-03` → ra ngay 2 chỗ: `AuthFilter` + DAO |
| Auditor hỏi "GDPR Article 7 được implement ở đâu?" → không trả lời được | Tìm `// BR-04` → ra `ConsentService.grantConsent()` |

### Nguyên tắc vàng

> **Mỗi dòng code tồn tại vì 1 lý do. Nếu không biết nó phục vụ UC hay BR nào — không viết.**

---

## 2. Chuẩn quốc tế áp dụng — Tóm tắt

> Dự án tuân thủ các chuẩn sau. Khi có mâu thuẫn, ưu tiên theo thứ tự từ trên xuống.

| # | Chuẩn | Phạm vi | Nguồn |
|---|-------|---------|-------|
| 1 | **Oracle Java Code Conventions** | Đặt tên class, method, biến, package, hằng số | Oracle (Sun Microsystems gốc) |
| 2 | **Google Java Style Guide** | Formatting, Javadoc, import order, indentation | google.github.io/styleguide |
| 3 | **Oracle DAO Pattern** | Tách Data Access thành Interface + Implementation | Oracle Java Blueprints |
| 4 | **Jakarta EE Servlet Spec** | Servlet, Filter, JSP, JSTL/EL | jakarta.ee |
| 5 | **Conventional Commits** | Tên commit message | conventionalcommits.org |

### Bảng tổng hợp quy tắc đặt tên (Oracle + Google)

| Loại | Quy tắc | Ví dụ đúng ✅ | Ví dụ sai ❌ | Chuẩn |
|------|---------|--------------|-------------|-------|
| **Class** | PascalCase, danh từ | `SpaSession`, `GuestProfile` | `spaSession`, `GUEST_PROFILE` | Oracle §9 |
| **Interface** | PascalCase, tính từ hoặc danh từ | `SpaSessionDao`, `Serializable` | `ISpaSessionDao`, `SpaSessionDAO_Interface` | Google §5.2.2 |
| **Method** | camelCase, động từ đầu | `findById()`, `createBooking()` | `FindById()`, `booking()` | Oracle §9 |
| **Variable** | camelCase, rõ nghĩa | `guestName`, `bookingId` | `gn`, `bId`, `x` | Oracle §9 |
| **Constant** | UPPER_SNAKE_CASE | `MAX_BOOKING_PER_DAY` | `maxBooking`, `MaxBooking` | Oracle §9 |
| **Package** | lowercase, không gạch | `com.grandhaven.controller.spa` | `com.GrandHaven.Controller` | JLS §6.1 |
| **Enum** | PascalCase, hằng UPPER | `BookingStatus.CONFIRMED` | `booking_status.confirmed` | Google §5.2.4 |

### Quy tắc viết tắt (Acronym) trong tên class

> **Google Java Style Guide §5.2.3**: Viết tắt cũng tuân theo PascalCase / camelCase, **không viết HOA toàn bộ**.

| Viết tắt | Dùng trong tên Class ✅ | Sai ❌ | Giải thích |
|----------|------------------------|--------|------------|
| DAO | `SpaSessionDao` | `SpaSessionDAO` | Google: acronym → viết như từ thường |
| DTO | `BookingDto` | `BookingDTO` | Tương tự |
| URL | `urlParser` | `URLParser` | camelCase: `url` viết thường |
| ID | `guestId` | `guestID` | camelCase: `id` viết thường |
| HTTP | `HttpServlet` | `HTTPServlet` | Java SDK cũng dùng `Http` |

> **Lưu ý cho dự án này:** Oracle DAO Pattern gốc dùng `DAO` (uppercase). Google Style dùng `Dao`. Cả hai đều được chấp nhận trong ngành. **Dự án The Grand Haven chọn `Dao`** (theo Google Style) để nhất quán với cách Java SDK đặt tên (`HttpServlet`, không phải `HTTPServlet`).

---

## 3. Cấu trúc thư mục dự án

```
05-Development/
├── Database/
│   └── resort.sql                              ← Schema (CHỈ ĐỌC, trừ khi được phép)
│
└── TheGrandHaven/                            ← Web Application root
    ├── src/
    │   └── java/
    │       └── com/grandhaven/                       ← Base package (reverse domain)
    │           │
    │           ├── controller/                 ← [Layer 1] Servlet — điều phối request
    │           │   ├── auth/                   ←   Module 1
    │           │   │   ├── LoginServlet.java
    │           │   │   ├── LogoutServlet.java
    │           │   │   └── RegisterServlet.java
    │           │   ├── booking/                ←   Module 2
    │           │   ├── spa/                    ←   Module 3
    │           │   ├── fnb/                    ←   Module 4
    │           │   ├── checkout/               ←   Module 5
    │           │   └── housekeeping/           ←   Module 6
    │           │
    │           ├── service/                    ← [Layer 2] Business Logic Interface
    │           │   ├── AuthService.java  ←   Interface
    │           │   ├── SpaSessionService.java ←   Interface
    │           │   ├── ConsentService.java ←   Interface
    │           │   └── impl/                   ←   Implementation
    │           │       ├── AuthServiceImpl.java
    │           │       ├── SpaSessionServiceImpl.java
    │           │       └── ConsentServiceImpl.java
    │           │
    │           ├── dao/                        ← [Layer 3] Data Access Interface
    │           │   ├── AccountDao.java   ←   Interface
    │           │   ├── SpaSessionDao.java ←   Interface
    │           │   ├── VillaDao.java     ←   Interface
    │           │   └── impl/                   ←   Implementation
    │           │       ├── AccountDaoImpl.java
    │           │       ├── SpaSessionDaoImpl.java
    │           │       └── VillaDaoImpl.java
    │           │
    │           ├── model/                      ← [Layer 4] Entity — mapping 1:1 với resort.sql
    │           │   ├── Account.java      ←   Bảng account
    │           │   ├── SpaSession.java   ←   Bảng spa_session
    │           │   ├── Villa.java        ←   Bảng villa
    │           │   ├── Booking.java      ←   Bảng booking
    │           │   └── ...
    │           │
    │           ├── dto/                        ← [Mới] Data Transfer Object
    │           │   ├── request/                ←   Dữ liệu từ form gửi lên
    │           │   │   ├── SpaSessionRequest.java
    │           │   │   └── LoginRequest.java
    │           │   └── response/               ←   Dữ liệu gửi về View
    │           │       ├── SpaSessionResponse.java
    │           │       └── InvoiceSummaryResponse.java
    │           │
    │           ├── filter/                     ← Servlet Filter
    │           │   ├── AuthFilter.java
    │           │   └── EncodingFilter.java
    │           │
    │           ├── util/                       ← Utility classes
    │           │   ├── DbContext.java    ←   Connection factory
    │           │   ├── EncryptionUtil.java ←   Mã hóa dữ liệu
    │           │   └── ValidationUtil.java
    │           │
    │           └── constant/                   ← [Mới] Hằng số, Enum
    │               ├── BookingStatus.java ←   Enum: PENDING, CONFIRMED...
    │               ├── VillaStatus.java
    │               └── RoleName.java
    │
    └── web/
        ├── WEB-INF/
        │   └── web.xml
        ├── assets/
        │   ├── css/
        │   ├── js/
        │   └── images/
        └── views/                              ← [Layer 5] JSP pages
            ├── common/                         ←   Header, footer, sidebar
            │   ├── header.jsp
            │   ├── footer.jsp
            │   └── sidebar.jsp
            ├── auth/
            ├── booking/
            ├── spa/
            ├── fnb/
            ├── checkout/
            └── housekeeping/
```

### Giải thích cấu trúc cho người mới

| Thư mục | Chứa gì | Ví von đời thật |
|---------|---------|-----------------|
| `controller/` | Servlet — nhận yêu cầu từ trình duyệt | Lễ tân tiếp nhận khách |
| `service/` | Interface + logic nghiệp vụ | Bản mô tả công việc + Quản lý thực hiện |
| `dao/` | Interface + đọc/ghi database | Bản mô tả thao tác kho + Thủ kho thực hiện |
| `model/` | Entity — đại diện bảng database | Hồ sơ gốc trong tủ |
| `dto/` | Dữ liệu truyền giữa các layer | Phiếu sao chép để chuyển đi |
| `filter/` | Chặn request không hợp lệ | Bảo vệ cửa |
| `util/` | Công cụ dùng chung | Hộp dụng cụ |
| `constant/` | Hằng số, danh sách trạng thái | Bảng mã quy ước |
| `views/` | Trang web hiển thị | Quầy khách nhìn thấy |

### Tại sao cần thêm DTO layer?

> **Vấn đề:** Model (Entity) map trực tiếp bảng database. Nếu gửi Entity ra View, có thể vô tình lộ cột nhạy cảm (PasswordHash, MedicalNotes...).
>
> **Giải pháp (chuẩn Enterprise):** Dùng DTO — chỉ chứa các field cần hiển thị/nhận vào. Service chịu trách nhiệm convert Entity ↔ DTO.

```
Browser → Controller → [Request DTO] → Service → DAO → [Entity] → Database
Browser ← View ←────── [Response DTO] ← Service ← DAO ← [Entity] ← Database
```

---

## 4. Quy ước đặt tên

### 4.1. Đặt tên file Java

| Layer | Quy tắc | Ví dụ | Chuẩn |
|-------|---------|-------|-------|
| **Controller** | `[Feature]Servlet.java` | `SelectTreatmentServlet.java` | Jakarta EE |
| **Service Interface** | `[Domain]Service.java` | `SpaSessionService.java` | Oracle DAO Pattern |
| **Service Impl** | `[Domain]ServiceImpl.java` | `SpaSessionServiceImpl.java` | Oracle DAO Pattern |
| **DAO Interface** | `[Entity]Dao.java` | `SpaSessionDao.java` | Google Style (PascalCase acronym) |
| **DAO Impl** | `[Entity]DaoImpl.java` | `SpaSessionDaoImpl.java` | Google Style |
| **Model (Entity)** | `[Table].java` (số ít) | `SpaSession.java` | Oracle (noun, singular) |
| **DTO Request** | `[Feature]Request.java` | `SpaSessionRequest.java` | Industry standard |
| **DTO Response** | `[Feature]Response.java` | `SpaSessionResponse.java` | Industry standard |
| **Enum** | `[Domain].java` | `BookingStatus.java` | Google §5.2.4 |
| **Filter** | `[Purpose]Filter.java` | `AuthFilter.java` | Jakarta EE |
| **Utility** | `[Purpose]Util.java` | `EncryptionUtil.java` | Oracle |

### 4.2. Đặt tên file JSP

| Quy tắc | Ví dụ | Chuẩn |
|---------|-------|-------|
| `kebab-case.jsp` (chữ thường, nối gạch) | `spa-session.jsp` | Industry standard |
| Đặt trong thư mục module | `views/spa/spa-session.jsp` | Jakarta EE |
| Trang danh sách: `[entity]-list.jsp` | `villa-list.jsp` | Convention |
| Trang chi tiết: `[entity]-detail.jsp` | `booking-detail.jsp` | Convention |
| Trang form tạo mới: `[entity]-create.jsp` | `booking-create.jsp` | Convention |
| Trang form chỉnh sửa: `[entity]-edit.jsp` | `booking-edit.jsp` | Convention |
| Component dùng chung: `_[name].jsp` | `_header.jsp`, `_sidebar.jsp` | Partial convention |

### 4.3. Đặt tên biến và method

| Loại | Quy tắc | Ví dụ đúng ✅ | Ví dụ sai ❌ | Chuẩn |
|------|---------|--------------|-------------|-------|
| Local variable | camelCase, rõ nghĩa | `guestName`, `bookingId` | `gn`, `bId`, `x` | Oracle §9 |
| Method | camelCase, động từ đầu | `findById()`, `createBooking()` | `FindById()`, `booking()` | Oracle §9 |
| Constant | UPPER_SNAKE_CASE | `MAX_BOOKING_PER_DAY` | `maxBooking` | Oracle §9 |
| Parameter | camelCase, rõ nghĩa | `spaServiceId` | `id`, `ssid` | Google §5.2.6 |
| Boolean | `is/has/can` + tính từ | `isActive`, `hasAllergy` | `active`, `allergyFlag` | JavaBeans spec |
| Collection | Danh từ số nhiều | `bookings`, `menuItems` | `bookingList`, `list` | Google Style |
| Package | lowercase, không gạch | `com.grandhaven.controller.spa` | `com.GrandHaven.Controller` | JLS §6.1 |
| URL mapping | lowercase, gạch ngang | `/spa/select-treatment` | `/SPA/SelectTreatment` | RESTful convention |

### 4.4. Đặt tên method theo chuẩn CRUD

> **Chuẩn Oracle DAO Pattern** — Thống nhất tên method cho toàn bộ DAO/Service:

| Thao tác | Tên method DAO | Tên method Service | Ví dụ |
|----------|---------------|-------------------|-------|
| Tạo mới | `insert(entity)` | `create[Entity](dto)` | `spaSessionDao.insert(spaSession)` |
| Đọc 1 record | `findById(id)` | `get[Entity]ById(id)` | `spaSessionDao.findById(5)` |
| Đọc danh sách | `findAll()` | `getAll[Entities]()` | `villaDao.findAll()` |
| Đọc có điều kiện | `findBy[Field](value)` | `get[Entities]By[Field](value)` | `spaSessionDao.findByBookingId(123)` |
| Cập nhật | `update(entity)` | `update[Entity](dto)` | `villaDao.update(villa)` |
| Xóa | `delete(id)` | `delete[Entity](id)` | `accountDao.delete(7)` |
| Đếm | `count()` | — | `spaSessionDao.count()` |
| Kiểm tra tồn tại | `existsById(id)` | — | `accountDao.existsById(3)` |

---

## 5. Mapping: Bảng SQL → Class Java (đồng bộ resort.sql)

> ⚠️ **QUAN TRỌNG — đã cập nhật theo schema mới ngày 01/10/2026:** file schema chuẩn là `03-Design/Database/resort.sql` (31 bảng). Nó dùng **snake_case số ít** cho tên bảng (`spa_session`, `guest_profile`) và **snake_case** cho tên cột (`room_booking_id`, `check_in_date`).
>
> Vì vậy tên bảng và tên class Java **không giống nhau**. Quy tắc chuyển đổi:
> - Bảng → class Model: snake_case → **PascalCase**, bỏ dấu `_` (`spa_session` → `SpaSession`).
> - Cột → field Java: snake_case → **camelCase**, bỏ dấu `_` (`therapist_account_id` → `therapistAccountId`).
> - Trong câu SQL thì **giữ nguyên snake_case**, vì đó là tên thật trong database.

### 5.1. Tên bảng SQL → Tên class Java

| Bảng trong `resort.sql` | Class Java (Model) | DAO Interface | DAO Impl | Giải thích |
|--------------------------|-------------------|---------------|----------|------------|
| `account` | `Account.java` | `AccountDao.java` | `AccountDaoImpl.java` | snake → Pascal, bỏ dấu `_` |
| `role` | `Role.java` | `RoleDao.java` | `RoleDaoImpl.java` | — |
| `account_role` | `AccountRole.java` | `AccountRoleDao.java` | `AccountRoleDaoImpl.java` | Bảng liên kết (PK ghép) |
| `guest_profile` | `GuestProfile.java` | `GuestProfileDao.java` | `GuestProfileDaoImpl.java` | — |
| `health_profile` | `HealthProfile.java` | `HealthProfileDao.java` | `HealthProfileDaoImpl.java` | Dữ liệu GB-03, mã hoá |
| `consent_record` | `ConsentRecord.java` | `ConsentRecordDao.java` | `ConsentRecordDaoImpl.java` | BR-04 |
| `audit_log` | `AuditLog.java` | `AuditLogDao.java` | `AuditLogDaoImpl.java` | — |
| `villa_category` | `VillaCategory.java` | `VillaCategoryDao.java` | `VillaCategoryDaoImpl.java` | — |
| `villa` | `Villa.java` | `VillaDao.java` | `VillaDaoImpl.java` | — |
| `spa_service` | `SpaService.java` | `SpaServiceDao.java` | `SpaServiceDaoImpl.java` | — |
| `treatment_room` | `TreatmentRoom.java` | `TreatmentRoomDao.java` | `TreatmentRoomDaoImpl.java` | — |
| `retreat_package` | `RetreatPackage.java` | `RetreatPackageDao.java` | `RetreatPackageDaoImpl.java` | — |
| `package_spa_inclusion` | `PackageSpaInclusion.java` | — | — | Bảng liên kết, dùng DAO cha |
| `booking` | `Booking.java` | `BookingDao.java` | `BookingDaoImpl.java` | — |
| `room_booking` | `RoomBooking.java` | `RoomBookingDao.java` | `RoomBookingDaoImpl.java` | — |
| `residence_declaration` | `ResidenceDeclaration.java` | `ResidenceDeclarationDao.java` | `ResidenceDeclarationDaoImpl.java` | BR-06, bảng MỚI |
| `spa_session` | `SpaSession.java` | `SpaSessionDao.java` | `SpaSessionDaoImpl.java` | Thay bảng `SpaBookings` cũ |
| `therapist_schedule` | `TherapistSchedule.java` | `TherapistScheduleDao.java` | `TherapistScheduleDaoImpl.java` | Bảng MỚI |
| `menu_item` | `MenuItem.java` | `MenuItemDao.java` | `MenuItemDaoImpl.java` | — |
| `daily_meal_order` | `DailyMealOrder.java` | `DailyMealOrderDao.java` | `DailyMealOrderDaoImpl.java` | PK là `meal_order_id` |
| `meal_order_item` | `MealOrderItem.java` | — | — | Dùng DAO cha |
| `extra_fb_order` | `ExtraFbOrder.java` | `ExtraFbOrderDao.java` | `ExtraFbOrderDaoImpl.java` | Bảng MỚI |
| `extra_fb_order_item` | `ExtraFbOrderItem.java` | — | — | Dùng DAO cha |
| `folio` | `Folio.java` | `FolioDao.java` | `FolioDaoImpl.java` | Thay `GuestFolios` + `Invoices` cũ |
| `folio_line_item` | `FolioLineItem.java` | `FolioLineItemDao.java` | `FolioLineItemDaoImpl.java` | Thay `FolioCharges` + `InvoiceItems` cũ |
| `payment` | `Payment.java` | `PaymentDao.java` | `PaymentDaoImpl.java` | — |
| `review` | `Review.java` | `ReviewDao.java` | `ReviewDaoImpl.java` | — |
| `cleaning_task` | `CleaningTask.java` | `CleaningTaskDao.java` | `CleaningTaskDaoImpl.java` | — |
| `minibar_consumption` | `MinibarConsumption.java` | `MinibarConsumptionDao.java` | `MinibarConsumptionDaoImpl.java` | — |
| `maintenance_report` | `MaintenanceReport.java` | `MaintenanceReportDao.java` | `MaintenanceReportDaoImpl.java` | — |
| `laundry_request` | `LaundryRequest.java` | `LaundryRequestDao.java` | `LaundryRequestDaoImpl.java` | — |

### 5.2. Tên cột SQL → Tên field Java

> **Quy tắc:** `resort.sql` dùng snake_case cho cột. Java field dùng camelCase (Oracle §9).
> Chuyển đổi: **bỏ dấu `_`, viết hoa chữ đầu của mọi từ từ thứ hai trở đi**.

| Cột trong `resort.sql` | Field trong Java | Kiểu Java | Giải thích |
|------------------------|-----------------|-----------|------------|
| `account_id` | `accountId` | `int` | snake → camel |
| `full_name` | `fullName` | `String` | snake → camel |
| `password_hash` | `passwordHash` | `String` | snake → camel |
| `is_active` | `isActive` | `boolean` | getter là `isActive()` |
| `check_in_date` | `checkInDate` | `LocalDate` | snake → camel |
| `created_at` | `createdAt` | `LocalDateTime` | snake → camel |
| `booking_status` | `bookingStatus` | `BookingStatus` (Enum) | Dùng Enum thay String |
| `total_price` | `totalPrice` | `BigDecimal` | Tiền tệ luôn dùng `BigDecimal` |
| `duration_minutes` | `durationMinutes` | `int` | snake → camel |
| `consent_given` | `consentGiven` | `boolean` | snake → camel |
| `therapist_account_id` | `therapistAccountId` | `int` | FK → `account`, không có bảng `staff_profile` |
| `id_data_encrypted` | `idDataEncrypted` | `String` | BR-06, luôn mã hoá |

### 5.3. Quy tắc kiểu dữ liệu SQL → Java

| SQL Server | Java | Ghi chú |
|------------|------|---------|
| `INT` | `int` (primitive) hoặc `Integer` (nullable) | Dùng `Integer` nếu cột cho phép NULL |
| `VARCHAR`, `NVARCHAR` | `String` | — |
| `BIT` | `boolean` / `Boolean` | — |
| `DATE` | `java.time.LocalDate` | ❌ Không dùng `java.util.Date` |
| `DATETIME2` | `java.time.LocalDateTime` | ❌ Không dùng `java.sql.Timestamp` |
| `DECIMAL(18,2)` | `java.math.BigDecimal` | ❌ **KHÔNG** dùng `double` cho tiền |

> ⚠️ **Quan trọng:** Trong convention v1.0, `price` dùng `double`. Điều này **vi phạm chuẩn quốc tế** vì `double` gây sai số khi tính tiền. Ví dụ: `0.1 + 0.2 = 0.30000000000000004`. **Luôn dùng `BigDecimal` cho tiền tệ.**

---

## 6. Quy tắc từng Layer

### 6.1. Controller (Servlet) — "Lễ tân"

**Được làm:**
- ✅ Nhận request, lấy parameter
- ✅ Validate input cơ bản (null, rỗng, định dạng)
- ✅ Kiểm tra session (đã login chưa?)
- ✅ Convert parameter → Request DTO
- ✅ Gọi Service method (qua interface)
- ✅ Set attribute vào request, forward/redirect đến JSP
- ✅ Ghi comment truy vết: `// UC-xx: [mô tả]`
- ✅ Khai báo URL bằng `@WebServlet("/...")` ngay trên class (KHÔNG khai báo lại trong `web.xml`)

**KHÔNG được làm:**
- ❌ Viết SQL hoặc import `java.sql.*`
- ❌ Gọi DAO trực tiếp (phải qua Service)
- ❌ Xử lý logic nghiệp vụ (if/else phức tạp)
- ❌ Tạo connection database
- ❌ Import Model (Entity) trực tiếp — dùng DTO

**Mẫu code Controller:**

```java
package com.grandhaven.controller.spa;

import com.grandhaven.dto.request.SpaSessionRequest;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.impl.SpaSessionServiceImpl;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.WebServlet;
import java.io.IOException;

/**
 * UC11 — Select Treatment & Slot.
 *
 * <p>Layer:   Controller
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11
 * <p>BR:      BR-01 (double-booking), BR-03 (RBAC)
 * <p>Actor:   Guest
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   Browser → [SelectTreatmentServlet]
 *           → SpaSessionService.createBooking()
 *           → SpaSessionDao.insert()
 *           → DB (spa_session)
 *   Browser ← spa-session-result.jsp
 * </pre>
 */
@WebServlet("/spa/select-treatment")
public class SelectTreatmentServlet extends HttpServlet {

    private final SpaSessionService spaSessionService = new SpaSessionServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // --- BƯỚC 1: Kiểm tra đăng nhập (BR-03: RBAC) ---
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // --- BƯỚC 2: Lấy dữ liệu từ form → Request DTO ---
        SpaSessionRequest bookingRequest = new SpaSessionRequest();
        bookingRequest.setSpaServiceId(
                Integer.parseInt(request.getParameter("spaServiceId")));
        bookingRequest.setStartTime(request.getParameter("startTime"));
        bookingRequest.setGuestProfileId(
                (int) session.getAttribute("guestProfileId"));

        // --- BƯỚC 3: Gọi Service qua Interface ---
        try {
            // UC11: Gọi service để đặt lịch spa
            SpaSessionResponse bookingResponse =
                    spaSessionService.createBooking(bookingRequest);

            request.setAttribute("booking", bookingResponse);
            request.setAttribute("message", "Đặt lịch thành công!");
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
        }

        // --- BƯỚC 4: Forward đến View ---
        request.getRequestDispatcher("/views/spa/spa-session-result.jsp")
               .forward(request, response);
    }
}
```

### 6.2. Service — "Quản lý" — Interface + Implementation

> **Chuẩn Oracle DAO Pattern & Google Style:** Tách Interface và Implementation.
> Service Interface không import bất kỳ thư viện framework nào — chỉ chứa method signature.

**Interface:**

```java
package com.grandhaven.service;

import com.grandhaven.dto.request.SpaSessionRequest;
import com.grandhaven.dto.response.SpaSessionResponse;
import java.util.List;

/**
 * Service Interface cho nghiệp vụ đặt lịch Spa.
 *
 * <p>UC áp dụng: UC11, UC12, UC13, UC14, UC15
 * <p>BR áp dụng: BR-01 (double-booking), BR-07 (guest folio)
 */
public interface SpaSessionService {

    SpaSessionResponse createBooking(SpaSessionRequest request) throws Exception;

    SpaSessionResponse getBookingById(int sessionId) throws Exception;

    List<SpaSessionResponse> getBookingsByGuest(int guestProfileId) throws Exception;

    void cancelBooking(int sessionId) throws Exception;
}
```

**Implementation:**

```java
package com.grandhaven.service.impl;

import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.dao.FolioLineItemDao;
import com.grandhaven.dao.impl.SpaSessionDaoImpl;
import com.grandhaven.dao.impl.FolioLineItemDaoImpl;
import com.grandhaven.dto.request.SpaSessionRequest;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.model.SpaSession;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.util.DbContext;
import java.sql.Connection;

/**
 * Implementation của SpaSessionService.
 *
 * <p>Layer:   Service
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>UC:      UC11–UC15
 * <p>BR:      BR-01 (double-booking), BR-07 (guest folio)
 */
public class SpaSessionServiceImpl implements SpaSessionService {

    private final SpaSessionDao spaSessionDao = new SpaSessionDaoImpl();
    private final FolioLineItemDao folioLineItemDao = new FolioLineItemDaoImpl();

    /**
     * UC11 — Đặt lịch spa cho khách.
     *
     * <p>TRUY VẾT:
     * <ul>
     *   <li>BR-01 → Kiểm tra therapist + room đều trống, lock trong cùng transaction
     *   <li>BR-07 → Ghi charge vào guest folio
     * </ul>
     */
    @Override
    public SpaSessionResponse createBooking(SpaSessionRequest request)
            throws Exception {

        Connection conn = null;
        try {
            conn = DbContext.getConnection();
            conn.setAutoCommit(false);

            // BR-01: Tìm slot trống + lock tránh double-booking
            SpaSession spaSession = spaSessionDao.findAndLockAvailableSlot(
                    conn,
                    request.getSpaServiceId(),
                    request.getStartTime()
            );

            if (spaSession == null) {
                throw new IllegalStateException(
                        "Không còn slot trống. Vui lòng chọn thời gian khác.");
            }

            // UC11: Tạo booking record
            spaSession.setBookingId(request.getBookingId());
            spaSession.setStatus("SCHEDULED");
            spaSessionDao.insert(conn, spaSession);

            // BR-07: Ghi khoản phí vào guest folio
            folioLineItemDao.addCharge(conn, request.getBookingId(),
                    "SPA", spaSession.getPrice());

            conn.commit();

            // Convert Entity → Response DTO
            return toResponse(spaSession);

        } catch (Exception e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }

    /** Convert Entity → Response DTO (không gửi toàn bộ Entity ra View). */
    private SpaSessionResponse toResponse(SpaSession entity) {
        SpaSessionResponse dto = new SpaSessionResponse();
        dto.setSessionId(entity.getSessionId());
        dto.setStartTime(entity.getStartTime());
        dto.setEndTime(entity.getEndTime());
        dto.setStatus(entity.getStatus());
        dto.setPrice(entity.getPrice());
        return dto;
    }

    // ... các method khác
}
```

### 6.3. DAO — "Thủ kho" — Interface + Implementation

**Interface:**

```java
package com.grandhaven.dao;

import com.grandhaven.model.SpaSession;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * DAO Interface cho bảng spa_session trong resort.sql.
 *
 * <p>BR-01: Method lock slot để tránh double-booking.
 * <p>BR-03: Method lọc dữ liệu theo role.
 */
public interface SpaSessionDao {

    SpaSession findById(int sessionId) throws SQLException;

    List<SpaSession> findByBookingId(int bookingId) throws SQLException;

    /** BR-03: Lấy danh sách theo role — Therapist chỉ xem của mình. */
    List<SpaSession> findByRole(String role, int staffId) throws SQLException;

    /** BR-01: Tìm slot trống VÀ khóa. Phải gọi trong transaction. */
    SpaSession findAndLockAvailableSlot(Connection conn, int spaServiceId,
            String startTime) throws SQLException;

    void insert(Connection conn, SpaSession spaSession) throws SQLException;

    void update(SpaSession spaSession) throws SQLException;

    void delete(int sessionId) throws SQLException;
}
```

**Implementation:**

```java
package com.grandhaven.dao.impl;

import com.grandhaven.dao.SpaSessionDao;
import com.grandhaven.model.SpaSession;
import com.grandhaven.util.DbContext;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementation của SpaSessionDao — mapping bảng spa_session.
 *
 * <p>Layer:   DAO
 * <p>Module:  3 — Spa & Therapy Scheduling
 * <p>BR-01:   Có method lock slot để tránh double-booking.
 * <p>BR-03:   Lọc dữ liệu theo role trong câu SQL.
 */
public class SpaSessionDaoImpl implements SpaSessionDao {

    /**
     * BR-01: Tìm slot trống VÀ khóa lại để tránh double-booking.
     * Dùng UPDLOCK, HOLDLOCK — phải gọi trong transaction.
     */
    @Override
    public SpaSession findAndLockAvailableSlot(Connection conn,
            int spaServiceId, String startTime) throws SQLException {

        // KHÔNG nối chuỗi! Luôn dùng ? với PreparedStatement
        String sql = """
                SELECT TOP 1
                    sn.session_id, sn.therapist_account_id,
                    sn.treatment_room_id, sn.start_time, ss.price
                FROM spa_session sn WITH (UPDLOCK, HOLDLOCK)
                JOIN spa_service ss ON sn.spa_service_id = ss.spa_service_id
                WHERE sn.spa_service_id = ?
                  AND sn.start_time = ?
                  AND sn.session_status = 'Scheduled'
                """;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, spaServiceId);
            ps.setString(2, startTime);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    /**
     * BR-03: Lấy danh sách — LỌC THEO ROLE trong SQL.
     * Therapist chỉ xem booking của mình. Manager xem tất cả.
     */
    @Override
    public List<SpaSession> findByRole(String role, int staffId)
            throws SQLException {

        String sql;
        if ("THERAPIST".equalsIgnoreCase(role)) {
            // BR-03: Therapist chỉ xem booking mà mình là therapist
            sql = "SELECT * FROM spa_session WHERE therapist_account_id = ?";
        } else if ("MANAGER".equalsIgnoreCase(role)) {
            sql = "SELECT * FROM spa_session WHERE 1=1 AND ? > 0";
        } else {
            throw new SQLException("Role không hợp lệ: " + role);
        }

        List<SpaSession> result = new ArrayList<>();
        try (Connection conn = DbContext.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }

    /** Map 1 dòng ResultSet → SpaSession entity. Tên cột KHỚP resort.sql (snake_case). */
    private SpaSession mapRow(ResultSet rs) throws SQLException {
        SpaSession sn = new SpaSession();
        sn.setSessionId(rs.getInt("session_id"));
        sn.setRoomBookingId(rs.getInt("room_booking_id"));
        sn.setSpaServiceId(rs.getInt("spa_service_id"));
        sn.setTherapistAccountId(rs.getInt("therapist_account_id"));
        sn.setTreatmentRoomId(rs.getInt("treatment_room_id"));
        sn.setSessionDate(rs.getDate("session_date").toLocalDate());
        sn.setStartTime(rs.getTimestamp("start_time").toLocalDateTime());
        sn.setEndTime(rs.getTimestamp("end_time").toLocalDateTime());
        sn.setExtra(rs.getBoolean("is_extra"));
        sn.setSessionStatus(rs.getString("session_status"));
        return sn;
    }

    // ... insert(), update(), delete(), findById() tương tự
}
```

### 6.4. Model (Entity) — "Hồ sơ gốc"

```java
package com.grandhaven.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Entity mapping bảng [spa_session] trong resort.sql.
 *
 * <p>Mỗi field tương ứng 1 cột trong bảng.
 * <p>Tên cột snake_case (SQL) → field camelCase (Java).
 * <p>Lưu ý: bảng này gắn với `room_booking`, KHÔNG gắn trực tiếp vào `booking`.
 */
public class SpaSession {

    private int sessionId;                 // ← session_id (PK)
    private int roomBookingId;             // ← room_booking_id (FK → room_booking)
    private int spaServiceId;              // ← spa_service_id (FK → spa_service)
    private int therapistAccountId;        // ← therapist_account_id (FK → account)
    private int treatmentRoomId;           // ← treatment_room_id (FK → treatment_room)
    private LocalDate sessionDate;         // ← session_date (DATE)
    private LocalDateTime startTime;       // ← start_time (DATETIME2)
    private LocalDateTime endTime;         // ← end_time (DATETIME2)
    private boolean isExtra;               // ← is_extra (BIT) — true = ngoài gói, tính phí folio
    private String sessionStatus;          // ← session_status: Scheduled | Completed | No-Show
    private String notes;                  // ← notes (NVARCHAR(MAX)) — GB-03, chỉ Therapist đọc
    private LocalDateTime completedAt;     // ← completed_at (DATETIME2, nullable)

    // --- Constructor mặc định (bắt buộc cho JavaBean) ---
    public SpaSession() {}

    // --- Getter & Setter (theo JavaBeans convention) ---
    public int getSessionId() { return sessionId; }
    public void setSessionId(int sessionId) { this.sessionId = sessionId; }

    public int getRoomBookingId() { return roomBookingId; }
    public void setRoomBookingId(int roomBookingId) { this.roomBookingId = roomBookingId; }

    public int getSpaServiceId() { return spaServiceId; }
    public void setSpaServiceId(int spaServiceId) { this.spaServiceId = spaServiceId; }

    public int getTherapistAccountId() { return therapistAccountId; }
    public void setTherapistAccountId(int therapistAccountId) {
        this.therapistAccountId = therapistAccountId;
    }

    public int getTreatmentRoomId() { return treatmentRoomId; }
    public void setTreatmentRoomId(int treatmentRoomId) { this.treatmentRoomId = treatmentRoomId; }

    public LocalDate getSessionDate() { return sessionDate; }
    public void setSessionDate(LocalDate sessionDate) { this.sessionDate = sessionDate; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public boolean isExtra() { return isExtra; }
    public void setExtra(boolean extra) { this.isExtra = extra; }

    public String getSessionStatus() { return sessionStatus; }
    public void setSessionStatus(String sessionStatus) { this.sessionStatus = sessionStatus; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}
```

### 6.5. DTO — "Phiếu sao chép"

```java
package com.grandhaven.dto.request;

/**
 * DTO cho request đặt lịch spa từ form.
 * Chỉ chứa các field mà form gửi lên — KHÔNG chứa toàn bộ Entity.
 */
public class SpaSessionRequest {
    private int roomBookingId;
    private int spaServiceId;
    private String startTime;
    private int guestProfileId;

    // getter/setter...
}
```

```java
package com.grandhaven.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO cho response gửi về View.
 * Chỉ chứa các field cần hiển thị — KHÔNG chứa PasswordHash, MedicalNotes...
 */
public class SpaSessionResponse {
    private int sessionId;
    private String serviceName;       // JOIN từ spa_service
    private String therapistName;     // JOIN từ account (account_type = 'Staff')
    private String roomName;          // JOIN từ treatment_room
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private BigDecimal price;         // từ spa_service.price
    private String sessionStatus;

    // getter/setter...
}
```

### 6.6. Enum — Constant (thay vì magic string)

```java
package com.grandhaven.constant;

/**
 * Enum mapping CHECK constraint của cột booking_status trong bảng booking.
 *
 * <p>⚠️ Database lưu chuỗi có dấu gạch và viết hoa chữ đầu:
 * `Pending`, `Confirmed`, `Checked-In`, `Checked-Out`, `Cancelled`.
 * Enum Java dùng UPPER_SNAKE_CASE, nên PHẢI có hàm chuyển đổi hai chiều —
 * KHÔNG được `valueOf()` trực tiếp vì `Checked-In` sẽ ném exception.
 */
public enum BookingStatus {
    PENDING("Pending"),
    CONFIRMED("Confirmed"),
    CHECKED_IN("Checked-In"),
    CHECKED_OUT("Checked-Out"),
    CANCELLED("Cancelled");

    private final String dbValue;

    BookingStatus(String dbValue) { this.dbValue = dbValue; }

    /** Giá trị để ghi vào database — dùng khi `ps.setString(...)`. */
    public String toDbValue() { return dbValue; }

    /** Chuyển từ chuỗi database về Enum (an toàn). */
    public static BookingStatus fromDbValue(String value) {
        for (BookingStatus st : values()) {
            if (st.dbValue.equalsIgnoreCase(value)) {
                return st;
            }
        }
        throw new IllegalArgumentException(
                "booking_status không hợp lệ: " + value
                + ". Giá trị cho phép: Pending, Confirmed, Checked-In, Checked-Out, Cancelled");
    }
}
```

### 6.7. Filter — "Bảo vệ cửa"

```java
package com.grandhaven.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;

/**
 * BR-03: Phân quyền tầng Controller.
 * Chặn user chưa login hoặc không đúng role trước khi vào Servlet.
 *
 * <p>TRUY VẾT: BR-03 kiểm tra ở 2 tầng:
 * <ul>
 *   <li>Tầng 1: AuthFilter (file này) — chặn URL
 *   <li>Tầng 2: DAO — lọc data trong SQL
 * </ul>
 *
 * <p>KHÔNG dùng @WebFilter: khai báo trong web.xml (xem bên dưới) để cố định
 * thứ tự EncodingFilter → AuthFilter → CsrfFilter (ADR-001 quy tắc 10).
 */
public class AuthFilter implements Filter {

    private static final String[] PUBLIC_URLS = {
        "/auth/login", "/auth/register",
        "/assets/css/", "/assets/js/", "/assets/images/"
    };

    private static final String[][] ROLE_RULES = {
        { "/spa/therapist/",    "THERAPIST,MANAGER" },
        { "/spa/",              "GUEST,MANAGER" },
        { "/fnb/chef/",         "CHEF,MANAGER" },
        { "/checkout/",         "RECEPTIONIST,MANAGER" },
        { "/housekeeping/",     "HOUSEKEEPER,MANAGER" },
        { "/admin/",            "MANAGER" },
    };

    @Override
    public void doFilter(ServletRequest req, ServletResponse res,
            FilterChain chain) throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;
        String path = request.getRequestURI()
                .substring(request.getContextPath().length());

        for (String url : PUBLIC_URLS) {
            if (path.startsWith(url)) {
                chain.doFilter(req, res);
                return;
            }
        }

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/auth/login");
            return;
        }

        // BR-03: Kiểm tra role
        String userRole = (String) session.getAttribute("role");
        for (String[] rule : ROLE_RULES) {
            if (path.startsWith(rule[0])) {
                if (!rule[1].contains(userRole)) {
                    response.sendError(HttpServletResponse.SC_FORBIDDEN,
                            "Bạn không có quyền truy cập.");
                    return;
                }
                break;
            }
        }

        chain.doFilter(req, res);
    }
}
```

**Khai báo Filter trong `web.xml`** — thứ tự `<filter-mapping>` chính là thứ tự chạy:

```xml
<filter><filter-name>EncodingFilter</filter-name><filter-class>com.grandhaven.filter.EncodingFilter</filter-class></filter>
<filter><filter-name>AuthFilter</filter-name><filter-class>com.grandhaven.filter.AuthFilter</filter-class></filter>
<filter><filter-name>CsrfFilter</filter-name><filter-class>com.grandhaven.filter.CsrfFilter</filter-class></filter>
<filter-mapping><filter-name>EncodingFilter</filter-name><url-pattern>/*</url-pattern></filter-mapping>
<filter-mapping><filter-name>AuthFilter</filter-name><url-pattern>/*</url-pattern></filter-mapping>
<filter-mapping><filter-name>CsrfFilter</filter-name><url-pattern>/*</url-pattern></filter-mapping>
```

---

## 7. Quy tắc Comment truy vết

### 7.1. Javadoc đầu file — BẮT BUỘC (Google Java Style §7)

```java
/**
 * [Tên class] — [Mô tả ngắn 1 dòng].
 *
 * <p>Layer:   [Controller / Service / DAO / Model / Filter / Utility]
 * <p>Module:  [1-6] — [Tên module]
 * <p>UC:      [UC-xx, UC-xx]
 * <p>BR:      [BR-xx, BR-xx] (hoặc "Không có")
 * <p>Actor:   [Tên actor]
 *
 * <p>LUỒNG TRUY VẾT:
 * <pre>
 *   [Mô tả luồng request đi qua file này]
 * </pre>
 *
 * @author [Tên thành viên]
 * @since v1.0
 */
```

### 7.2. Javadoc cho method — BẮT BUỘC cho public method (Google §7.1)

```java
/**
 * UC11 — Đặt lịch spa cho khách.
 *
 * <p>BR-01: Kiểm tra therapist + room đều trống, lock trong cùng transaction.
 * <p>BR-07: Ghi charge vào guest folio.
 *
 * @param request dữ liệu đặt lịch từ form
 * @return thông tin booking đã tạo
 * @throws IllegalStateException nếu không còn slot trống
 * @throws SQLException nếu lỗi database
 */
public SpaSessionResponse createBooking(SpaSessionRequest request) throws Exception;
```

### 7.3. Inline comment — cho business rule

```java
// BR-01: Khóa therapist + room trong cùng transaction tránh double-booking
// BR-03: Lọc dữ liệu theo role — Therapist chỉ xem booking của mình
// BR-07: Ghi charge vào guest folio theo BookingID
```

### 7.4. Bảng tổng hợp comment tag

| Tag | Ý nghĩa | Ví dụ |
|-----|---------|-------|
| `// UC-xx:` | Thực hiện Use Case | `// UC11: Tìm slot spa trống` |
| `// BR-xx:` | Thực hiện Business Rule | `// BR-01: Lock tránh double-booking` |
| `// TODO:` | Cần làm sau | `// TODO: Thêm validation email format` |
| `// FIXME:` | Có bug cần sửa | `// FIXME: Chưa handle null pointer` |
| `// SECURITY:` | Liên quan bảo mật | `// SECURITY: Mã hóa trước khi lưu DB` |
| `// HACK:` | Giải pháp tạm, cần refactor | `// HACK: Hardcode role, cần đọc từ DB` |

---

## 8. Quy tắc Error Handling & Logging

### 8.1. Exception Handling (Oracle Best Practices)

```java
// ❌ SAI — Bắt Exception chung, nuốt exception
try {
    spaSessionDao.insert(conn, booking);
} catch (Exception e) {
    // không làm gì → bug ẩn!
}

// ❌ SAI — Dùng Exception chung cho business logic
throw new Exception("Không còn slot trống");

// ✅ ĐÚNG — Dùng exception cụ thể
throw new IllegalStateException("Không còn slot trống cho spaServiceId=" + spaServiceId);

// ✅ ĐÚNG — Bắt cụ thể, log đầy đủ, ném lại
try {
    spaSessionDao.insert(conn, booking);
} catch (SQLException e) {
    logger.severe("UC11: Lỗi insert SpaSession cho bookingId=" + booking.getBookingId()
            + " — " + e.getMessage());
    throw e; // ném lại để Service/Controller xử lý
}
```

### 8.2. Logging (java.util.logging)

```java
import java.util.logging.Logger;

public class SpaSessionServiceImpl implements SpaSessionService {

    private static final Logger logger =
            Logger.getLogger(SpaSessionServiceImpl.class.getName());

    @Override
    public SpaSessionResponse createBooking(SpaSessionRequest request)
            throws Exception {
        // ✅ ĐÚNG — Log action + ID, KHÔNG log nội dung nhạy cảm
        logger.info("UC11: Bắt đầu đặt spa — bookingId=" + request.getBookingId()
                + ", spaServiceId=" + request.getSpaServiceId());

        // ❌ SAI — Log dữ liệu nhạy cảm
        // logger.info("Guest allergy: " + guest.getFoodAllergies());
    }
}
```

---

## 9. Quy tắc Bảo mật

### 9.1. Chống SQL Injection — TUYỆT ĐỐI KHÔNG nối chuỗi SQL

```java
// ❌ SAI — SQL Injection
String sql = "SELECT * FROM account WHERE email = '" + email + "'";

// ✅ ĐÚNG — PreparedStatement
String sql = "SELECT * FROM account WHERE email = ?";
PreparedStatement ps = conn.prepareStatement(sql);
ps.setString(1, email);
```

### 9.2. Mã hóa dữ liệu nhạy cảm (BR-04, BR-06)

```java
// SECURITY: Dữ liệu sức khỏe, dị ứng, giấy tờ PHẢI mã hóa trước khi lưu
// Mã hóa xử lý ở Service layer, DAO chỉ đọc/ghi dữ liệu đã mã hóa

// ❌ SAI
healthProfileDao.update(guestProfileId, "Dị ứng đậu phộng");

// ✅ ĐÚNG
String encrypted = EncryptionUtil.encrypt("Dị ứng đậu phộng");
healthProfileDao.update(guestProfileId, encrypted);
```

### 9.3. Consent checkbox (BR-04)

```html
<!-- ❌ SAI — tick sẵn -->
<input type="checkbox" name="consent" checked>

<!-- ✅ ĐÚNG — không tick sẵn, có label rõ ràng -->
<input type="checkbox" name="consent" id="consent-health-data">
<label for="consent-health-data">Tôi đồng ý cung cấp thông tin sức khỏe</label>
```

### 9.4. XSS Prevention trong JSP

```jsp
<%-- ❌ SAI — Dữ liệu user hiển thị trực tiếp, có thể chứa script độc hại --%>
<p>${param.name}</p>

<%-- ✅ ĐÚNG — Dùng <c:out> hoặc fn:escapeXml() để escape HTML --%>
<p><c:out value="${param.name}"/></p>
```

---

## 10. Quy tắc Database & SQL

### 10.1. Connection

```java
// ✅ ĐÚNG — Lấy connection từ DbContext
Connection conn = DbContext.getConnection();

// ❌ SAI — Tạo connection trong Servlet, hardcode password
DriverManager.getConnection("jdbc:sqlserver://...", "sa", "password");
```

### 10.2. Transaction

```java
Connection conn = null;
try {
    conn = DbContext.getConnection();
    conn.setAutoCommit(false);

    // ... nhiều thao tác INSERT/UPDATE ...

    conn.commit();
} catch (Exception e) {
    if (conn != null) conn.rollback();
    throw e;
} finally {
    if (conn != null) {
        conn.setAutoCommit(true);
        conn.close();
    }
}
```

### 10.3. Đóng resource — try-with-resources (Java 7+)

```java
try (Connection conn = DbContext.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.setInt(1, bookingId);
    try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
            // xử lý
        }
    }
}
```

### 10.4. Tên cột trong SQL query phải KHỚP resort.sql

`resort.sql` dùng **snake_case**. Chuỗi truyền vào `rs.getXxx(...)` là tên cột thật trong database, không phải tên field Java.

```java
// ❌ SAI — dùng tên field Java làm tên cột
rs.getInt("sessionId");         // resort.sql dùng session_id
rs.getString("fullName");       // resort.sql dùng full_name

// ❌ SAI — PascalCase là schema đề cũ, đã bỏ
rs.getInt("session_id");

// ✅ ĐÚNG — khớp chính xác resort.sql
rs.getInt("session_id");
rs.getString("full_name");
```

> 💡 Khi đặt alias trong SQL cũng giữ snake_case: `SELECT SUM(amount) AS total_amount` → `rs.getBigDecimal("total_amount")`.

---

## 11. Quy tắc JSP (View)

### 11.1. Quy tắc vàng: JSP chỉ HIỂN THỊ, không XỬ LÝ

| Được ✅ | Cấm ❌ |
|---------|--------|
| `${booking.serviceName}` (EL) | `<% ResultSet rs = ... %>` (Scriptlet) |
| `<c:if test="${not empty error}">` (JSTL) | `<% if (rs.next()) { %>` |
| `<c:forEach items="${bookings}" var="b">` | `<% while (rs.next()) { %>` |
| `<c:out value="${user.name}"/>` (XSS-safe) | Import `java.sql.*` |

### 11.2. Mẫu JSP chuẩn

```jsp
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <title>Đặt lịch Spa — The Grand Haven</title>
    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/style.css">
</head>
<body>
    <%-- Include header --%>
    <jsp:include page="/views/common/header.jsp"/>

    <main>
        <h1>Kết quả đặt lịch Spa</h1>

        <%-- UC11: Hiển thị kết quả booking --%>
        <c:if test="${not empty booking}">
            <div class="alert alert-success">
                <p>✅ Đặt lịch thành công!</p>
                <p>Dịch vụ: <c:out value="${booking.serviceName}"/></p>
                <p>Therapist: <c:out value="${booking.therapistName}"/></p>
                <p>Thời gian: <c:out value="${booking.startTime}"/></p>
            </div>
        </c:if>

        <c:if test="${not empty error}">
            <div class="alert alert-error">
                <p>❌ <c:out value="${error}"/></p>
            </div>
        </c:if>
    </main>

    <jsp:include page="/views/common/footer.jsp"/>
</body>
</html>
```

---

## 12. Quy tắc CSS / JS / Assets

### 12.1. Cấu trúc thư mục

```
web/assets/
├── css/
│   ├── style.css          ← CSS chung toàn app
│   ├── auth.css           ← CSS module 1
│   ├── spa.css            ← CSS module 3
│   └── components/
│       ├── button.css
│       └── table.css
├── js/
│   ├── main.js            ← JS chung
│   ├── validation.js      ← Validate form phía client
│   └── spa-session.js     ← JS riêng module
└── images/
```

### 12.2. Đặt tên

| Loại | Quy tắc | Ví dụ |
|------|---------|-------|
| File CSS/JS | kebab-case | `spa-session.js` |
| CSS class | kebab-case | `.booking-card`, `.btn-primary` |
| CSS ID | camelCase | `#guestNameInput` |
| JS variable | camelCase | `const bookingForm = ...` |
| JS function | camelCase | `function validateForm()` |

---

## 13. Quy tắc Git

### 13.1. Tên nhánh

| Loại | Mẫu | Ví dụ |
|------|------|-------|
| Tính năng mới | `feat/module[N]-[tên-ngắn]` | `feat/module3-spa-session` |
| Sửa bug | `fix/[mô-tả]` | `fix/double-booking-lock` |
| Tài liệu | `docs/[mô-tả]` | `docs/adr-001-mvc` |
| Refactor | `refactor/[mô-tả]` | `refactor/dao-interface` |

### 13.2. Tên commit (Conventional Commits)

```
<type>(<scope>): <mô tả ngắn>

Ví dụ:
feat(spa): UC11 thêm SelectTreatmentServlet
fix(spa): BR-01 sửa lỗi double-booking khi 2 guest đặt cùng lúc
docs(policy): thêm ADR-001 lựa chọn MVC Pattern
refactor(dao): tách SpaSessionDao thành interface + impl
chore(config): cấu hình web.xml filter mapping
```

### 13.3. Quy trình làm việc

```
1. git checkout -b feat/module3-spa-session     ← Tạo nhánh riêng
2. Viết code theo convention này
3. Tự kiểm tra bằng Checklist (mục 14)
4. git add . && git commit -m "feat(spa): ..."  ← Commit
5. Tạo Merge Request trên GitLab               ← KHÔNG push thẳng main
6. Nhờ 1 thành viên khác review
7. Merge sau khi review pass
```

---

## 14. Checklist trước khi tạo Merge Request

> Copy checklist này vào MR description.

```markdown
### Checklist Code Review — [Tên thành viên] — [Ngày]

#### Kiến trúc MVC (ADR-001)
- [ ] Controller KHÔNG import `java.sql.*`
- [ ] Controller KHÔNG gọi DAO trực tiếp (phải qua Service Interface)
- [ ] Controller dùng Request/Response DTO, KHÔNG dùng Entity trực tiếp
- [ ] Service KHÔNG import `HttpServletRequest` / `HttpSession`
- [ ] Service gọi DAO qua Interface, KHÔNG gọi DaoImpl trực tiếp
- [ ] JSP KHÔNG dùng scriptlet `<% %>`
- [ ] JSP KHÔNG import `java.sql.*`
- [ ] Model (Entity) KHÔNG chứa logic nghiệp vụ

#### Đặt tên chuẩn quốc tế
- [ ] Class: PascalCase (Oracle §9)
- [ ] Method/Variable: camelCase (Oracle §9)
- [ ] DAO Interface: `[Entity]Dao.java` (Google Style — PascalCase acronym)
- [ ] DAO Impl: `[Entity]DaoImpl.java`
- [ ] Service Interface + Impl tách riêng
- [ ] Tên bảng/cột trong SQL query KHỚP resort.sql (PascalCase)
- [ ] Tiền tệ dùng BigDecimal, KHÔNG dùng double
- [ ] Date/Time dùng java.time.*, KHÔNG dùng java.util.Date

#### Truy vết
- [ ] Javadoc đầu file có Layer, Module, UC-xx, BR-xx, @author
- [ ] Mỗi public method có Javadoc (Google §7.1)
- [ ] Business rule có inline comment `// BR-xx:`

#### Bảo mật
- [ ] Mọi SQL dùng `PreparedStatement` với `?`
- [ ] Dữ liệu nhạy cảm được mã hóa trước khi lưu (BR-04, BR-06)
- [ ] Không log dữ liệu nhạy cảm
- [ ] JSP dùng `<c:out>` để chống XSS
- [ ] Consent checkbox KHÔNG tick sẵn (BR-04)

#### Phân quyền (BR-03)
- [ ] Phân quyền kiểm tra ở Controller (AuthFilter)
- [ ] Phân quyền lọc ở DAO (SQL WHERE theo role)

#### Database
- [ ] Tên Model class = tên bảng (số ít) trong resort.sql
- [ ] Tên field = tên cột chuyển camelCase
- [ ] Connection lấy từ DbContext
- [ ] Resource đóng đúng cách (try-with-resources)
```

---

## 15. Bảng tra cứu nhanh

### Khi gặp vấn đề, tìm ở đâu?

| Tôi muốn... | Tìm ở layer | File pattern |
|-------------|-------------|--------------|
| Xem trang web hiển thị gì | View | `views/[module]/*.jsp` |
| Xem URL nào gọi cái gì | Controller | `controller/[module]/*Servlet.java` |
| Xem logic nghiệp vụ | Service Impl | `service/impl/*ServiceImpl.java` |
| Xem đọc/ghi database thế nào | DAO Impl | `dao/impl/*DaoImpl.java` |
| Xem cấu trúc dữ liệu | Model | `model/*.java` |
| Xem dữ liệu gửi/nhận qua form | DTO | `dto/request/*.java`, `dto/response/*.java` |
| Xem phân quyền | Filter + DAO | `filter/AuthFilter.java` + `// BR-03` |
| Xem mã hóa dữ liệu | Utility | `util/EncryptionUtil.java` |
| Xem cấu trúc bảng | Database | `Database/resort.sql` |

### Mapping: Business Rule → Nơi xử lý

| BR | Tên | Layer chính | File ví dụ |
|----|-----|------------|------------|
| BR-01 | Double-Booking Prevention | Service + DAO | `SpaSessionServiceImpl`, `SpaSessionDaoImpl` |
| BR-02 | Consolidated Billing | Service | `CheckoutServiceImpl` |
| BR-03 | RBAC / Data Minimization | Filter + DAO | `AuthFilter` + mọi DaoImpl |
| BR-04 | Explicit Consent | Service | `ConsentServiceImpl` |
| BR-05 | Right to Deletion | Service | `DeletionServiceImpl` |
| BR-06 | Residence Declaration | Service + Utility | `CheckInServiceImpl`, `EncryptionUtil` |
| BR-07 | Guest Folio | Service + DAO | `FolioServiceImpl`, `FolioLineItemDaoImpl` |

### Mapping: Module → Package

| Module | Controller | Service (Interface) | Service (Impl) | DAO (Interface) | DAO (Impl) | View |
|--------|-----------|-------------------|----------------|----------------|------------|------|
| 1. Auth | `controller.auth` | `AuthService` | `AuthServiceImpl` | `AccountDao` | `AccountDaoImpl` | `views/auth/` |
| 2. Booking | `controller.booking` | `BookingService` | `BookingServiceImpl` | `BookingDao` | `BookingDaoImpl` | `views/booking/` |
| 3. Spa | `controller.spa` | `SpaSessionService` | `SpaSessionServiceImpl` | `SpaSessionDao` | `SpaSessionDaoImpl` | `views/spa/` |
| 4. F&B | `controller.fnb` | `DailyMealOrderService` | `DailyMealOrderServiceImpl` | `DailyMealOrderDao` | `DailyMealOrderDaoImpl` | `views/fnb/` |
| 5. Checkout | `controller.checkout` | `CheckoutService` | `CheckoutServiceImpl` | `FolioDao` | `FolioDaoImpl` | `views/checkout/` |
| 6. Housekeeping | `controller.housekeeping` | `HousekeepingService` | `HousekeepingServiceImpl` | `CleaningTaskDao` | `CleaningTaskDaoImpl` | `views/housekeeping/` |

---

## Phụ lục A — Ví dụ mẫu hoàn chỉnh

### Luồng truy vết end-to-end: UC21 — Generate Consolidated Invoice

```
BƯỚC 1: Receptionist nhấn "Generate Invoice"
        → HTTP GET /checkout/generate-invoice?bookingId=123

BƯỚC 2: GenerateInvoiceServlet.java (Controller)
        → Kiểm tra session: role == RECEPTIONIST?         [BR-03 tầng 1]
        → Gọi checkoutService.generateInvoice(bookingId)   [qua Interface]

BƯỚC 3: CheckoutServiceImpl.java (Service)
        → BR-02: Kiểm tra tất cả đơn Spa/F&B đã thanh toán chưa
             → spaSessionDao.findUnpaidByBookingId(bookingId)
             → dailyMealOrderDao.findUnpaidByBookingId(bookingId)
             → Nếu còn unpaid → throw IllegalStateException
        → BR-07: Tổng hợp mọi charge theo folio_id
             → folioLineItemDao.sumByFolioId(folioId)
        → Convert Entity → InvoiceSummaryResponse DTO

BƯỚC 4: GenerateInvoiceServlet.java (Controller)
        → Set attribute: invoiceSummary (DTO, không phải Entity)
        → Forward → views/checkout/invoice.jsp

BƯỚC 5: invoice.jsp (View)
        → Hiển thị: ${invoiceSummary.totalAmount}
        → Dùng <c:out> chống XSS
        → Nút "Process Payment" → UC22
```

### Bản đồ file cho UC21

```
📁 controller/checkout/
   └── GenerateInvoiceServlet.java        ← Nhận request
📁 service/
   ├── CheckoutService.java               ← Interface
   └── impl/
       └── CheckoutServiceImpl.java       ← BR-02 + BR-07
📁 dao/
   ├── SpaSessionDao.java                 ← Interface
   ├── DailyMealOrderDao.java             ← Interface
   ├── FolioLineItemDao.java              ← Interface
   └── impl/
       ├── SpaSessionDaoImpl.java         ← findUnpaidByBookingId()
       ├── DailyMealOrderDaoImpl.java     ← findUnpaidByBookingId()
       └── FolioLineItemDaoImpl.java      ← sumByBookingId()
📁 dto/response/
   └── InvoiceSummaryResponse.java        ← Dữ liệu gửi về JSP
📁 model/
   ├── Folio.java                         ← Entity mapping bảng folio
   └── FolioLineItem.java                 ← Entity mapping bảng folio_line_item
📁 views/checkout/
   └── invoice.jsp                        ← Hiển thị
```

---

## Phụ lục B — Bảng mapping toàn bộ resort.sql

> Bảng đầy đủ để tra cứu nhanh khi tạo file mới.
> Nguồn: `03-Design/Database/resort.sql` — **31 bảng**, snake_case số ít.

| # | Bảng SQL | Model (Entity) | DAO Interface | DAO Impl | Module |
|---|----------|---------------|---------------|----------|--------|
| 1 | `account` | `Account` | `AccountDao` | `AccountDaoImpl` | 1 |
| 2 | `role` | `Role` | `RoleDao` | `RoleDaoImpl` | 1 |
| 3 | `account_role` | `AccountRole` | `AccountRoleDao` | `AccountRoleDaoImpl` | 1 |
| 4 | `guest_profile` | `GuestProfile` | `GuestProfileDao` | `GuestProfileDaoImpl` | 1 |
| 5 | `health_profile` | `HealthProfile` | `HealthProfileDao` | `HealthProfileDaoImpl` | 1 |
| 6 | `consent_record` | `ConsentRecord` | `ConsentRecordDao` | `ConsentRecordDaoImpl` | 1 |
| 7 | `audit_log` | `AuditLog` | `AuditLogDao` | `AuditLogDaoImpl` | All |
| 8 | `villa_category` | `VillaCategory` | `VillaCategoryDao` | `VillaCategoryDaoImpl` | 1 |
| 9 | `villa` | `Villa` | `VillaDao` | `VillaDaoImpl` | 1 |
| 10 | `spa_service` | `SpaService` | `SpaServiceDao` | `SpaServiceDaoImpl` | 1 |
| 11 | `treatment_room` | `TreatmentRoom` | `TreatmentRoomDao` | `TreatmentRoomDaoImpl` | 1 |
| 12 | `retreat_package` | `RetreatPackage` | `RetreatPackageDao` | `RetreatPackageDaoImpl` | 1 |
| 13 | `package_spa_inclusion` | `PackageSpaInclusion` | *(dùng DAO cha)* | — | 1 |
| 14 | `booking` | `Booking` | `BookingDao` | `BookingDaoImpl` | 2 |
| 15 | `room_booking` | `RoomBooking` | `RoomBookingDao` | `RoomBookingDaoImpl` | 2 |
| 16 | `residence_declaration` | `ResidenceDeclaration` | `ResidenceDeclarationDao` | `ResidenceDeclarationDaoImpl` | 2 |
| 17 | `spa_session` | `SpaSession` | `SpaSessionDao` | `SpaSessionDaoImpl` | 3 |
| 18 | `therapist_schedule` | `TherapistSchedule` | `TherapistScheduleDao` | `TherapistScheduleDaoImpl` | 3 |
| 19 | `menu_item` | `MenuItem` | `MenuItemDao` | `MenuItemDaoImpl` | 4 |
| 20 | `daily_meal_order` | `DailyMealOrder` | `DailyMealOrderDao` | `DailyMealOrderDaoImpl` | 4 |
| 21 | `meal_order_item` | `MealOrderItem` | *(dùng DAO cha)* | — | 4 |
| 22 | `extra_fb_order` | `ExtraFbOrder` | `ExtraFbOrderDao` | `ExtraFbOrderDaoImpl` | 4 |
| 23 | `extra_fb_order_item` | `ExtraFbOrderItem` | *(dùng DAO cha)* | — | 4 |
| 24 | `folio` | `Folio` | `FolioDao` | `FolioDaoImpl` | 5 |
| 25 | `folio_line_item` | `FolioLineItem` | `FolioLineItemDao` | `FolioLineItemDaoImpl` | 5 |
| 26 | `payment` | `Payment` | `PaymentDao` | `PaymentDaoImpl` | 5 |
| 27 | `review` | `Review` | `ReviewDao` | `ReviewDaoImpl` | 5 |
| 28 | `cleaning_task` | `CleaningTask` | `CleaningTaskDao` | `CleaningTaskDaoImpl` | 6 |
| 29 | `minibar_consumption` | `MinibarConsumption` | `MinibarConsumptionDao` | `MinibarConsumptionDaoImpl` | 6 |
| 30 | `maintenance_report` | `MaintenanceReport` | `MaintenanceReportDao` | `MaintenanceReportDaoImpl` | 6 |
| 31 | `laundry_request` | `LaundryRequest` | `LaundryRequestDao` | `LaundryRequestDaoImpl` | 6 |

---

*Coding Convention v2.1 — FAL26-G4 — The Grand Haven*
*Chuẩn tham chiếu: Oracle Java Conventions · Google Java Style Guide · Oracle DAO Pattern · Jakarta EE*
*Áp dụng cùng với [ADR-001 — MVC Pattern](./ADR-001_MVC-Pattern.md)*
