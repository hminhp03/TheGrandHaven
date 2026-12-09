# Code Generation Rules — 05-Development

> File này được tự động load khi agent làm việc với code trong thư mục `05-Development/`.
> Bổ sung cho `AGENTS.md` ở workspace root.

---

## TRƯỚC KHI VIẾT BẤT KỲ DÒNG CODE NÀO

1. Đọc `03-Design/Coding-Convention.md` v2.0 — đặc biệt:
   - **Phụ lục B** (mapping 31 bảng `03-Design/Database/resort.sql` → class Java)
   - **Mục 5** (tên bảng/cột SQL snake_case → class PascalCase, field camelCase)
   - **Mục 4.4** (tên method chuẩn CRUD: `findById`, `insert`, `update`, `delete`)

2. Đọc `03-Design/ADR-001_MVC-Pattern.md` — đặc biệt:
   - **§AI Prompt Constraint** (8 constraint cụ thể)

---

## CHECKLIST TỰ ĐỘNG KHI TẠO FILE MỚI

Khi tạo file Java mới, agent PHẢI tự kiểm tra:

- [ ] File nằm đúng package theo Coding Convention mục 3
- [ ] Tên file đúng pattern: `[Entity]Dao.java`, `[Entity]DaoImpl.java`, `[Feature]Servlet.java`...
- [ ] Javadoc đầu file có: Layer, Module, UC, BR, @author
- [ ] DAO/Service có Interface riêng + Implementation trong sub-package `impl/`
- [ ] Model field dùng `BigDecimal` cho tiền, `LocalDate`/`LocalDateTime` cho ngày
- [ ] Tên bảng và cột trong SQL query khớp **snake_case** trong resort.sql
- [ ] PreparedStatement với `?`, không nối chuỗi
- [ ] Controller dùng DTO, không dùng Entity trực tiếp

---

## MAPPING NHANH: Bảng → File cần tạo

Khi implement cho 1 bảng (ví dụ `spa_session`), tạo đúng 4 file:

```
model/SpaSession.java                ← Entity
dao/SpaSessionDao.java               ← DAO Interface
dao/impl/SpaSessionDaoImpl.java      ← DAO Implementation
dto/response/SpaSessionResponse.java ← Response DTO (nếu cần)
```
