# The Grand Haven — Quy tắc bắt buộc cho AI Agent

> File này được tự động load ở **mọi phiên làm việc**. Mọi quy tắc dưới đây là BẮT BUỘC.

---

## 1. TÀI LIỆU KIẾN TRÚC GỐC — PHẢI ĐỌC TRƯỚC KHI VIẾT CODE

Trước khi tạo, sửa, hoặc review bất kỳ file code Java/JSP/SQL nào, **PHẢI đọc** 2 file sau:

1. **`03-Design/ADR-001_MVC-Pattern.md`** — Quyết định kiến trúc MVC + Service + DAO (4 layer).
2. **`03-Design/Coding-Convention.md`** v2.0 — Quy ước đặt tên và coding standard theo chuẩn quốc tế.

Nếu chưa đọc 2 file trên → **không được bắt đầu viết code**.

---

## 2. KIẾN TRÚC BẮT BUỘC — MVC + Service + DAO

Mọi code Java phải tuân thủ kiến trúc 4 layer theo ADR-001:

```
Controller (Servlet) → Service (Interface + Impl) → DAO (Interface + Impl) → Model (Entity)
```

### Quy tắc layer:
- **Controller**: KHÔNG import `java.sql.*`, KHÔNG gọi DAO trực tiếp, dùng DTO.
- **Service**: KHÔNG import `HttpServletRequest`, xử lý business logic, quản lý transaction.
- **DAO**: KHÔNG xử lý logic nghiệp vụ, CHỈ dùng `PreparedStatement`.
- **Model**: CHỈ chứa fields + getter/setter, KHÔNG có logic.
- **View (JSP)**: KHÔNG dùng scriptlet `<% %>`, CHỈ dùng JSTL/EL, dùng `<c:out>` chống XSS.

---

## 3. QUY ƯỚC ĐẶT TÊN — CHUẨN QUỐC TẾ

### 3.1. Tên file Java (Oracle + Google Java Style)

| Layer | Pattern | Ví dụ |
|-------|---------|-------|
| Controller | `[Feature]Servlet.java` | `SelectTreatmentServlet.java` |
| Service Interface | `[Domain]Service.java` | `SpaSessionService.java` |
| Service Impl | `[Domain]ServiceImpl.java` | `SpaSessionServiceImpl.java` |
| DAO Interface | `[Entity]Dao.java` | `SpaSessionDao.java` |
| DAO Impl | `[Entity]DaoImpl.java` | `SpaSessionDaoImpl.java` |
| Model (Entity) | `[Table].java` (snake_case → PascalCase) | `spa_session` → `SpaSession.java` |
| DTO Request | `[Feature]Request.java` | `SpaSessionRequest.java` |
| DTO Response | `[Feature]Response.java` | `SpaSessionResponse.java` |

### 3.2. Acronym theo Google Style §5.2.3 — PascalCase, KHÔNG uppercase toàn bộ

- ✅ `SpaSessionDao`, `DbContext`, `accountId`, `HttpServlet`
- ❌ `SpaSessionDAO`, `DBContext`, `accountID`, `HTTPServlet`

### 3.3. Tên bảng/cột PHẢI khớp `resort.sql`

Schema chuẩn: `03-Design/Database/resort.sql` — **31 bảng, snake_case số ít**.

- Tên bảng và cột trong database: **snake_case** — `spa_session`, `room_booking_id`, `check_in_date`
- Tên class Java (Model): **PascalCase**, bỏ dấu `_` — `spa_session` → `SpaSession`
- Tên field Java: **camelCase**, bỏ dấu `_` — `therapist_account_id` → `therapistAccountId`
- Trong SQL query (String) và trong `rs.getXxx(...)`: **giữ nguyên snake_case** — `rs.getInt("session_id")`
- ❌ Schema PascalCase cũ (`SpaBookings`, `BookingID`) đã bỏ từ 01/10/2026 — không dùng lại.

---

## 4. KIỂU DỮ LIỆU BẮT BUỘC

| SQL Server | Java | Ghi chú |
|------------|------|---------|
| `DECIMAL(18,2)` | `java.math.BigDecimal` | ❌ KHÔNG dùng `double` cho tiền |
| `DATE` | `java.time.LocalDate` | ❌ KHÔNG dùng `java.util.Date` |
| `DATETIME2` | `java.time.LocalDateTime` | ❌ KHÔNG dùng `java.sql.Timestamp` |
| `BIT` | `boolean` | — |

---

## 5. BẢO MẬT BẮT BUỘC

- Mọi SQL PHẢI dùng `PreparedStatement` với `?`. TUYỆT ĐỐI KHÔNG nối chuỗi.
- Phân quyền (BR-03) kiểm tra ở **2 tầng**: AuthFilter (Controller) + SQL WHERE (DAO).
- Dữ liệu nhạy cảm (sức khỏe, dị ứng, giấy tờ) PHẢI mã hóa trước khi lưu.
- Consent checkbox KHÔNG tick sẵn (BR-04).
- JSP dùng `<c:out>` để chống XSS.
- KHÔNG log dữ liệu nhạy cảm.

---

## 6. COMMENT TRUY VẾT BẮT BUỘC

Mỗi file Java PHẢI có Javadoc đầu file ghi rõ:
- **Layer** (Controller / Service / DAO / Model)
- **Module** (1–6)
- **UC** (UC-xx)
- **BR** (BR-xx hoặc "Không có")
- **@author** (tên thành viên)

Mỗi method xử lý business rule PHẢI có comment `// BR-xx: [mô tả]`.

---

## 7. PACKAGE STRUCTURE

```
com.grandhaven.controller.[module]/     ← Servlet
com.grandhaven.service/                  ← Service Interface
com.grandhaven.service.impl/             ← Service Implementation
com.grandhaven.dao/                      ← DAO Interface
com.grandhaven.dao.impl/                 ← DAO Implementation
com.grandhaven.model/                    ← Entity (mapping resort.sql)
com.grandhaven.dto.request/              ← Request DTO
com.grandhaven.dto.response/             ← Response DTO
com.grandhaven.filter/                   ← Servlet Filter
com.grandhaven.util/                     ← Utility
com.grandhaven.constant/                 ← Enum, Constants
```

---

## 8. GIT CONVENTION

- Commit message: `<type>(<scope>): <mô tả>` (Conventional Commits)
- KHÔNG push/commit/merge trực tiếp lên `main`.
- Tên nhánh: `feat/module[N]-[tên]`, `fix/[mô-tả]`, `docs/[mô-tả]`

---

## 9. NGUỒN CHUẨN (SOURCE OF TRUTH)

Ưu tiên đọc theo thứ tự:
1. `02-Requirement/UC-XOAI-SPEC-2026_Use_Case_Specification.md`
2. `02-Requirement/SWP391-HOS-03.md` (đề bài, đặc biệt Module 6)
3. `03-Design/Database/resort.sql` (31 bảng, snake_case — **đã chuyển từ `05-Development/Database/` ngày 01/10/2026**)
4. `03-Design/ADR-001_MVC-Pattern.md`
5. `03-Design/Coding-Convention.md`

**KHÔNG tự đặt số hiệu UC/BR mới. KHÔNG sửa file spec.**
