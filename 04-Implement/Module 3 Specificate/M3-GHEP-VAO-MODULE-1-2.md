# Ghép Module 3 (Spa) vào nhánh `module-1-and-2` (M1 + M2 + M6)

Thư mục đích: `05-Development\TheGrandHeaven-Merged\TheGrandHeaven-Merged`
Ngày: 2026-10-26 · Người thực hiện: Trường (M3)

## 1. Đã thêm (chỉ file mới của M3)

| Nhóm | Số file | Vị trí |
|---|---|---|
| Java M3 | 125 | `src/java/com/grandhaven/{constant,controller/spa,dao,dao/impl,dto,model,service,service/impl,spa/support,util}` |
| i18n | 2 | `src/java/com/grandhaven/i18n/spa.properties`, `spa_en.properties` |
| Web | 18 | `web/views/spa/*` (10 JSP + 6 jspf), `web/views/pages/spa-intro.jsp`, `web/css/spa-intro.css`, `web/assets/css/gh-spa.css`, `web/assets/js/gh-spa*.js` |
| Test | 19 | `test/com/grandhaven/...` (JUnit 5, cần thêm thư viện JUnit khi chạy test; không ảnh hưởng Clean and Build) |

Không chép: `dao/ItineraryDao.java`, `dto/response/StayMemberDto.java` (bản của M2 trong nhánh đã tương thích), ảnh spa (đã có sẵn).

## 2. Sửa MỘT file dùng chung (chỉ thêm, không đổi phần cũ) — báo Tuyết

`model/SpaService.java` (Module 1): thêm trường `descriptionEn` + getter/setter và constructor 7 tham số. Mọi code cũ của M1/M2/M6 vẫn biên dịch.

## 3. BẮT BUỘC sửa trước khi chạy (file của người khác — cần báo nhóm)

1. **`controller/pages/PublicPagesServlet.java` (M1)** đang map `/spa`, trùng với `SpaIntroServlet` của M3 (`@WebServlet("/spa")`). Hai servlet cùng URL làm Tomcat **không deploy được**. Cách sửa gọn nhất: bỏ `"/spa"` khỏi `urlPatterns` và bỏ `case "/spa"`:
   ```java
   @WebServlet(urlPatterns = {"/dining"})
   ```
   (`views/pages/spa.jsp` của M1 sẽ không còn được dùng.)
2. **`web/WEB-INF/web.xml`**: thêm tham số cấu hình Spa (nếu thiếu, code dùng mặc định 08:00 / bước 30 phút, sai so với quyết định họp: 09:00 / 15 phút):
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
   <context-param><param-name>spa.therapist.breakMinutes</param-name><param-value>15</param-value></context-param>
   <context-param><param-name>spa.devLogin.enabled</param-name><param-value>false</param-value></context-param>
   ```
   Mẫu có sẵn trong `Merge Project/project-merge-code/web/WEB-INF/web.xml`.
3. **Biến môi trường mã hoá**: đặt `GH_DATA_KEY` (khoá AES cho ghi chú thể chất M3) cùng với `AES_SECRET_KEY` hiện có của M1.

## 4. Nên làm (không chặn chạy)

- `controller/dashboard/DashboardServlet.java` (M1): với vai trò Spa Therapist chuyển tới `/spa/therapist/schedule`.
- `reception/fragments/rc-top.jspf` (M2): thêm liên kết "Spa & Therapy" → `/spa/reception` vào menu lễ tân (trang `reception-spa.jsp` dùng được layout hiện tại, chỉ thiếu mục menu).
- `web/sql/resort.sql`: bổ sung các kiểm tra phía database 51070–51082 của M3 (phụ trợ; code Java đã tự kiểm tra).
- Cấu hình NetBeans: `test.src.dir=test` đã đúng; muốn chạy test cần thêm JUnit 5 vào `javac.test.classpath`.

## 5. Kiểm tra đã làm

- Biên dịch toàn bộ (code M1+M2+M6 trong nhánh + M3): thành công, 138 lớp.
- 86/86 test M3 đạt (chạy trên bộ giả lập JUnit, không có SQL Server).
- File web đã đối chiếu mã băm với bản đã commit trong git (khớp 100%); các file trong thư mục đích đã đối chiếu kích thước sau khi ghi.
- Chưa chạy được: Tomcat + SQL Server thật (môi trường kiểm tra không có) — cần Clean and Build rồi thử `/spa`, `/spa-services`, `/spa/schedule`, `/spa/reception`.
