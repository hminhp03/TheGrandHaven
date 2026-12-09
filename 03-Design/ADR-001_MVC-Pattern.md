# ADR-001 — Lựa chọn kiến trúc MVC Pattern cho The Grand Haven

**Status:** `Accepted`
**Date:** 2026-09-30
**Deciders:** Thảo, Minh, Tuyết, Huy, Cảnh, Trường (FAL26-G4)
**Supersedes:** `ADR-001_MVC-Architecture-Pattern.md` (bản viết song song của Huy, 04/10/2026). Phần còn dùng được (audit log cùng transaction, khai báo URL bằng `@WebServlet`, code mẫu) đã gộp vào file này; file cũ đã xoá ngày 10/10/2026. **Đây là ADR-001 duy nhất của dự án.**
**Context tags:** #architecture #mvc #servlet #jsp #layered
**US References:** `US-ALL` (áp dụng cho toàn bộ 30 Use Cases: UC01–UC30) ⭐ *CASE 2.0*
**BR References:** `BR-03` (RBAC phân quyền ở Controller & SQL), `BR-01` (double-booking lock ở Service layer) ⭐ *CASE 2.0*

---

## Context — Bối cảnh

### Vấn đề cần giải quyết

Dự án **The Grand Haven** là hệ thống quản lý resort nghỉ dưỡng và spa gồm **6 module**, **30 Use Cases**, **7 Business Rules**, phục vụ **6 loại actor** (Guest, Receptionist, Spa Therapist, F&B Staff, System Manager, Housekeeper). Hệ thống cần:

1. **Nhiều người cùng phát triển song song** — 6 thành viên nhóm, mỗi người phụ trách module khác nhau.
2. **Phân quyền phức tạp (BR-03)** — Therapist chỉ xem dữ liệu trị liệu, Chef chỉ xem dị ứng thực phẩm. Phân quyền phải kiểm tra ở **cả Controller và SQL**, không chỉ ở UI.
3. **Nghiệp vụ phức tạp (BR-01)** — Đặt lịch spa cần khóa đồng thời Therapist + Treatment Room trong cùng transaction.
4. **Bảo mật dữ liệu nhạy cảm** — Dữ liệu sức khỏe, dị ứng phải mã hóa (BR-04, BR-05, BR-06).
5. **Truy vết được (Traceability)** — Mỗi dòng code phải truy ngược về Use Case hoặc Business Rule nào yêu cầu.

### Ràng buộc

| Ràng buộc | Chi tiết |
|-----------|----------|
| **Công nghệ** | Java Servlet/JSP trên Apache Tomcat, SQL Server |
| **Kiến thức nhóm** | Sinh viên ISP392, chưa quen Spring Boot — cần kiến trúc **đơn giản, dễ học** |
| **Thời gian** | 1 học kỳ (~14 tuần), không đủ thời gian học framework nặng |
| **Đề bài** | SWP391-HOS-03 yêu cầu web application với role-based access |
| **Compliance** | GDPR, Nghị định 356/2025, Luật Cư trú 2020 |

---

## Options Considered — Các lựa chọn đã xem xét

### Bảng so sánh tổng quan

| Option | Tên | Mô tả | Pros | Cons |
|--------|-----|-------|------|------|
| **A** | **MVC (Model-View-Controller)** | Tách thành 3 layer: Model (dữ liệu + logic), View (giao diện JSP), Controller (Servlet điều phối) | + Dễ hiểu, phổ biến nhất cho Java web; + Map trực tiếp vào Servlet/JSP; + Mỗi người làm một layer độc lập; + Dễ truy vết: 1 URL → 1 Controller → 1 Service → 1 DAO | - Cần kỷ luật để không viết logic trong JSP; - Controller có thể "phình" nếu không tách nhỏ |
| **B** | **MVP (Model-View-Presenter)** | View hoàn toàn "ngu" (passive), Presenter xử lý mọi logic UI | + View rất mỏng, dễ test Presenter; + Tách biệt tốt hơn MVC | - Không map tự nhiên vào Servlet/JSP; - Cần interface cho mỗi View — quá phức tạp cho JSP; - Ít tài liệu Java web |
| **C** | **MVVM (Model-View-ViewModel)** | Data binding hai chiều giữa View và ViewModel | + Phù hợp SPA (React, Angular); + UI reactive tự động cập nhật | - Servlet/JSP không hỗ trợ data binding; - Yêu cầu framework frontend nặng; - Nhóm chưa biết JavaScript framework |
| **D** | **Không dùng pattern (Spaghetti)** | Viết trực tiếp SQL trong JSP, logic lẫn lộn | + Nhanh ban đầu; + Không cần học gì | - Không thể phân công song song; - Không truy vết được BR-03; - Bảo trì cực kỳ khó; - Vi phạm yêu cầu phân quyền nhiều tầng |

### So sánh chi tiết theo tiêu chí dự án

| Tiêu chí | MVC (A) | MVP (B) | MVVM (C) | No Pattern (D) |
|-----------|---------|---------|----------|----------------|
| Phù hợp Servlet/JSP | ✅ Hoàn hảo | ⚠️ Gượng ép | ❌ Không phù hợp | ✅ Chạy được |
| Nhóm 6 người làm song song | ✅ Tốt | ✅ Tốt | ⚠️ Khó | ❌ Conflict liên tục |
| Truy vết BR → Code | ✅ Rõ ràng | ✅ Rõ ràng | ✅ Rõ ràng | ❌ Không thể |
| Phân quyền nhiều tầng (BR-03) | ✅ Controller + DAO | ✅ Presenter + DAO | ⚠️ ViewModel + DAO | ❌ Chỉ ở JSP |
| Thời gian học | ✅ 1–2 tuần | ⚠️ 3–4 tuần | ❌ 6+ tuần | ✅ 0 tuần |
| Tài liệu tham khảo | ✅ Rất nhiều | ⚠️ Ít cho Java web | ⚠️ Ít cho JSP | ❌ Không chuẩn |

---

## Decision — Quyết định

**Chúng ta chọn Option A — MVC Pattern** với biến thể **MVC + Service + DAO** (4 layer), áp dụng cho toàn bộ 6 module của hệ thống The Grand Haven.

### Kiến trúc layer cụ thể

```
┌─────────────────────────────────────────────────────────────┐
│                     BROWSER (Guest, Staff)                   │
└──────────────────────────┬──────────────────────────────────┘
                           │ HTTP Request
                           ▼
┌─────────────────────────────────────────────────────────────┐
│  CONTROLLER LAYER (Servlet)                                  │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ • Nhận request, validate input đầu vào                │  │
│  │ • Kiểm tra phân quyền (BR-03: role-based filter)      │  │
│  │ • Gọi Service layer                                   │  │
│  │ • Chọn View (JSP) để trả về                          │  │
│  │ Ví dụ: SpaSessionServlet, CheckoutServlet            │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────┘
                           │ Gọi method
                           ▼
┌─────────────────────────────────────────────────────────────┐
│  SERVICE LAYER (Business Logic)                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ • Xử lý nghiệp vụ: BR-01 double-booking lock,        │  │
│  │   BR-02 consolidated billing, BR-07 guest folio       │  │
│  │ • Gọi nhiều DAO trong 1 transaction                   │  │
│  │ • Mã hóa/giải mã dữ liệu nhạy cảm (BR-04, BR-06)   │  │
│  │ Ví dụ: SpaSessionService, ConsentService             │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────┘
                           │ Gọi method
                           ▼
┌─────────────────────────────────────────────────────────────┐
│  DAO LAYER (Data Access Object)                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ • CRUD database bằng PreparedStatement (chống SQLi)   │  │
│  │ • Lọc dữ liệu theo role ở SQL (BR-03)               │  │
│  │ • Sử dụng UPDLOCK, HOLDLOCK khi cần (BR-01)          │  │
│  │ Ví dụ: SpaSessionDao, GuestProfileDao, VillaDao     │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────┘
                           │ JDBC
                           ▼
┌─────────────────────────────────────────────────────────────┐
│  MODEL LAYER (Java Bean / POJO)                              │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ • Đại diện cho bảng trong resort.sql                  │  │
│  │ • Chỉ chứa fields + getter/setter                    │  │
│  │ • Tên field khớp tên cột trong database              │  │
│  │ Ví dụ: SpaSession, GuestProfile, Villa, RoomBooking  │  │
│  └───────────────────────────────────────────────────────┘  │
└──────────────────────────┬──────────────────────────────────┘
                           │ Map 1:1
                           ▼
┌─────────────────────────────────────────────────────────────┐
│  VIEW LAYER (JSP)                                            │
│  ┌───────────────────────────────────────────────────────┐  │
│  │ • Chỉ hiển thị dữ liệu từ request attribute          │  │
│  │ • KHÔNG chứa business logic                           │  │
│  │ • KHÔNG gọi trực tiếp DAO                            │  │
│  │ • Dùng JSTL/EL thay vì scriptlet                     │  │
│  │ Ví dụ: spa-booking.jsp, checkout.jsp                 │  │
│  └───────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
```

### Luồng xử lý ví dụ — UC11: Select Treatment & Slot (BR-01)

```
Bước 1: Guest nhấn "Book Spa" trên trình duyệt
         → HTTP POST /spa/book

Bước 2: SpaSessionServlet (Controller)
         → Kiểm tra session: Guest đã login? Role = Guest?  [BR-03]
         → Lấy treatmentId, slotTime từ request
         → Gọi spaBookingService.bookSession(guestId, treatmentId, slotTime)

Bước 3: SpaSessionService (Service)
         → Bắt đầu transaction
         → Gọi spaSessionDao.findAvailableSlot(treatmentId, slotTime)  [BR-01]
         → Kiểm tra therapist + room đều trống
         → Gọi spaSessionDao.lockAndCreate(session)  [UPDLOCK, HOLDLOCK]
         → Gọi folioDao.addCharge(roomBookingId, amount)  [BR-07]
         → Commit transaction

Bước 4: SpaSessionServlet (Controller)
         → Set request attribute: booking result
         → Forward đến spa-booking-success.jsp

Bước 5: spa-booking-success.jsp (View)
         → Hiển thị: "Đặt lịch thành công"
         → Dùng ${booking.therapistName}, ${booking.slotTime}
```

---

## Rationale — Lý do

### Tại sao MVC tốt hơn các option khác trong context The Grand Haven?

1. **Map 1:1 vào Servlet/JSP** — Servlet chính là Controller, JSP chính là View, Java Bean chính là Model. Không cần thêm framework hay adapter nào.

2. **Truy vết rõ ràng từ Business Rule đến code** — Mỗi BR có đúng 1 nơi xử lý:
   - BR-01 (double-booking) → `SpaSessionService.bookSession()`
   - BR-03 (RBAC) → `AuthFilter` + `WHERE role = ?` trong DAO
   - BR-07 (folio) → `FolioService.addCharge()`

3. **6 người làm song song không đụng nhau** — Người viết JSP không cần biết SQL, người viết DAO không cần biết UI, người viết Service chỉ cần biết interface.

4. **Nhóm học được trong 1–2 tuần** — MVC với Servlet/JSP là kiến thức cơ bản của môn ISP392, có rất nhiều tài liệu tiếng Việt.

5. **Phân quyền tự nhiên ở 2 tầng (BR-03):**
   - Tầng Controller: `AuthFilter` chặn URL theo role
   - Tầng DAO: `WHERE therapist_id = ?` lọc dữ liệu theo role trong SQL

---

## Consequences — Hệ quả

**Positive:**
- Mỗi thành viên có thể code độc lập trên layer riêng (JSP, Service, DAO) mà không gây conflict Git.
- Dễ dàng truy vết: nhìn vào 1 Servlet biết nó phục vụ UC nào, gọi Service nào, Service gọi DAO nào.
- Kiểm thử từng layer riêng biệt: test DAO với dữ liệu mẫu, test Service với DAO giả lập.
- Tuân thủ BR-03 tự nhiên vì phân quyền nằm rõ ràng ở Controller (Filter) và DAO (SQL WHERE).
- Compliance dễ kiểm chứng: DPO/Auditor chỉ cần đọc Service layer để hiểu logic bảo mật.

**Negative (trade-offs accepted):**
- Controller có thể bị "phình to" nếu module phức tạp (ví dụ Module 3 Spa Scheduling có nhiều UC) → **Giảm thiểu:** tách nhỏ mỗi UC thành 1 Servlet riêng (ví dụ: `SelectTreatmentServlet`, `ConfirmBookingServlet`).
- Cần kỷ luật để không viết logic trong JSP → **Giảm thiểu:** Coding Convention sẽ quy định rõ: JSP chỉ dùng JSTL/EL, cấm scriptlet `<% %>`.
- Không có dependency injection tự động như Spring → **Giảm thiểu:** Tạo Service/DAO bằng factory method hoặc `new` trực tiếp, chấp nhận cho dự án sinh viên.

**Risks:**
- Nếu thành viên viết SQL trực tiếp trong Servlet (bỏ qua DAO) → vi phạm kiến trúc, mất truy vết.
  - **Mitigation:** Code review bắt buộc trước merge, dùng checklist trong Coding Convention.
- Nếu thành viên viết logic nghiệp vụ trong JSP → khó bảo trì.
  - **Mitigation:** Coding Convention cấm scriptlet, chỉ dùng JSTL `<c:if>`, `<c:forEach>`.

**Compliance Impact:** ⭐ *CASE 2.0*
- BR-03 (RBAC/Data Minimization) được đảm bảo ở 2 layer: Controller (AuthFilter) và DAO (SQL WHERE). Therapist không thể truy cập endpoint của Chef, và ngay cả nếu bypass Controller, SQL vẫn chặn dữ liệu.
- BR-04 (Explicit Consent) được xử lý trong `ConsentService` — dễ audit vì logic tập trung 1 chỗ.
- BR-05 (Right to Deletion) có 1 Service chuyên biệt `DeletionService` — DPO chỉ cần đọc file này.
- Nghị định 356/2025 và Luật Cư trú 2020 — mã hóa dữ liệu xử lý tại Service layer, DAO chỉ đọc/ghi dữ liệu đã mã hóa.

**Decisions unlocked (ADR tiếp theo có thể viết):**
- ADR-002: Cấu trúc package Java và quy ước đặt tên file
- ADR-003: Chiến lược phân quyền (AuthFilter + DAO-level filtering)
- ADR-004: Chiến lược quản lý transaction và connection pooling
- ADR-005: Chiến lược mã hóa dữ liệu nhạy cảm

---

## §AI Prompt Constraint ⭐ CASE 2.0 — BẮT BUỘC

> **Đóng góp cốt lõi của CASE 2.0.** Đoạn text dưới đây sẽ được **inject trực tiếp** vào AI prompt khi implement tại Phase 5.
> Mỗi constraint phải **specific** và **actionable** — không generic.
> ADR thiếu section này = ADR chưa hoàn chỉnh theo CASE 2.0.

```
Theo ADR-001 (MVC Pattern):
1. PHẢI tách code thành 4 layer: Controller (Servlet) → Service → DAO → Model (POJO).
   KHÔNG được viết SQL trong Servlet. KHÔNG được gọi DAO trực tiếp từ Servlet.
2. Mỗi Servlet CHỈ phục vụ 1 Use Case. Đặt tên: [Feature]Servlet.java.
   Ví dụ: UC11 → SelectTreatmentServlet.java, UC21 → GenerateInvoiceServlet.java.
3. Mỗi Service method phải có comment ghi rõ BR-xxx hoặc UC-xxx mà nó implement.
   Ví dụ: // BR-01: Lock therapist + room in same transaction
4. JSP CHỈ được dùng JSTL (<c:if>, <c:forEach>) và EL (${...}). CẤM scriptlet <% %>.
   JSP KHÔNG được import java.sql.* hoặc gọi bất kỳ Service/DAO nào.
5. Phân quyền PHẢI kiểm tra ở 2 nơi:
   - Controller: AuthFilter kiểm tra role trước khi vào Servlet.
   - DAO: Câu SQL phải có WHERE lọc theo role/userId (BR-03).
6. Model (POJO) ứng với đúng 1 bảng trong `03-Design/Database/resort.sql`.
   Bảng snake_case → class PascalCase; cột snake_case → field camelCase.
   Ví dụ: bảng spa_session → class SpaSession, cột therapist_account_id → field therapistAccountId.
7. Connection database lấy từ utility class DbContext (DbContext.getConnection()). KHÔNG tạo connection trong Servlet hay JSP.
8. Mọi truy vấn SQL PHẢI dùng PreparedStatement. TUYỆT ĐỐI KHÔNG nối chuỗi String.
9. Thao tác đọc/ghi/xoá dữ liệu nhạy cảm (health_profile, guest_profile, payment, folio, xoá dữ liệu theo BR-05)
   PHẢI ghi audit bằng auditLogDao.insert(conn, auditLog) trong Service, CÙNG transaction (cùng Connection) với nghiệp vụ.
   DAO nhận Connection từ Service, KHÔNG tự mở connection riêng cho audit (nếu tự mở thì audit và nghiệp vụ không cùng commit/rollback).
   Cột action chỉ nhận CREATE / READ / UPDATE / DELETE (CK_audit_action). Ghi chi tiết vào entity_affected / details,
   ví dụ action = "DELETE", entity_affected = "health_profile" — KHÔNG dùng giá trị như "DELETE_HEALTH_DATA" (vi phạm CHECK, INSERT lỗi).
   KHÔNG ghi nội dung nhạy cảm vào details.
   AuditLogDao KHÔNG có method update/delete (Data Rule #9 — Audit Logs are Permanent).
10. Servlet khai báo URL bằng @WebServlet (không khai báo lại trong web.xml).
   Filter khai báo trong web.xml để cố định thứ tự EncodingFilter → AuthFilter → CsrfFilter (KHÔNG dùng @WebFilter).
```

---

## Phụ lục A — Sơ đồ truy vết MVC cho người mới

### Cách đọc code khi chưa quen — "Đi theo đường dây"

Nếu bạn **không phải dân code**, hãy đọc hệ thống như đọc bản đồ đường dây điện. Mỗi khi người dùng nhấn nút trên website, "dòng điện" (request) chạy qua đúng 5 trạm theo thứ tự:

```
[Trình duyệt]  →  [Servlet]  →  [Service]  →  [DAO]  →  [Database]
     ↑                                                       │
     └────────────────── [JSP] ←──────────────────────────────┘
```

**Ví dụ cụ thể: Khách đặt dịch vụ spa**

| Trạm | File | Làm gì | Tương đương đời thực |
|------|------|--------|---------------------|
| 1. Trình duyệt | `spa-booking.jsp` | Khách nhấn nút "Đặt lịch" | Khách điền form tại quầy |
| 2. Servlet | `SpaSessionServlet.java` | Kiểm tra khách có quyền, chuyển yêu cầu | Lễ tân nhận form, kiểm tra tên |
| 3. Service | `SpaSessionService.java` | Xử lý logic: phòng trống không? Therapist rảnh không? | Quản lý kiểm tra lịch |
| 4. DAO | `SpaSessionDao.java` + `SpaSessionDaoImpl.java` | Ghi vào database | Nhân viên ghi sổ |
| 5. Database | `resort.sql` | Lưu trữ dữ liệu | Kho hồ sơ |

**Muốn kiểm tra 1 tính năng, chỉ cần hỏi 3 câu:**
1. **URL nào?** → Tìm Servlet tương ứng
2. **Business Rule nào?** → Tìm comment `// BR-xxx` trong Service
3. **Bảng nào trong database?** → Tìm DAO tương ứng

---

## Phụ lục B — Code mẫu đủ 4 layer (UC05 Data Deletion, BR-05)

> Lấy từ code Module 1 đang có trên `main` (`DataDeletionServlet`, `DataDeletionServiceImpl`), viết lại cho **đúng rule 7–10**.
> Tên bảng và cột lấy đúng theo `03-Design/Database/resort (3).sql`. Chỉ để minh hoạ cấu trúc — module nào cũng làm theo khuôn này.

**Controller** — chỉ đọc request, gọi Service, chọn View (rule 1, 2, 10):

```java
@WebServlet("/health/delete")                       // Rule 10: URL khai báo bằng annotation
public class DataDeletionServlet extends HttpServlet {

    private final DataDeletionService dataDeletionService = new DataDeletionServiceImpl();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // AuthFilter (web.xml) đã chặn người chưa đăng nhập / sai role trước khi vào đây — BR-03
        HttpSession session = request.getSession(false);
        int accountId = (Integer) session.getAttribute("accountId");
        int guestProfileId = (Integer) session.getAttribute("guestProfileId");
        String confirmedPassword = request.getParameter("password");
        try {
            dataDeletionService.permanentDelete(guestProfileId, accountId, confirmedPassword);
            request.getRequestDispatcher("/views/health/deletion-success.jsp").forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error", "Lỗi khi xoá dữ liệu.");
            request.getRequestDispatcher("/views/health/profile.jsp").forward(request, response);
        }
    }
}
```

**Service** — mở transaction, gọi nhiều DAO trên **cùng 1 Connection**, ghi audit (rule 3, 7, 9):

```java
public class DataDeletionServiceImpl implements DataDeletionService {

    private final HealthProfileDao healthProfileDao = new HealthProfileDaoImpl();
    private final AuditLogDao auditLogDao = new AuditLogDaoImpl();

    // BR-05: Right to Deletion — xoá hồ sơ sức khoẻ và ghi audit trong CÙNG transaction
    @Override
    public void permanentDelete(int guestProfileId, int accountId, String confirmedPassword)
            throws SQLException {
        // (Bước kiểm tra mật khẩu xác nhận theo spec UC05 — lược bớt trong mẫu này)
        try (Connection conn = DbContext.getConnection()) {      // Rule 7
            conn.setAutoCommit(false);
            try {
                int rows = healthProfileDao.hardDeleteByGuestProfileId(conn, guestProfileId);

                AuditLog log = new AuditLog();
                log.setAccountId(accountId);
                log.setAction("DELETE");                          // CK_audit_action
                log.setEntityAffected("health_profile");
                log.setTimestamp(LocalDateTime.now());
                log.setDetails("{\"rowsDeleted\": " + rows + "}"); // không ghi nội dung y tế
                auditLogDao.insert(conn, log);                    // Rule 9: cùng conn

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();                                  // xoá và audit cùng huỷ
                throw e;
            }
        }
    }
}
```

**DAO** — chỉ SQL, PreparedStatement, nhận Connection từ Service (rule 8, 9):

```java
public interface AuditLogDao {
    void insert(Connection conn, AuditLog auditLog) throws SQLException;
    // KHÔNG có update/delete — Data Rule #9: Audit Logs are Permanent
}

public class AuditLogDaoImpl implements AuditLogDao {
    @Override
    public void insert(Connection conn, AuditLog auditLog) throws SQLException {
        String sql = "INSERT INTO audit_log (account_id, action, entity_affected, [timestamp], details) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {  // KHÔNG đóng conn ở đây
            ps.setInt(1, auditLog.getAccountId());
            ps.setString(2, auditLog.getAction());
            ps.setString(3, auditLog.getEntityAffected());
            ps.setTimestamp(4, Timestamp.valueOf(auditLog.getTimestamp()));
            ps.setString(5, auditLog.getDetails());
            ps.executeUpdate();
        }
    }
}
```

**View** — `deletion-success.jsp` chỉ dùng JSTL/EL, không scriptlet, không gọi DAO (rule 4).

---

## Lịch sử thay đổi

| Ngày | Người sửa | Nội dung |
|------|-----------|----------|
| 2026-10-01 | Cảnh | Tạo ADR-001 (`22e868f`); đổi tên dự án Xoai Aura Retreat → The Grand Haven, đồng bộ schema snake_case (`c75c5f7`) |
| 2026-10-07 | Cảnh | Rule 7 dùng `DbContext`; thêm rule 9 (audit cùng transaction) và rule 10 (`@WebServlet`, filter trong web.xml) (`ed63d1b`) |
| 2026-10-10 | Cảnh | Gộp `ADR-001_MVC-Architecture-Pattern.md` của Huy vào file này rồi xoá file đó; đổi tên ví dụ DAO sang đuôi `Dao` theo Coding-Convention; rule 9 ghi rõ `insert(conn, auditLog)` và giá trị cột `action`; thêm Phụ lục B code mẫu |

---
*Template version 2.0 — PrivacyOps Architecture Team — Tích hợp CASE 2.0*
*Section đánh dấu ⭐ là bổ sung mới từ CASE 2.0 methodology.*
