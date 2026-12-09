# Review Module 4: Dietary F&B (Ẩm thực theo chế độ)

> Dự án **The Grand Haven**. Module 4 do **Nguyễn Đức Cảnh** phụ trách (UC16–UC20). Tài liệu được tạo tự động từ mã nguồn ngày 2026-11-25: mọi số dòng trong tài liệu là số dòng **thật** của code tại thời điểm tạo. Sửa code làm lệch dòng thì cần tạo lại tài liệu.

**Mục lục**
- 1. Module 4 làm gì
- 2. Công nghệ và cách chạy
- 3. Cấu trúc thư mục mã nguồn
- 4. Kiến trúc MVC và vòng đời một request
- 5. URL nào chạy file nào, và vì sao
- 6. Chi tiết từng Servlet
- 7. Tầng Service: luật nghiệp vụ
- 8. Tầng DAO và câu SQL
- 9. Database: bảng của Module 4 và bảng của module khác
- 10. Frontend: JSP, JSPF, JavaScript, CSS
- 11. Bấm nút nào thì code nào chạy (toàn bộ nút)
- 12. Luồng end-to-end theo kịch bản
- 13. Hồ sơ sức khoẻ và lọc dị ứng
- 14. Liên kết với các module khác
- 15. Bảo mật và tính toàn vẹn dữ liệu
- 16. Mã lỗi M4-0xx
- 17. Cách đọc các comment đánh dấu trong code
- 18. Câu hỏi vấn đáp thường gặp
- 19. Lệnh SQL cho từng phần (demo trong SSMS)

## 1. Module 4 làm gì

Module 4 cho **khách đang ở villa** chọn trước các bữa ăn trong gói (sáng / trưa / tối), gọi thêm món tính tiền vào hoá đơn villa, và cho **bếp** nhận đơn, đổi trạng thái tới khi giao món. Thực đơn hiện ra **đã được lọc theo dị ứng và chế độ ăn** của khách.

| Use case | Tên | Người dùng | Trang chính |
|---|---|---|---|
| UC16 | Chọn trước bữa ăn hằng ngày (Pre-select daily meals) | Guest | `/fnb/meals` → `meal-selection.jsp` |
| UC17 | Bảng chuẩn bị món của bếp (Meal prep dashboard) | Chef, F&B Staff | `/fnb/chef/dashboard` → `chef-dashboard.jsp` |
| UC18 | Cập nhật trạng thái đơn (Update meal order status) | Chef, F&B Staff | `POST /fnb/chef/order-status` |
| UC19 | Gọi thêm món à-la-carte, tính vào hoá đơn villa | Guest | `/fnb/alacarte` → `alacarte-selection.jsp` |
| UC20 | Ẩn hồ sơ y tế với người không cần (Mask medical history) | F&B Staff không thấy dị ứng | bảng bếp và chi tiết phiếu |

Trang công khai **`/dining`** (`web/views/pages/dining.jsp`) là cửa vào: giới thiệu nhà hàng, cuốn thực đơn lật trang, đồng hồ bữa ăn, và các nút **Đặt món ngay** dẫn vào `/fnb/meals`.

## 2. Công nghệ và cách chạy

- **Java Servlet (Jakarta EE)** chạy trên **Apache Tomcat 10.1**. Trên máy demo, Tomcat chạy ở cổng **9999**.
- **JSP + JSTL** (`c:`, `fmt:`, `fn:`) để vẽ HTML. **JavaScript thuần** (không framework) để thao tác tại chỗ: đổi ngày, gửi form ngầm, polling trạng thái.
- **JDBC + SQL Server**, database **TheGrandHaven**. Chuỗi kết nối mặc định ở `util/DbContext.java`: `jdbc:sqlserver://localhost:1433;databaseName=TheGrandHaven`.
- **Context path** `/TheGrandHaven`, khai báo trong `conf/Catalina/localhost/TheGrandHaven.xml`, trỏ vào `build/web`. Vì vậy địa chỉ đầy đủ là `http://localhost:9999/TheGrandHaven/fnb/meals`.
- **Đa ngôn ngữ Anh / Việt:** `i18n/fnb.properties`, `fnb_en.properties`, `fnb_vi.properties`, đọc qua `FnbI18nUtil` và thẻ `fmt:message`.
- **Giờ phục vụ và giờ chốt** đọc từ `web.xml` (context-param `fnb.serve.breakfast|lunch|dinner`, `fnb.cutoff.minutes`, `fnb.change.window.minutes`). Hiện `web.xml` không khai báo, nên dùng giá trị mặc định trong `KitchenCutoffUtil`: sáng **07:00**, trưa **12:00**, tối **18:30**, chốt trước giờ phục vụ **120 phút**, được sửa trong **5 phút** sau khi đặt.

## 3. Cấu trúc thư mục mã nguồn

Gốc project: `05-Development/TheGrandHeaven/`. Java nằm trong `src/java/com/grandhaven/`, giao diện nằm trong `web/`.

### 3.1. Controller: `controller/fnb/` (nhận request)
| File | Số dòng | Vai trò |
|---|---|---|
| `controller/fnb/PreselectMealServlet.java` | 351 | Chọn món, xác nhận, huỷ bữa: `/fnb/meals`, `/fnb/meals/confirmation`, `/fnb/meals/cancel` |
| `controller/fnb/OrderAlacarteServlet.java` | 323 | Gọi thêm món: `/fnb/alacarte` |
| `controller/fnb/StaySelectServlet.java` | 128 | Chọn villa khi khách ở nhiều villa: `/fnb/stays` |
| `controller/fnb/MealPrepDashboardServlet.java` | 95 | Bảng bếp: `/fnb/chef/dashboard` |
| `controller/fnb/MealOrderDetailServlet.java` | 95 | Chi tiết một phiếu bếp: `/fnb/chef/order` |
| `controller/fnb/UpdateMealOrderStatusServlet.java` | 129 | Đổi trạng thái phiếu: `POST /fnb/chef/order-status` |
| `controller/fnb/FnbGuard.java` | 457 | Hàm dùng chung cho mọi servlet M4: kiểm tra đăng nhập / vai trò, mã `_csrf`, đổi accountId → guestProfileId, chọn villa, lời nhắn flash, đọc giờ chốt |

### 3.2. Service: luật nghiệp vụ
| File | Số dòng | Vai trò |
|---|---|---|
| `service/MealOrderService.java` | 141 | Interface: các nghiệp vụ chọn món và bếp |
| `service/impl/MealOrderServiceImpl.java` | 1808 | Cài đặt chính: dựng ngày, lưu món, huỷ, bảng bếp, đổi trạng thái, danh sách villa |
| `service/ExtraFbService.java` | 64 | Interface: gọi thêm món |
| `service/impl/ExtraFbServiceImpl.java` | 437 | Cài đặt: thực đơn gọi thêm, đặt đơn và ghi tiền vào folio |
| `service/impl/FnbServiceSupport.java` | 194 | Hàm dùng chung: đổi Model → DTO, ghi `audit_log`, rollback, làm tròn tiền, lỗi nội bộ |

### 3.3. DAO: chạy SQL
| File | Số dòng | Vai trò |
|---|---|---|
| `dao/DailyMealOrderDao.java` | 102 | Interface đơn bữa trong gói |
| `dao/impl/DailyMealOrderDaoImpl.java` | 645 | SQL bảng `daily_meal_order`, `meal_order_item` |
| `dao/ExtraFbOrderDao.java` | 78 | Interface đơn gọi thêm |
| `dao/impl/ExtraFbOrderDaoImpl.java` | 404 | SQL bảng `extra_fb_order`, `extra_fb_order_item` |
| `dao/MenuItemDao.java` | 52 | Interface món ăn |
| `dao/impl/MenuItemDaoImpl.java` | 429 | SQL bảng `menu_item` (Module 4 đọc; Admin thêm / sửa) |
| `dao/impl/HealthProfileDaoImpl.java` | 340 | **Dùng chung với Module 1.** Module 4 dùng 4 hàm đọc dị ứng / chế độ ăn |
| `dao/impl/RoomBookingDaoImpl.java` | 761 | **Dùng chung với Module 2.** Module 4 dùng `findActiveStayDetailsForGuest` (villa đang ở) |

### 3.4. Model, DTO, hằng số, tiện ích
- **Model** (`model/`): `DailyMealOrder`, `MealOrderItem`, `ExtraFbOrder`, `ExtraFbOrderItem`, `MenuItem`. Mỗi lớp ứng với một bảng.
- **DTO request** (`dto/request/`): `DaySelectionRequest` (cả ngày), `MealSelectionRequest` (một bữa), `ExtraFbOrderRequest`, `KitchenOrderRef` (mã phiếu bếp `MEAL-…` / `EXTRA-…`).
- **DTO response** (`dto/response/`): `DayPlanResponse` (dữ liệu cả trang chọn món), `DayTab` (ô ngày), `MealSection` (một bữa), `MenuChoice`, `MenuItemDto`, `FilteredMenuResponse`, `ActiveStay` (villa đang ở), `ExtraFbOrderResponse`, `PrepDashboardResponse`, `MealSummary`, `KitchenOrderCard`, `KitchenOrderRow`, `KitchenDietFlag`.
- **Hằng số** (`constant/`): `FnbErrorCode` (mã lỗi M4-0xx), `MealOrderStatus` (trạng thái và bước hợp lệ), `KitchenRole` (Chef / F&B Staff / Admin được làm gì), `MealTime` (Breakfast / Lunch / Dinner).
| File | Số dòng | Vai trò |
|---|---|---|
| `util/KitchenCutoffUtil.java` | 322 | Giờ phục vụ, giờ chốt, cửa sổ 5 phút sửa |
| `util/MenuSafetyUtil.java` | 359 | **Lọc món theo dị ứng / chế độ ăn** |
| `util/MealPlanUtil.java` | 152 | Gói ăn gồm bữa nào; gói "lunch or dinner" |
| `util/FnbDisplayUtil.java` | 108 | Định dạng ngày giờ, tiền để hiển thị |
| `util/FnbI18nUtil.java` | 407 | Dịch Anh / Việt, câu lỗi theo mã |

- **Filter:** `filter/DishImageFilter.java`, gắn ở `web.xml` cho `/dining`, `/fnb/meals`, `/fnb/alacarte`. Filter này đặt sẵn ảnh món (`dishImg`) và nội dung trang Ẩm thực (`diningContent`) vào request trước khi servlet chạy.
- **Ngôn ngữ:** `i18n/fnb*.properties`.

### 3.5. Giao diện: `web/`
| File | Số dòng | Vai trò |
|---|---|---|
| `web/views/fnb/meal-selection.jsp` | 403 | Trang chọn món trong ngày |
| `web/views/fnb/meal-order-confirmation.jsp` | 271 | Trang "Bữa ăn của bạn đã được xác nhận" + thanh theo dõi đơn |
| `web/views/fnb/alacarte-selection.jsp` | 280 | Trang gọi thêm món |
| `web/views/fnb/stay-selection.jsp` | 117 | Trang chọn villa |
| `web/views/demo/chef-dashboard.jsp` | 119 | Bảng bếp |
| `web/views/fnb/meal-order-detail.jsp` | 190 | Chi tiết một phiếu bếp |
| `web/views/pages/dining.jsp` | 1155 | Trang Ẩm thực công khai (`web/views/pages/`) |

Các mảnh JSPF dùng chung (nhúng bằng `<%@ include %>`): `_head` (thẻ head, CSS), `_guest-header` (menu trên + tab portal), `_guest-intro` (đoạn mở đầu + thẻ villa), `_guest-steps` (thanh bước Chọn món → Xác nhận → Gọi thêm), `_guest-days` (hàng 7 ô ngày + nút tuần), `_guest-track` (thanh theo dõi đơn), `_edit-lock` (thanh khoá sửa 5 phút), `_guest-preferences` (hồ sơ ăn uống), `_guest-gallery`, `_guest-footer`, `_diet-tags`, `_diet-legend`, `_chef-flags` (nhãn dị ứng cho bếp), `_staff-sidebar`, `_staff-topbar`.

| File | Số dòng | Vai trò |
|---|---|---|
| `web/js/fnb.js` | 1614 | JS trang khách: +/−, tính tổng, đổi ngày / tuần tại chỗ, gửi form ngầm, polling trạng thái, đổi ngôn ngữ, hỏi khi rời trang |
| `web/js/fnb-chef.js` | 703 | JS trang bếp: hỏi xác nhận, gửi đổi trạng thái ngầm, tự làm mới 30 giây, ẩn phiếu |
| `web/js/fnb-filter.js` | 215 | JS bộ lọc bảng bếp (tìm, chip bữa, chỉ dị ứng) |
| `web/js/fnb-lock.js` | 83 | JS tự làm mờ nút "Sửa món" khi hết 5 phút |
| `web/js/fnb-alacarte-date.js` | 38 | JS trang gọi thêm: đổi ngày thì cập nhật danh sách bữa còn chọn được |
| `web/css/fnb.css` | 2668 | CSS chính của Module 4 |
| `web/css/fnb-filter.css` | 52 | CSS bộ lọc bếp |
| `web/css/fnb-lock.css` | 60 | CSS thanh khoá sửa |

## 4. Kiến trúc MVC và vòng đời một request

```
Trình duyệt ──HTTP──▶ Tomcat ──▶ Filter (DishImageFilter…) ──▶ Servlet (Controller)
                                                                │  FnbGuard: đăng nhập? vai trò? _csrf?
                                                                ▼
                                                     Service (luật nghiệp vụ, transaction)
                                                                ▼
                                                     DAO (JDBC, SQL) ──▶ SQL Server (TheGrandHaven)
                                                                │
Servlet ◀── kết quả (DTO) ──────────────────────────────────────┘
   ├─ GET  : request.setAttribute(...) rồi forward sang JSP (View) ──▶ HTML trả về trình duyệt
   └─ POST : lưu xong thì sendRedirect sang trang GET (Post/Redirect/Get)
```

- **Model** = lớp trong `model/` + DTO; **View** = JSP; **Controller** = Servlet. Servlet không viết SQL, JSP không gọi database.
- **Post/Redirect/Get (PRG):** sau khi lưu (POST), servlet không vẽ trang ngay mà `sendRedirect` sang một địa chỉ GET. Khách bấm F5 chỉ tải lại GET, **không gửi lại form**, nên không bị đặt trùng.
- **Gửi ngầm bằng JavaScript:** trên trang khách, `fnb.js` chặn việc trình duyệt tự tải lại trang. Nó gửi request bằng `fetch`, nhận HTML trả về rồi thay phần nội dung. Server vẫn xử lý **y hệt** như form bình thường (cùng servlet, cùng PRG). Tắt JavaScript thì trang vẫn chạy, chỉ là tải lại cả trang.
- **Transaction:** những thao tác ghi nhiều bảng (lưu cả ngày, gọi thêm có tính tiền, đổi trạng thái) đều nằm trong một transaction: `setAutoCommit(false)` → các lệnh → `commit()`. Có lỗi thì `rollback`, không lưu nửa vời.

## 5. URL nào chạy file nào, và vì sao

**Vì sao một URL tới được đúng servlet?** Khi khởi động, Tomcat **quét annotation `@WebServlet`** trên các lớp servlet và ghi lại bảng `urlPatterns` → servlet. Khi request tới, Tomcat bỏ phần context path `/TheGrandHaven`, lấy phần còn lại (ví dụ `/fnb/meals`) và tìm theo thứ tự ưu tiên: **khớp chính xác** → khớp tiền tố (`/abc/*`) → khớp đuôi (`*.jsp`) → servlet mặc định. Tất cả URL của Module 4 là khớp chính xác. Tomcat gọi `service()` của servlet, hàm này chuyển sang `doGet` hoặc `doPost` theo phương thức HTTP.

**Vì sao không gõ thẳng tên file JSP?** Các JSP của Module 4 nằm trong `web/views/fnb/`. Servlet chuẩn bị dữ liệu xong mới `forward` sang JSP, nên JSP luôn có đủ dữ liệu. `forward` xảy ra **bên trong server**: thanh địa chỉ vẫn hiện URL của servlet, không hiện tên file JSP.

| URL (sau `/TheGrandHaven`) | Phương thức | File xử lý | Gọi tiếp | Trang hiện ra (View) |
|---|---|---|---|---|
| `/dining` | GET | `PublicPagesServlet.java` (controller/pages, dùng chung) + `DishImageFilter` | – | `views/pages/dining.jsp` |
| `/fnb/meals` | GET | `PreselectMealServlet.java` dòng **67** → doGet dòng 108 | render dòng 271 → `getDayPlan` | `meal-selection.jsp` (`VIEW_SELECTION` dòng 72); ngày đã đặt mà không có `edit=1` thì redirect sang `/confirmation` (dòng 322) |
| `/fnb/meals?edit=1` | GET | như trên; `preferSummary = false` (dòng 132) | | luôn hiện `meal-selection.jsp` để sửa |
| `/fnb/meals/confirmation` | GET | như trên; `confirmation = true` (dòng 128) | | `meal-order-confirmation.jsp` (`VIEW_CONFIRMATION` dòng 74) |
| `/fnb/meals` | POST | PreselectMealServlet.java doPost dòng 156 | `saveDaySelections` (dòng 200) | redirect `/fnb/meals/confirmation` (dòng 209); lỗi thì vẽ lại `meal-selection.jsp` (dòng 219) |
| `/fnb/meals/cancel` | POST | PreselectMealServlet.java doPost, nhánh huỷ dòng 181 | `cancelSelection` | redirect về `/fnb/meals?edit=1`. GET vào địa chỉ này bị trả **405** (dòng 120) |
| `/fnb/alacarte` | GET | `OrderAlacarteServlet.java` dòng **60** → doGet dòng 101 | render dòng 195 → `getDayPlan`, `getAlacarteMenu` | `alacarte-selection.jsp` (forward dòng 266) |
| `/fnb/alacarte` | POST | OrderAlacarteServlet.java doPost dòng 131 | `extraFbService.placeOrder` (dòng 171) | redirect `/fnb/meals/confirmation` (dòng 180); lỗi thì vẽ lại trang gọi thêm |
| `/fnb/stays` | GET | `StaySelectServlet.java` dòng **47** → doGet dòng 76 | `listStays` | `stay-selection.jsp` (dòng 125); chỉ 1 villa thì redirect thẳng (dòng 104) |
| `/fnb/chef/dashboard` | GET | `MealPrepDashboardServlet.java` dòng **32** → doGet dòng 60 | `getPrepDashboard` | `chef-dashboard.jsp` (dòng 92) |
| `/fnb/chef/order?ref=…` | GET | `MealOrderDetailServlet.java` dòng **33** → doGet dòng 60 | `getKitchenOrderDetail` | `meal-order-detail.jsp` (dòng 92) |
| `/fnb/chef/order-status` | POST | `UpdateMealOrderStatusServlet.java` dòng **38** → doPost dòng 72 | `updateStatus` (dòng 104) | redirect về bảng bếp hoặc trang chi tiết (dòng 126). GET bị chặn (dòng 58) |
| `/auth/login` | GET/POST | `LoginServlet.java` (Module 1) | | chưa đăng nhập mà vào `/fnb/*` thì `FnbGuard.requireRole` (dòng 76) chuyển sang đây |

**File tĩnh:** `/js/fnb*.js`, `/css/fnb*.css`, ảnh. Tomcat trả thẳng bằng servlet mặc định, không qua servlet nào của Module 4.

## 6. Chi tiết từng Servlet

### 6.1. `PreselectMealServlet`: chọn món, xác nhận, huỷ
**doGet** (dòng 108):
1. Dòng 111: `FnbGuard.requireRole(..., GUEST)`. Chưa đăng nhập thì chuyển sang `/auth/login`; không phải khách thì lỗi 403 **M4-004**.
2. Dòng 120: GET vào `/fnb/meals/cancel` thì trả 405, vì huỷ chỉ được làm bằng POST.
3. Dòng 124: `moveFlash` chuyển lời nhắn một-lần (ví dụ "Đã xác nhận món") từ session sang request.
4. Dòng 128: địa chỉ là `/confirmation` thì là trang xác nhận. Dòng 132: không có `edit=1` thì `preferSummary = true`.
5. Dòng 140: gọi `render(...)`.

**render** (dòng 271): hàm dựng trang, dùng cho cả GET và lúc POST bị lỗi.
1. Dòng 275: đổi `accountId` → `guestProfileId` (`FnbGuard.guestProfileId`, có nhớ trong session).
2. Dòng 277: lấy các villa đang ở. Dòng 281: chọn villa (theo `?stay=`, theo session, hoặc villa duy nhất). Dòng 283: ở 2 villa trở lên mà chưa chọn thì redirect sang `/fnb/stays`.
3. Dòng 297: `mealOrderService.getDayPlan(...)` lấy dữ liệu 3 bữa của ngày.
4. Dòng 305: ngày đã đặt món mà không phải đang sửa thì redirect sang `/fnb/meals/confirmation` (dòng 322).
5. Dòng 330: `request.setAttribute("plan", plan)` gửi dữ liệu sang JSP. Không có villa (M4-003) thì đặt `blockingError` (dòng 338).
6. Dòng 348: `forward` sang JSP.

**doPost** (dòng 156):
1. Dòng 159: đọc form bằng UTF-8 (ghi chú tiếng Việt). Dòng 161: kiểm tra khách. Dòng 168: kiểm tra mã `_csrf`, sai thì 403.
2. Dòng 181: địa chỉ là `/cancel` thì huỷ bữa (`cancelSelection`, dòng 186).
3. Dòng 195: chọn đúng villa. Dòng 200: `saveDaySelections(..., readDay(request, date))`. Hàm `readDay` (dòng 225) đọc các ô `meals`, `qty_<bữa>_<món>`, `note_<bữa>` thành `DaySelectionRequest`.
4. Thành công: dòng 204 cất lời nhắn, dòng 209 redirect sang trang xác nhận (PRG).
5. Lỗi nghiệp vụ: dòng 212 `catch (BusinessException)`, đặt câu lỗi rồi vẽ lại trang chọn món (dòng 219). Không redirect, để giữ được câu lỗi.

### 6.2. `OrderAlacarteServlet`: gọi thêm món
- **doGet** (dòng 101) → `render` (dòng 195): lấy villa, `getDayPlan` (dòng 215), danh sách ngày / bữa còn đặt được, `getAlacarteMenu` (dòng 245), rồi forward (dòng 266).
- **doPost** (dòng 131): kiểm tra khách và `_csrf` (dòng 143). Đọc mọi ô `qty_<mã món>` (dòng 157). Gọi `placeOrder` (dòng 171), thành công thì redirect sang trang xác nhận (dòng 180); lỗi thì `catch` (dòng 182) và vẽ lại trang.

### 6.3. `StaySelectServlet`: chọn villa
doGet (dòng 76): lấy villa (dòng 99). Chỉ 1 villa thì redirect thẳng tới trang đích (dòng 104); nhiều villa thì hiện `stay-selection.jsp` (dòng 125). Mỗi villa có nút **Đặt món cho biệt thự này**, dẫn tới `/fnb/meals?stay=<room_booking_id>`.

### 6.4. `MealPrepDashboardServlet` và `MealOrderDetailServlet`: bếp
- Dashboard doGet (dòng 60): `FnbGuard.requireKitchen` (dòng 63) chỉ cho Chef / F&B Staff / Admin. `getPrepDashboard(date, accountId, role.seesHealth())` (dòng 79), rồi forward (dòng 92).
- Detail doGet (dòng 60): `getKitchenOrderDetail` (dòng 78), rồi forward (dòng 92).

### 6.5. `UpdateMealOrderStatusServlet`: đổi trạng thái
doPost (dòng 72): kiểm tra vai trò bếp và `_csrf` (dòng 84); tính trang quay về (dòng 94); `updateStatus(ref, next, accountId, role, reason)` (dòng 104); redirect (dòng 126).

### 6.6. `FnbGuard`: hàm dùng chung
| Hàm | Dòng | Làm gì |
|---|---|---|
| `requireRole` | 76 | Đọc `accountId` (dòng 86) và `role` (dòng 99) trong session (Module 1 đặt lúc đăng nhập). Chưa đăng nhập thì redirect `/auth/login`, sai vai trò thì 403 |
| `requireKitchen` | 137 | Như trên, cho bếp; trả `KitchenAccess(accountId, role)` |
| `validCsrf` | 272 | So mã `_csrf` trong form với mã trong session (chống form giả mạo) |
| `guestProfileId` | 292 | Đổi accountId → guestProfileId; nhớ trong session để lần sau khỏi hỏi database |
| `moveFlash / flash` | 313 | Lời nhắn một-lần cho mẫu PRG |
| `selectedStay` | 396 | Chọn villa: `?stay=` → session → villa duy nhất. Không tin mã villa từ trình duyệt nếu nó không thuộc khách |
| `cutoffFrom` | 452 | Đọc giờ phục vụ / giờ chốt từ `web.xml`, không có thì dùng mặc định |

## 7. Tầng Service: luật nghiệp vụ

### 7.1. `MealOrderServiceImpl`
| Hàm | Dòng | Làm gì |
|---|---|---|
| `resolveGuestProfileId` | 176 | `SELECT guest_profile_id FROM guest_profile WHERE account_id = ?` (dòng 187) |
| `getDayPlan` | 251 | Dựng dữ liệu cả trang: lấy villa (dòng 267) → chọn villa `pickStay` (dòng 270) → đọc dị ứng của khách (dòng 284) và của người đi cùng (dòng 300) → với mỗi bữa gọi `buildSection` → đơn gọi thêm → 7 ô ngày |
| `buildSection` | 1046 | Một bữa: đọc món theo bữa → **lọc dị ứng** (dòng 1060) → còn mở không (dòng 1169) → mốc khoá (dòng 1172) → **sửa được không** (`editable`, dòng 1175) |
| `saveDaySelections` | 408 | Lưu cả ngày: kiểm tra villa thuộc khách (dòng 420) → đọc lại dị ứng (dòng 433) → **mở transaction** (dòng 451) → `saveMealInTx` cho từng bữa (dòng 464) → luật gói "trưa hoặc tối" (dòng 477) → **commit** (dòng 484); lỗi thì **rollback** (dòng 488) |
| `saveMealInTx` | 1198 | Một bữa: bữa có trong gói không (M4-008, dòng 1206), quá giờ chốt (M4-002, dòng 1236), đã chọn ở villa khác (M4-016, dòng 1252), quá 5 phút sửa (M4-017, dòng 1263), món hết (M4-005, dòng 1298), **món không an toàn** (M4-010, dòng 1307) → INSERT đơn (dòng 1349) hoặc sửa ghi chú (dòng 1358) → ghi lại món (dòng 1364) → audit (dòng 1367) |
| `cancelSelection` | 517 | Huỷ một bữa (chỉ khi còn trong 5 phút và trước giờ chốt) → `order_status = Cancelled` + audit |
| `getPrepDashboard` | 596 | Bảng bếp: đọc phiếu theo ngày, chia theo trạng thái; cờ dị ứng chỉ đọc khi được phép (dòng 618), mỗi lần đọc ghi audit READ |
| `getKitchenOrderDetail` | 713 | Chi tiết một phiếu (giống trên, cho một đơn) |
| `updateStatus` | 804 | Đổi trạng thái: vai trò được phép không (`mayMoveTo`, dòng 812) → đọc trạng thái có **khoá dòng** (dòng 852) → bước hợp lệ không (`canTransitionTo`, dòng 863) → UPDATE (dòng 875) → audit (dòng 890) → commit (dòng 898) |
| `listStays` | 929 | Danh sách villa Checked-In của khách |
| `pickStay` | 978 | Chọn villa: không có villa → M4-003 (dòng 982); nhiều villa chưa chọn → M4-015; mã villa không thuộc khách → M4-003 |

### 7.2. `ExtraFbServiceImpl`
- `getAlacarteMenu` (dòng 139): món gọi thêm còn bán. Thực đơn **không lọc** theo hồ sơ; khách tự xem nhãn "Contains".
- `placeOrder` (dòng 196): mở transaction (dòng 236) → giờ phục vụ chưa qua (dòng 230) → món còn bán (dòng 268) → **tìm hoá đơn villa đang Open, có khoá UPDLOCK** (dòng 293), không có thì **M4-006** (dòng 297) → INSERT đơn (dòng 322) → INSERT món (dòng 327) → **ghi dòng tiền vào `folio_line_item`** (dòng 354) → audit → commit (dòng 377).

### 7.3. Các luật quan trọng (dễ bị hỏi)
- **Giờ chốt:** đặt / sửa một bữa phải **trước giờ phục vụ 120 phút** (`KitchenCutoffUtil.cutoffAt` dòng 202, `isOpen` dòng 219). Ví dụ bữa tối 18:30 thì chốt lúc 16:30.
- **Cửa sổ 5 phút:** đơn đã đặt chỉ sửa / huỷ được trong 5 phút đầu, và không quá giờ chốt (`lockAt` dòng 243, `canChange` dòng 267). Sau mốc đó đơn coi như đã chuyển cho bếp. Trên giao diện, `fnb-lock.js` (`tick`, dòng 42) tự làm mờ nút "Sửa món"; server vẫn kiểm tra lại (M4-017).
- **Số suất:** mỗi bữa tối đa bằng số khách của booking (`guest_count`).
- **Gói ăn:** chỉ được chọn các bữa mà gói có (`retreat_package.included_meal_plan`, `MealPlanUtil`). Gói "lunch or dinner" chỉ được chọn **một** trong hai (M4-014).
- **Villa:** chỉ đặt cho villa **Checked-In** mà khách là người đặt hoặc thành viên. Server không tin `room_booking_id` gửi từ trình duyệt (BR-03).
- **Trạng thái bếp** (`MealOrderStatus.canTransitionTo`): Ordered → Preparing → Ready for Delivery → Delivered → (Returned). Từ Ordered còn có thể sang Cancelled (khách huỷ). **Chef** chỉ chuyển sang Preparing / Ready for Delivery; **F&B Staff** chỉ chuyển sang Delivered / Returned (`KitchenRole.mayMoveTo`).

## 8. Tầng DAO và câu SQL

| Thao tác | File : dòng | Câu SQL |
|---|---|---|
| Tạo đơn bữa | `DailyMealOrderDaoImpl.java` : 350 | `INSERT INTO daily_meal_order (...)` |
| Xoá món cũ của bữa | `DailyMealOrderDaoImpl.java` : 417 | `DELETE FROM meal_order_item WHERE meal_order_id = ?` |
| Thêm món của bữa | `DailyMealOrderDaoImpl.java` : 430 | `INSERT INTO meal_order_item (...)` |
| Sửa ghi chú | `DailyMealOrderDaoImpl.java` : 468 | `UPDATE daily_meal_order SET special_instructions = ?` |
| Đổi trạng thái bữa | `DailyMealOrderDaoImpl.java` : 496 | `UPDATE daily_meal_order SET order_status = ? WHERE meal_order_id = ? AND order_status = ?` |
| Phiếu bếp (JOIN) | `DailyMealOrderDaoImpl.java` : 68 | `daily_meal_order JOIN room_booking JOIN meal_order_item JOIN menu_item` |
| Tạo đơn gọi thêm | `ExtraFbOrderDaoImpl.java` : 78 | `INSERT INTO extra_fb_order (...)` |
| Thêm món gọi thêm | `ExtraFbOrderDaoImpl.java` : 136 | `INSERT INTO extra_fb_order_item (...)` |
| Đổi trạng thái gọi thêm | `ExtraFbOrderDaoImpl.java` : 261 | `UPDATE extra_fb_order SET order_status = ? WHERE ... AND order_status = ?` |
| Món còn bán theo bữa | `MenuItemDaoImpl.java` : 63 | `SELECT ... FROM menu_item WHERE meal_type = ? AND is_available = 1` |
| Món theo mã (khoá đọc) | `MenuItemDaoImpl.java` : 314 | `SELECT ... FROM menu_item WITH (HOLDLOCK) WHERE menu_item_id IN (...)` |
| Dị ứng của khách (M1) | `HealthProfileDaoImpl.java` : 163 | `SELECT ... FROM health_profile WHERE guest_profile_id = ? AND data_category IN ('FOOD_ALLERGY','DIETARY_PREFERENCE') AND consent_given = 1 AND is_deleted = 0` |
| Dị ứng người đi cùng | `HealthProfileDaoImpl.java` : 177 | `health_profile theo residence_declaration của villa` |
| Cờ dị ứng cho bếp | `HealthProfileDaoImpl.java` : 189 | `health_profile theo đơn trong ngày` |
| Villa đang ở (M2) | `RoomBookingDaoImpl.java` : 678 | `room_booking JOIN booking JOIN retreat_package WHERE status = 'Checked-In' AND (người đặt = ? OR EXISTS room_booking_member)` |

Điều kiện `AND order_status = ?` trong lệnh UPDATE trạng thái là **khoá lạc quan**: chỉ đổi khi đơn vẫn đang ở đúng bước cũ. Nếu người khác vừa đổi trước, lệnh không sửa dòng nào (`0 rows`), và Service báo lỗi M4-007 thay vì ghi đè.

## 9. Database: bảng của Module 4 và bảng của module khác

- Script tạo database: `03-Design/Database/resort.sql`. **Không chạy lại file này**, vì nó xoá sạch dữ liệu. Dữ liệu mẫu: `resort_demo_data_2026-11-16.sql`.
- ERD: `02-Requirement/Entities Relationship Diagram/ERD.png`, mã nguồn `ERD.puml`, mô tả bảng `ERD_Specification.md`. Phần Module 4 nằm ở mục 4.5; `health_profile` ở mục 4.1.5; `folio` ở mục 4.6.

### 9.1. Bảng của Module 4
| Bảng | resort.sql dòng | Cột chính | Ý nghĩa |
|---|---|---|---|
| `menu_item` | 789 | menu_item_id, item_name, meal_type, price, allergens, dietary_tags, image_path, is_available | Món ăn (Admin quản lý ở Master Data) |
| `daily_meal_order` | 804 | meal_order_id, room_booking_id, ordered_by_guest_profile_id, order_date, meal_time, order_status, is_package_included, special_instructions, ordered_at | Mỗi bữa trong gói của một villa là một dòng |
| `meal_order_item` | 837 | order_item_id, meal_order_id, menu_item_id, quantity, item_price_at_order | Các món trong một bữa |
| `extra_fb_order` | 881 | extra_fb_order_id, room_booking_id, ordered_by_guest_profile_id, order_date, order_time, total_amount, order_status, payment_mode | Đơn gọi thêm (có tính tiền) |
| `extra_fb_order_item` | 913 | extra_fb_item_id, extra_fb_order_id, menu_item_id, quantity, item_price_at_order | Các món trong đơn gọi thêm |

Quan hệ (ERD.puml): `room_booking` 1–n `daily_meal_order` 1–n `meal_order_item` n–1 `menu_item`; `room_booking` 1–n `extra_fb_order` 1–n `extra_fb_order_item` n–1 `menu_item`. `ordered_by_guest_profile_id` → `guest_profile`.

### 9.2. Bảng của module khác mà Module 4 đọc / ghi
| Bảng | Module | resort.sql dòng | Module 4 dùng để |
|---|---|---|---|
| `account` | M1 | 99 | Đăng nhập: `accountId`, `account_type` (vai trò) nằm trong session |
| `guest_profile` | M1 | 151 | Đổi accountId → guestProfileId |
| `health_profile` | M1 | 170 | Dị ứng / chế độ ăn → lọc món an toàn; cờ dị ứng cho Chef |
| `booking` | M2 | 489 | Ngày ở, số khách, gói đã đặt |
| `retreat_package` | M2 | 387 | `included_meal_plan`: gói gồm những bữa nào |
| `room_booking` | M2 | 554 | Villa và trạng thái **Checked-In** |
| `room_booking_member` | M2 | 1239 | Người đi cùng có tài khoản được đặt món cho villa |
| `residence_declaration` | M2 | 585 | Bản khai cư trú → dị ứng của người đi cùng |
| `folio` | M5 | 949 | Hoá đơn villa phải đang **Open** mới gọi thêm được (M4-006) |
| `folio_line_item` | M5 | 970 | Module 4 **ghi** dòng tiền gọi thêm (`source_module = 'M4'`) |
| `audit_log` | chung | 205 | Ghi nhật ký mỗi lần lưu, đổi trạng thái, đọc dữ liệu sức khoẻ |

### 9.3. Lệnh SSMS để xem dữ liệu
Mở **New Query**, chọn database **TheGrandHaven** (đừng để `master`):
```sql
USE TheGrandHaven;
-- Món ăn
SELECT menu_item_id, item_name, meal_type, price, allergens, dietary_tags, is_available FROM menu_item;
-- Đơn bữa trong gói + món
SELECT o.meal_order_id, o.room_booking_id, o.order_date, o.meal_time, o.order_status, m.item_name, i.quantity, o.special_instructions
FROM daily_meal_order o JOIN meal_order_item i ON i.meal_order_id = o.meal_order_id JOIN menu_item m ON m.menu_item_id = i.menu_item_id
ORDER BY o.meal_order_id DESC;
-- Đơn gọi thêm + món
SELECT e.extra_fb_order_id, e.room_booking_id, e.total_amount, e.order_status, m.item_name, x.quantity
FROM extra_fb_order e JOIN extra_fb_order_item x ON x.extra_fb_order_id = e.extra_fb_order_id JOIN menu_item m ON m.menu_item_id = x.menu_item_id
ORDER BY e.extra_fb_order_id DESC;
-- Hồ sơ sức khoẻ của một khách (Module 1)
SELECT a.email, hp.data_category, hp.condition_name, hp.severity, hp.consent_given, hp.is_deleted
FROM account a JOIN guest_profile gp ON gp.account_id = a.account_id JOIN health_profile hp ON hp.guest_profile_id = gp.guest_profile_id
WHERE a.email = N'email_khach@...';
-- Villa đang ở và gói ăn (Module 2)
SELECT rb.room_booking_id, rb.assigned_villa_number, rb.status, rp.package_name, rp.included_meal_plan
FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id JOIN retreat_package rp ON rp.package_id = b.package_id
WHERE rb.status = N'Checked-In';
-- Hoá đơn villa + tiền gọi thêm (Module 5)
SELECT f.folio_id, f.room_booking_id, f.folio_status, l.description, l.amount
FROM folio f LEFT JOIN folio_line_item l ON l.folio_id = f.folio_id AND l.source_module = N'M4';
-- Nhật ký
SELECT TOP 20 * FROM audit_log ORDER BY log_id DESC;
```
Trong code, mỗi hàm Servlet / Service / DAO có đụng database đều có comment `[DB]` ghi bảng nào và câu SSMS tương ứng.

## 10. Frontend: JSP, JSPF, JavaScript, CSS

### 10.1. JSP nhận dữ liệu thế nào
Servlet gọi `request.setAttribute("plan", plan)`, rồi trong JSP dùng Expression Language, ví dụ `${plan.isoDate}`, `${meal.editable}`. EL tự gọi getter (`getIsoDate()`, `isEditable()`). Lặp danh sách bằng `<c:forEach>`, rẽ nhánh bằng `<c:if>` / `<c:choose>`, chữ đa ngôn ngữ bằng `<fmt:message key='...'/>`, và in dữ liệu an toàn (chống chèn mã) bằng `<c:out>` / `fn:escapeXml`.

### 10.2. Các hàm JavaScript chính
| Hàm / chỗ bắt sự kiện | File : dòng | Làm gì |
|---|---|---|
| Bắt mọi cú bấm (một chỗ cho tất cả) | `fnb.js` : 258 | Nút +/− (dòng 261), Thêm (dòng 273), chip nhóm (dòng 283), ô ngày (dòng 295), nút tuần (dòng 306), EN/VIE (dòng 315) |
| Bắt thay đổi ô nhập | `fnb.js` : 323 | Gõ số suất → tính lại bữa / giỏ; gõ ô tìm → lọc món |
| refreshMeal | `fnb.js` : 101 | Tính lại số suất và tổng của một bữa |
| renderCart | `fnb.js` : 169 | Vẽ giỏ gọi thêm và tổng tiền |
| applyFilter | `fnb.js` : 227 | Lọc món gọi thêm theo nhóm / chữ tìm |
| fetchPage | `fnb.js` : 427 | Gửi GET ngầm, nhận HTML trang mới |
| navigateMeals | `fnb.js` : 530 | Đổi ngày / tuần tại chỗ |
| swapPage | `fnb.js` : 660 | Thay nội dung trang bằng trang mới |
| Bắt submit form | `fnb.js` : 838 | Chặn tải lại trang (`preventDefault`, dòng 846) rồi tự gửi |
| postForm | `fnb.js` : 809 | `new FormData(form)` + `fetch(POST)` |
| Bắt bấm link | `fnb.js` : 1158 | Link sang trang khách Module 4 thì chuyển trang tại chỗ |
| goToGuestPage | `fnb.js` : 1186 | Tải trang mới ở nền rồi thay nội dung |
| confirmLeave | `fnb.js` : 355 | Hỏi "Rời đi mà chưa xác nhận?" khi còn thay đổi chưa lưu |
| switchLanguage | `fnb.js` : 970 | Đổi Anh / Việt tại chỗ, giữ những gì khách đang nhập |
| refreshStatus + setInterval | `fnb.js` : 915 | **Polling**: cứ 20 giây (dòng 950) hỏi lại server để cập nhật thanh theo dõi đơn |
| onSubmit (bếp) | `fnb-chef.js` : 319 | Chặn gửi form đổi trạng thái, hỏi xác nhận |
| askConfirm | `fnb-chef.js` : 255 | Hộp "Xác nhận / Hủy" |
| run → send | `fnb-chef.js` : 341 | Gửi form ngầm (`send` dòng 73) rồi cập nhật bảng bếp |
| refresh | `fnb-chef.js` : 472 | Tự làm mới bảng bếp (30 giây) hoặc khi bấm Làm mới |
| apply (bộ lọc bếp) | `fnb-filter.js` : 86 | Ẩn / hiện phiếu theo ô tìm, chip bữa, chỉ dị ứng |
| tick | `fnb-lock.js` : 42 | Mỗi giây kiểm tra mốc 5 phút để làm mờ nút Sửa món |

## 11. Bấm nút nào thì code nào chạy (toàn bộ nút)

Trong code, mỗi nút có **mã = tên tiếng Việt không dấu + số bước**, ví dụ `SuaMon-1`. Bước 1 đặt ngay trước thẻ nút trong JSP; mũi tên `→` chỉ chỗ bước tiếp theo. Bấm **Ctrl+F** gõ `SuaMon-2` để nhảy tới bước 2, cứ thế tới bước cuối. Bảng dưới liệt kê **toàn bộ 108 nút**; mục 11.2 viết đầy đủ chuỗi của các nút quan trọng.

### 11.1. Bảng toàn bộ nút
| Mã | Nút | Nằm ở (file : dòng) | Bước 2 ở | Số bước | Kết thúc |
|---|---|---|---|---|---|
| `ChinhSuaMon` | Chỉnh sửa món (thanh khoá 5 phút) | `_edit-lock.jspf` : 27 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `TuanNay` | Tuần này | `_guest-days.jspf` : 32 | fnb.js dòng 306 | 12 | meal-selection.jsp |
| `TuanTruoc` | Tuần trước | `_guest-days.jspf` : 46 | fnb.js dòng 306 | 12 | meal-selection.jsp |
| `TuanSau` | Tuần sau | `_guest-days.jspf` : 59 | fnb.js dòng 306 | 12 | meal-selection.jsp |
| `ONgay` | Ô ngày (T2…CN) | `_guest-days.jspf` : 79 | fnb.js dòng 295 | 12 | meal-selection.jsp / meal-order-confirmation.jsp |
| `VeTuanKyNghi` | Về tuần của kỳ nghỉ | `_guest-days.jspf` : 111 | fnb.js dòng 306 | 12 | meal-selection.jsp |
| `BoQua` | Bỏ qua, đến nội dung chính | `_guest-header.jspf` : 18 | #fnb-content | 1 | #fnb-content |
| `Logo` | Logo The Grand Haven | `_guest-header.jspf` : 25 | DashboardServlet.java dòng 25 | 1 | DashboardServlet.java dòng 25 |
| `TrangChu` | Trang chủ | `_guest-header.jspf` : 35 | index.jsp | 1 | index.jsp |
| `BietThu` | Biệt thự | `_guest-header.jspf` : 41 | BrowseVillaServlet.java dòng 33 | 1 | BrowseVillaServlet.java dòng 33 |
| `AmThucMenu` | Ẩm thực (menu trên) | `_guest-header.jspf` : 47 | PublicPagesServlet.java dòng 20 | 1 | PublicPagesServlet.java dòng 20 |
| `Spa` | Spa | `_guest-header.jspf` : 53 | SpaIntroServlet.java dòng 37 | 1 | SpaIntroServlet.java dòng 37 |
| `TraiNghiem` | Trải nghiệm | `_guest-header.jspf` : 59 | BrowsePackageServlet.java dòng 35 | 1 | BrowsePackageServlet.java dòng 35 |
| `TaiKhoan` | Tài khoản của tôi | `_guest-header.jspf` : 71 | AccountSettingsServlet.java dòng 26 | 1 | AccountSettingsServlet.java dòng 26 |
| `DangXuat` | Đăng xuất (khách) | `_guest-header.jspf` : 77 | LogoutServlet.java dòng 28 | 1 | LogoutServlet.java dòng 28 |
| `NgonNgu` | Nút EN/VIE (khách) | `_guest-header.jspf` : 84 | fnb.js dòng 315 | 4 | trang hiện tại (?lang=) |
| `TabTongQuan` | Tab Tổng quan | `_guest-header.jspf` : 100 | DashboardServlet.java dòng 25 | 1 | DashboardServlet.java dòng 25 |
| `TabHoSo` | Tab Hồ sơ | `_guest-header.jspf` : 106 | AccountSettingsServlet.java dòng 26 | 1 | AccountSettingsServlet.java dòng 26 |
| `TabDatPhong` | Tab Đặt phòng của tôi | `_guest-header.jspf` : 112 | ViewBookingServlet.java dòng 30 | 1 | ViewBookingServlet.java dòng 30 |
| `TabLichTrinh` | Tab Lịch trình | `_guest-header.jspf` : 118 | ItineraryServlet.java dòng 40 | 1 | ItineraryServlet.java dòng 40 |
| `TabSpa` | Tab Spa & Trị liệu | `_guest-header.jspf` : 124 | SpaCatalogServlet.java dòng 47 | 1 | SpaCatalogServlet.java dòng 47 |
| `TabAmThuc` | Tab Ẩm thực | `_guest-header.jspf` : 131 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `TabHoaDon` | Tab Hóa đơn & Chi phí | `_guest-header.jspf` : 137 | GuestFolioServlet.java dòng 20 | 1 | GuestFolioServlet.java dòng 20 |
| `DoiBietThu` | Đổi biệt thự | `_guest-intro.jspf` : 33 | StaySelectServlet.java dòng 47 | 6 | stay-selection.jsp |
| `XemHoSoAnUong` | Xem hồ sơ ăn uống & sức khoẻ | `_guest-preferences.jspf` : 12 | HealthProfileServlet.java dòng 33 | 1 | HealthProfileServlet.java dòng 33 |
| `BuocChonMon` | Thanh bước: Chọn món trong ngày | `_guest-steps.jspf` : 12 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `BuocXacNhan` | Thanh bước: Xác nhận | `_guest-steps.jspf` : 25 | fnb.js dòng 1158 | 11 | meal-order-confirmation.jsp |
| `BuocGoiThem` | Thanh bước: Gọi thêm món | `_guest-steps.jspf` : 39 | fnb.js dòng 1158 | 12 | alacarte-selection.jsp |
| `LogoNhanVien` | Logo Vận hành nhân viên | `_staff-sidebar.jspf` : 21 | MealPrepDashboardServlet.java dòng 32 | 6 | chef-dashboard.jsp |
| `TongQuanBep` | Menu Tổng quan bếp | `_staff-sidebar.jspf` : 33 | MealPrepDashboardServlet.java dòng 32 | 6 | chef-dashboard.jsp |
| `HangDoi` | Menu Hàng đợi chế biến | `_staff-sidebar.jspf` : 38 | fnb-chef.js dòng 404 | 2 | #queue |
| `NhuCau` | Menu Nhu cầu theo bữa | `_staff-sidebar.jspf` : 43 | fnb-chef.js dòng 404 | 2 | #demand |
| `NgonNguNV` | Nút ngôn ngữ (nhân viên) | `_staff-topbar.jspf` : 18 | trang hiện tại (?lang=): MealPrepDashboardServlet.java dòng 32 / MealOrderDetailServlet.java dòng 33 | 1 | trang hiện tại (?lang=): MealPrepDashboardServlet.java dòng 32 / MealOrderDetailServlet.java dòng 33 |
| `DangXuatNV` | Đăng xuất (nhân viên) | `_staff-topbar.jspf` : 33 | dòng 26 | 2 | LogoutServlet.java dòng 28 |
| `TimMonGoiThem` | Ô tìm món | `alacarte-selection.jsp` : 86 | fnb.js dòng 337 | 3 | hết |
| `ChipTatCa` | Chip Tất cả | `alacarte-selection.jsp` : 100 | fnb.js dòng 283 | 3 | hết |
| `ChipNhomMon` | Chip nhóm món | `alacarte-selection.jsp` : 109 | fnb.js dòng 283 | 3 | hết |
| `NutThem` | Thêm (trên ô món) | `alacarte-selection.jsp` : 149 | fnb.js dòng 273 | 4 | hết |
| `BotSuatGoiThem` | Nút − bớt suất | `alacarte-selection.jsp` : 158 | fnb.js dòng 261 | 4 | hết |
| `OSoGoiThem` | Ô số lượng | `alacarte-selection.jsp` : 161 | fnb.js dòng 334 | 3 | hết |
| `ThemSuatGoiThem` | Nút + thêm suất | `alacarte-selection.jsp` : 171 | fnb.js dòng 261 | 4 | hết |
| `ChonNgayGiao` | Chọn ngày giao | `alacarte-selection.jsp` : 219 | fnb-alacarte-date.js dòng 35 | 3 | hết |
| `ChonBuaPhucVu` | Chọn bữa phục vụ cùng | `alacarte-selection.jsp` : 227 | gửi cùng nút G: alacarte-selection.jsp dòng 251 | 1 | gửi cùng nút G: alacarte-selection.jsp dòng 251 |
| `GoiThemTinhTien` | Gọi thêm · Tính vào biệt thự | `alacarte-selection.jsp` : 251 | dòng 61 | 16 | meal-order-confirmation.jsp |
| `QuayLaiChonMon` | Quay lại chọn món trong ngày | `alacarte-selection.jsp` : 264 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `LamMoiBep` | Làm mới | `chef-dashboard.jsp` : 54 | fnb-chef.js dòng 527 | 8 | chef-dashboard.jsp |
| `NgayTruoc` | ‹ Ngày trước | `chef-dashboard.jsp` : 107 | MealPrepDashboardServlet.java dòng 32 | 6 | chef-dashboard.jsp |
| `XemNgay` | Xem (chọn ngày) | `chef-dashboard.jsp` : 131 | dòng 116 | 7 | chef-dashboard.jsp |
| `NgaySau` | › Ngày sau | `chef-dashboard.jsp` : 140 | MealPrepDashboardServlet.java dòng 32 | 6 | chef-dashboard.jsp |
| `HomNay` | Về hôm nay | `chef-dashboard.jsp` : 150 | MealPrepDashboardServlet.java dòng 32 | 6 | chef-dashboard.jsp |
| `TimBep` | Ô tìm | `chef-dashboard.jsp` : 159 | fnb-filter.js dòng 157 | 3 | hết |
| `ChipBepTatCa` | Chip Tất cả | `chef-dashboard.jsp` : 171 | fnb-filter.js dòng 166 | 4 | hết |
| `ChipSang` | Chip Bữa sáng | `chef-dashboard.jsp` : 172 | fnb-filter.js dòng 166 | 4 | hết |
| `ChipTrua` | Chip Bữa trưa | `chef-dashboard.jsp` : 173 | fnb-filter.js dòng 166 | 4 | hết |
| `ChipToi` | Chip Bữa tối | `chef-dashboard.jsp` : 174 | fnb-filter.js dòng 166 | 4 | hết |
| `ChipGoiThem` | Chip Món gọi thêm | `chef-dashboard.jsp` : 175 | fnb-filter.js dòng 166 | 4 | hết |
| `ChipDiUng` | Chip Chỉ đơn có dị ứng | `chef-dashboard.jsp` : 181 | fnb-filter.js dòng 172 | 4 | hết |
| `XoaBoLoc` | Xóa bộ lọc | `chef-dashboard.jsp` : 188 | fnb-filter.js dòng 176 | 4 | hết |
| `AnTatCa` | Ẩn tất cả | `chef-dashboard.jsp` : 273 | fnb-chef.js dòng 662 | 3 | hết |
| `HienLai` | Hiện lại | `chef-dashboard.jsp` : 281 | fnb-chef.js dòng 671 | 2 | hết |
| `BamPhieu` | Bấm vào phiếu (mã đơn) | `chef-dashboard.jsp` : 312 | MealOrderDetailServlet.java dòng 33 | 6 | meal-order-detail.jsp |
| `TrangThaiBep` | Bắt đầu nấu / Đã nấu xong / Đã mang tới | `chef-dashboard.jsp` : 378 | dòng 351 | 16 | chef-dashboard.jsp |
| `NutKhoaBep` | Nút trạng thái bị khoá | `chef-dashboard.jsp` : 387 | hết (nút khoá) | 1 | hết (nút khoá) |
| `LyDoTraLai` | Ô lý do trả lại | `chef-dashboard.jsp` : 419 | gửi cùng nút KTL: chef-dashboard.jsp dòng 435 | 1 | gửi cùng nút KTL: chef-dashboard.jsp dòng 435 |
| `KhachTraLai` | Khách trả lại | `chef-dashboard.jsp` : 435 | dòng 408 | 16 | chef-dashboard.jsp |
| `XongAnDi` | Xong, ẩn đi | `chef-dashboard.jsp` : 446 | fnb-chef.js dòng 653 | 3 | hết |
| `ChiTiet` | Chi tiết | `chef-dashboard.jsp` : 457 | MealOrderDetailServlet.java dòng 33 | 6 | meal-order-detail.jsp |
| `ChonMon` | Chọn món (khi chưa chọn bữa nào) | `meal-order-confirmation.jsp` : 136 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `SuaMon` | Sửa món trong ngày | `meal-order-confirmation.jsp` : 213 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `GoiThemMon` | Gọi thêm món | `meal-order-confirmation.jsp` : 231 | fnb.js dòng 1158 | 12 | alacarte-selection.jsp |
| `QuayLaiAmThuc` | Quay lại Ẩm thực | `meal-order-confirmation.jsp` : 254 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `QuayLaiHangDoi` | Quay lại hàng đợi | `meal-order-detail.jsp` : 40 | MealPrepDashboardServlet.java dòng 32 | 6 | chef-dashboard.jsp |
| `LamMoiChiTiet` | Làm mới | `meal-order-detail.jsp` : 49 | MealOrderDetailServlet.java dòng 33 | 6 | meal-order-detail.jsp |
| `TrangThaiChiTiet` | Nút trạng thái | `meal-order-detail.jsp` : 137 | dòng 114 | 16 | meal-order-detail.jsp |
| `NutKhoaChiTiet` | Nút trạng thái bị khoá | `meal-order-detail.jsp` : 145 | hết (nút khoá) | 1 | hết (nút khoá) |
| `ThemDiUng` | Thêm dị ứng và sở thích | `meal-selection.jsp` : 74 | HealthProfileServlet.java dòng 33 | 1 | HealthProfileServlet.java dòng 33 |
| `BotSuat` | Nút − bớt suất | `meal-selection.jsp` : 201 | fnb.js dòng 261 | 4 | hết |
| `OSoSuat` | Ô số suất | `meal-selection.jsp` : 204 | fnb.js dòng 326 | 3 | hết |
| `ThemSuat` | Nút + thêm suất | `meal-selection.jsp` : 221 | fnb.js dòng 261 | 4 | hết |
| `BannerGoiThem` | Banner Tuỳ chọn · Ngoài gói | `meal-selection.jsp` : 297 | fnb.js dòng 1158 | 12 | alacarte-selection.jsp |
| `XacNhanMon` | Xác nhận món trong ngày | `meal-selection.jsp` : 362 | dòng 86 | 16 | meal-order-confirmation.jsp |
| `XemBuaDaXacNhan` | Xem các bữa đã xác nhận | `meal-selection.jsp` : 375 | fnb.js dòng 1158 | 11 | meal-order-confirmation.jsp |
| `DatMonBietThu` | Đặt món cho biệt thự này | `stay-selection.jsp` : 97 | fnb.js dòng 1158 | 11 | meal-selection.jsp |
| `DatNgayDauTrang` | Đặt món ngay (đầu trang) | `dining.jsp` : 397 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatNgayCanhThucDon` | Đặt món ngay (cạnh Mở cuốn thực đơn) | `dining.jsp` : 498 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatNgayHoSo` | Đặt món ngay (khối hồ sơ ăn uống) | `dining.jsp` : 515 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatNgayKhoi1` | Đặt món ngay (khối 1 giữa trang) | `dining.jsp` : 533 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatNgayKhoi2` | Đặt món ngay (khối 2 giữa trang) | `dining.jsp` : 568 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatNgayTrongSo` | Đặt món ngay (trong cuốn thực đơn) | `dining.jsp` : 808 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatNgayDongHo` | Đặt món ngay (đồng hồ bữa ăn) | `dining.jsp` : 937 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatBuaSang` | Đặt món bữa sáng | `dining.jsp` : 426 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatBuaTrua` | Đặt món bữa trưa | `dining.jsp` : 436 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `DatBuaToi` | Đặt món bữa tối | `dining.jsp` : 446 | PreselectMealServlet.java dòng 67 | 8 | meal-selection.jsp |
| `HeLoThucDon` | Hé lộ thực đơn | `dining.jsp` : 405 | dòng 898 | 3 | hết |
| `MoThucDon` | Mở cuốn thực đơn | `dining.jsp` : 498 | dòng 898 | 3 | hết |
| `CapNhatHoSo` | Cập nhật hồ sơ ăn uống | `dining.jsp` : 518 | HealthProfileServlet.java dòng 33 | 1 | HealthProfileServlet.java dòng 33 |
| `DongThucDon` | Đóng thực đơn (✕) | `dining.jsp` : 591 | dòng 899 | 3 | hết |
| `MucLucSang` | Mục lục: Bữa sáng | `dining.jsp` : 604 | dòng 902 | 3 | hết |
| `MucLucTrua` | Mục lục: Bữa trưa | `dining.jsp` : 605 | dòng 902 | 3 | hết |
| `MucLucToi` | Mục lục: Bữa tối | `dining.jsp` : 606 | dòng 902 | 3 | hết |
| `MucLucGoiThem` | Mục lục: Gọi thêm | `dining.jsp` : 607 | dòng 902 | 3 | hết |
| `TrangTruoc` | ‹ Trang trước | `dining.jsp` : 793 | dòng 900 | 3 | hết |
| `TrangSau` | › Trang sau | `dining.jsp` : 800 | dòng 901 | 3 | hết |
| `ThuGonDongHo` | Thu gọn đồng hồ | `dining.jsp` : 924 | dòng 1007 | 3 | hết |
| `TiepTucChinh` | Tiếp tục chỉnh (hộp rời trang) | `fnb.js` : 382 | dòng 412 | 2 | hết |
| `BoThayDoi` | Bỏ thay đổi (hộp rời trang) | `fnb.js` : 388 | dòng 415 | 2 | hết |
| `HuyHop` | Hủy (hộp xác nhận bếp) | `fnb-chef.js` : 273 | dòng 304 | 2 | hết |
| `XacNhanHop` | Xác nhận (hộp xác nhận bếp) | `fnb-chef.js` : 276 | dòng 307 | 14 | chef-dashboard.jsp |

### 11.2. Chuỗi đầy đủ của các nút quan trọng
**`XacNhanMon`: Xác nhận món trong ngày (POST lưu món)**

1. `meal-selection.jsp` dòng 362 → dòng 86
2. `meal-selection.jsp` dòng 86 → fnb.js dòng 838
3. `fnb.js` dòng 838 → dòng 809
4. `fnb.js` dòng 809 → PreselectMealServlet.java dòng 67
5. `PreselectMealServlet.java` dòng 67 → dòng 156
6. `PreselectMealServlet.java` dòng 156 → dòng 200
7. `PreselectMealServlet.java` dòng 200 → MealOrderServiceImpl.java dòng 408
8. `MealOrderServiceImpl.java` dòng 408 → dòng 484
9. `MealOrderServiceImpl.java` dòng 484 → PreselectMealServlet.java dòng 209
10. `PreselectMealServlet.java` dòng 209 → dòng 108
11. `PreselectMealServlet.java` dòng 108 → dòng 128
12. `PreselectMealServlet.java` dòng 128 → dòng 140
13. `PreselectMealServlet.java` dòng 140 → dòng 297
14. `PreselectMealServlet.java` dòng 297 → MealOrderServiceImpl.java dòng 251
15. `MealOrderServiceImpl.java` dòng 251 → PreselectMealServlet.java dòng 348
16. `PreselectMealServlet.java` dòng 348 → meal-order-confirmation.jsp

**`SuaMon`: Sửa món trong ngày**

1. `meal-order-confirmation.jsp` dòng 213 → fnb.js dòng 1158
2. `fnb.js` dòng 1158 → dòng 1186
3. `fnb.js` dòng 1186 → dòng 427
4. `fnb.js` dòng 427 → PreselectMealServlet.java dòng 67
5. `PreselectMealServlet.java` dòng 67 → dòng 108
6. `PreselectMealServlet.java` dòng 108 → dòng 132
7. `PreselectMealServlet.java` dòng 132 → dòng 140
8. `PreselectMealServlet.java` dòng 140 → dòng 297
9. `PreselectMealServlet.java` dòng 297 → MealOrderServiceImpl.java dòng 251
10. `MealOrderServiceImpl.java` dòng 251 → PreselectMealServlet.java dòng 348
11. `PreselectMealServlet.java` dòng 348 → meal-selection.jsp

**`ONgay`: Bấm một ô ngày**

1. `_guest-days.jspf` dòng 79 → fnb.js dòng 295
2. `fnb.js` dòng 295 → dòng 722
3. `fnb.js` dòng 722 → dòng 530
4. `fnb.js` dòng 530 → dòng 463
5. `fnb.js` dòng 463 → dòng 427
6. `fnb.js` dòng 427 → PreselectMealServlet.java dòng 67
7. `PreselectMealServlet.java` dòng 67 → dòng 108
8. `PreselectMealServlet.java` dòng 108 → dòng 140
9. `PreselectMealServlet.java` dòng 140 → dòng 297
10. `PreselectMealServlet.java` dòng 297 → MealOrderServiceImpl.java dòng 251
11. `MealOrderServiceImpl.java` dòng 251 → PreselectMealServlet.java dòng 348
12. `PreselectMealServlet.java` dòng 348 → meal-selection.jsp / meal-order-confirmation.jsp

**`GoiThemTinhTien`: Gọi thêm · Tính vào biệt thự (POST, tính tiền)**

1. `alacarte-selection.jsp` dòng 251 → dòng 61
2. `alacarte-selection.jsp` dòng 61 → fnb.js dòng 838
3. `fnb.js` dòng 838 → dòng 809
4. `fnb.js` dòng 809 → OrderAlacarteServlet.java dòng 60
5. `OrderAlacarteServlet.java` dòng 60 → dòng 131
6. `OrderAlacarteServlet.java` dòng 131 → dòng 171
7. `OrderAlacarteServlet.java` dòng 171 → ExtraFbServiceImpl.java dòng 196
8. `ExtraFbServiceImpl.java` dòng 196 → dòng 377
9. `ExtraFbServiceImpl.java` dòng 377 → OrderAlacarteServlet.java dòng 180
10. `OrderAlacarteServlet.java` dòng 180 → PreselectMealServlet.java dòng 108
11. `PreselectMealServlet.java` dòng 108 → dòng 128
12. `PreselectMealServlet.java` dòng 128 → dòng 140
13. `PreselectMealServlet.java` dòng 140 → dòng 297
14. `PreselectMealServlet.java` dòng 297 → MealOrderServiceImpl.java dòng 251
15. `MealOrderServiceImpl.java` dòng 251 → PreselectMealServlet.java dòng 348
16. `PreselectMealServlet.java` dòng 348 → meal-order-confirmation.jsp

**`TrangThaiBep`: Bắt đầu nấu / Đã nấu xong / Đã mang tới (bếp)**

1. `chef-dashboard.jsp` dòng 378 → dòng 351
2. `chef-dashboard.jsp` dòng 351 → fnb-chef.js dòng 319
3. `fnb-chef.js` dòng 319 → dòng 255
4. `fnb-chef.js` dòng 255 → dòng 341
5. `fnb-chef.js` dòng 341 → dòng 73
6. `fnb-chef.js` dòng 73 → UpdateMealOrderStatusServlet.java dòng 38
7. `UpdateMealOrderStatusServlet.java` dòng 38 → dòng 72
8. `UpdateMealOrderStatusServlet.java` dòng 72 → dòng 104
9. `UpdateMealOrderStatusServlet.java` dòng 104 → MealOrderServiceImpl.java dòng 804
10. `MealOrderServiceImpl.java` dòng 804 → UpdateMealOrderStatusServlet.java dòng 126
11. `UpdateMealOrderStatusServlet.java` dòng 126 → MealPrepDashboardServlet.java dòng 32
12. `MealPrepDashboardServlet.java` dòng 32 → dòng 60
13. `MealPrepDashboardServlet.java` dòng 60 → dòng 79
14. `MealPrepDashboardServlet.java` dòng 79 → MealOrderServiceImpl.java dòng 596
15. `MealOrderServiceImpl.java` dòng 596 → MealPrepDashboardServlet.java dòng 92
16. `MealPrepDashboardServlet.java` dòng 92 → chef-dashboard.jsp

**`DatNgayDauTrang`: Đặt món ngay ở trang Ẩm thực**

1. `dining.jsp` dòng 397 → PreselectMealServlet.java dòng 67
2. `PreselectMealServlet.java` dòng 67 → dòng 108
3. `PreselectMealServlet.java` dòng 108 → dòng 140
4. `PreselectMealServlet.java` dòng 140 → dòng 297
5. `PreselectMealServlet.java` dòng 297 → MealOrderServiceImpl.java dòng 251
6. `MealOrderServiceImpl.java` dòng 251 → PreselectMealServlet.java dòng 305
7. `PreselectMealServlet.java` dòng 305 → dòng 348
8. `PreselectMealServlet.java` dòng 348 → meal-selection.jsp

**`BotSuat`: Nút − bớt suất (chỉ chạy JavaScript)**

1. `meal-selection.jsp` dòng 201 → fnb.js dòng 261
2. `fnb.js` dòng 261 → dòng 326
3. `fnb.js` dòng 326 → dòng 101
4. `fnb.js` dòng 101 → hết

## 12. Luồng end-to-end theo kịch bản

### 12.1. Khách chọn món cho một ngày (đường chính)
1. Khách mở `/dining` và bấm **Đặt món ngay** (`DatNgayDauTrang-1`, `dining.jsp`). Trình duyệt gửi `GET /fnb/meals`.
2. Tomcat tìm `@WebServlet` khớp `/fnb/meals` → `PreselectMealServlet` (dòng 67) → `doGet` (dòng 108).
3. Chưa đăng nhập: `FnbGuard.requireRole` (dòng 76) redirect sang `/auth/login`. Đăng nhập xong (Module 1) khách vào `/dashboard`, bấm tab **Ẩm thực** → lại `GET /fnb/meals`.
4. `render` (dòng 271): accountId → guestProfileId → villa đang ở → `getDayPlan` (MealOrderServiceImpl dòng 251). Service đọc villa (bảng `room_booking`), dị ứng (`health_profile`), món theo bữa (`menu_item`), lọc món an toàn (`MenuSafetyUtil.filter`), tính giờ chốt và 5 phút sửa, đơn đã đặt (`daily_meal_order`).
5. Forward sang `meal-selection.jsp`: 3 bữa, món an toàn hiện bình thường, món không hợp dị ứng hiện mờ kèm lý do.
6. Khách bấm +/− (`fnb.js` dòng 261): chỉ JavaScript tính lại tổng (`refreshMeal` dòng 101), chưa gửi gì lên server.
7. Khách bấm **Xác nhận món trong ngày** (`XacNhanMon-1`, `meal-selection.jsp`). Nút nằm trong form `method=post action=/fnb/meals` (`XacNhanMon-2`). `fnb.js` bắt sự kiện submit (dòng 838), chặn tải lại trang, `postForm` (dòng 809) đọc dữ liệu form và gửi `POST /fnb/meals`.
8. `doPost` (dòng 156): kiểm tra khách và `_csrf` → `saveDaySelections` (Service dòng 408): kiểm tra luật → transaction → INSERT `daily_meal_order` (DAO dòng 350) → DELETE / INSERT `meal_order_item` (dòng 417 / 430) → ghi `audit_log` → commit.
9. Servlet redirect sang `/fnb/meals/confirmation` (dòng 209). Trình duyệt tự gửi GET → `doGet` → `meal-order-confirmation.jsp` với hộp xanh "Đã xác nhận món" và thanh theo dõi đơn.

### 12.2. Khách sửa món (trong 5 phút)
Trên trang xác nhận, bấm **Sửa món trong ngày** (`SuaMon-1`, `meal-order-confirmation.jsp`). Đây là thẻ `<a>`, vì chỉ mở trang (GET) chứ không thay đổi dữ liệu. Link mở `/fnb/meals?date=…&edit=1`. Có `edit=1` nên `preferSummary = false` (dòng 132), trang chọn món hiện ra với món đã chọn. Bấm Xác nhận lại thì đi đúng như 12.1 bước 7–9. Bữa nào quá 5 phút thì `editable = false` (Service dòng 1175) và hiện chỉ đọc; nếu khách cố gửi, server báo **M4-017**.

### 12.3. Khách gọi thêm món (tính tiền)
Bấm **Gọi thêm món** → `GET /fnb/alacarte` → `OrderAlacarteServlet.doGet` → `alacarte-selection.jsp`. Chọn món, bấm **Gọi thêm · Tính vào biệt thự** (`GoiThemTinhTien-1`) → `POST /fnb/alacarte` → `placeOrder` (dòng 196): kiểm tra → **tìm hoá đơn Open** (dòng 293) → INSERT `extra_fb_order` + `extra_fb_order_item` → INSERT `folio_line_item` (Module 5) → commit → redirect về trang xác nhận, có thêm dòng món gọi thêm.

### 12.4. Bếp nấu và giao món
Chef mở `/fnb/chef/dashboard` → bảng chia cột Ordered / Preparing / Ready / Delivered. Bấm **Bắt đầu nấu** (`TrangThaiBep-1`) → form POST → `fnb-chef.js` hỏi xác nhận (dòng 255) → gửi ngầm `POST /fnb/chef/order-status` → `updateStatus` (dòng 804) kiểm tra vai trò và bước → `UPDATE daily_meal_order SET order_status` (DAO dòng 496) → audit → commit → redirect về bảng → `fnb-chef.js` cập nhật phiếu sang cột mới. F&B Staff bấm **Đã mang tới villa** tương tự (Delivered), hoặc **Khách trả lại** (Returned, kèm lý do).

### 12.5. Khách thấy trạng thái tự đổi
Trang xác nhận chạy `setInterval(refreshStatus, 20000)` (`fnb.js` dòng 950). Cứ 20 giây, `refreshStatus` (dòng 915) tải lại trang ở nền (GET → doGet → đọc database). Thanh theo dõi nào có trạng thái khác thì được thay và nháy viền, kèm thông báo nhỏ. Khách không cần F5.

### 12.6. Các nhánh lỗi
- **Không có villa Checked-In:** `pickStay` ném **M4-003** (dòng 982) → servlet đặt `blockingError` → trang hiện "Ẩm thực sẽ mở khi bạn đã nhận phòng".
- **Sai một luật khi lưu:** Service `throw` M4-0xx → rollback (dòng 488) → servlet `catch` (dòng 212) → vẽ lại trang chọn món với hộp lỗi đỏ, mã HTTP 4xx. Trang dựng lại từ database, nên chỉ hiện những món đã lưu từ trước.
- **Hoá đơn villa không mở khi gọi thêm:** **M4-006** (dòng 297). Demo: trong SSMS chạy `UPDATE folio SET folio_status = N'Finalized' WHERE room_booking_id = …`, thử gọi thêm, rồi trả lại `N'Open'`.

## 13. Hồ sơ sức khoẻ và lọc dị ứng

**Lấy hồ sơ** (chuỗi mã `LayHoSoSucKhoe-1…8` trong code): `getDayPlan` gọi `HealthProfileDaoImpl.findOwnDietProfile` (dòng 221), chạy câu `SQL_OWN_DIET` (dòng 163). Câu này chỉ lấy dòng `FOOD_ALLERGY` / `DIETARY_PREFERENCE` mà khách **đã đồng ý** (`consent_given = 1`) và **chưa xoá** (`is_deleted = 0`). Module 4 **không đọc** ghi chú y tế đã mã hoá (`notes_encrypted`) và bệnh lý thể chất (BR-03). Sau đó `MenuSafetyUtil.DietProfile.of` (dòng 94) gom thành 2 tập: dị ứng và chế độ ăn.

**Lọc món** (chuỗi `LocDiUng-1…7`): `buildSection` gọi `menuSafety.filter(menu, profile)` (MealOrderServiceImpl dòng 1060) → **`MenuSafetyUtil.filter`** (dòng 211). Với mỗi món:
- `matchedAllergens` (dòng 311): tách `menu_item.allergens` theo dấu phẩy, chuẩn hoá, so **khớp nguyên từ** với tập dị ứng ("peanut" không khớp "tree nut").
- `missingPreferences` (dòng 337): khách có chế độ ăn (ví dụ vegan) thì món phải có nhãn đó trong `dietary_tags`.
- Không trùng dị ứng và đủ chế độ ăn thì món **an toàn**; ngược lại món **bị chặn**, kèm lý do để JSP hiện mờ. Khách chưa khai hồ sơ thì không lọc.

**Kiểm tra lại khi lưu** (`KiemTraLaiKhiLuu`): `saveMealInTx` lọc lại các món khách gửi lên (dòng 1307); có món không an toàn thì **M4-010** và rollback. Vì vậy dù khách sửa HTML để chọn món bị chặn, server vẫn chặn.

**Người đi cùng** (`NguoiDiCung`): đọc dị ứng theo bản khai cư trú của villa. Món an toàn với khách nhưng không an toàn với người đi cùng thì hiện cảnh báo. **Bếp** (`CoDiUngBep`): cờ dị ứng theo từng đơn, **chỉ Chef thấy** (`KitchenRole.seesHealth()`), mỗi lần đọc ghi `audit_log` hành động READ.

## 14. Liên kết với các module khác

| Module | Module 4 lấy / gửi gì | Ở đâu trong code (tìm `← Lấy từ` / `→ Gửi sang`) |
|---|---|---|
| **Module 1** (tài khoản, hồ sơ sức khoẻ, Admin) | Session `accountId` / `role` (LoginServlet); `guest_profile`; `health_profile`; món `menu_item` do Admin quản lý (Master Data); tài khoản Chef / F&B Staff do Admin tạo | `FnbGuard` dòng 86, 99; MealOrderServiceImpl dòng 187, 284, 300 |
| **Module 2** (đặt phòng, check-in) | Villa Checked-In, ngày ở, số khách, gói ăn (`room_booking`, `booking`, `retreat_package`, `room_booking_member`, `residence_declaration`) | MealOrderServiceImpl dòng 267; RoomBookingDaoImpl dòng 711 |
| **Module 5** (hoá đơn, trả phòng) | Đọc `folio` phải Open; **ghi** `folio_line_item` tiền gọi thêm; Module 5 cộng vào hoá đơn lúc trả phòng (`CheckoutServiceImpl`) | ExtraFbServiceImpl dòng 293, 354 |
| **Module 3** (Spa) | Không gọi code; chỉ có link trên header | – |

## 15. Bảo mật và tính toàn vẹn dữ liệu
- **Phân quyền:** mọi servlet gọi `FnbGuard.requireRole` / `requireKitchen` trước tiên. Khách không vào được bảng bếp; F&B Staff không đổi được sang Preparing.
- **CSRF:** mọi form POST có ô ẩn `_csrf`; servlet so với mã trong session (`validCsrf`), sai thì 403.
- **SQL Injection:** mọi câu SQL dùng `PreparedStatement` với dấu `?`, không nối chuỗi dữ liệu người dùng.
- **XSS:** JSP in dữ liệu bằng `<c:out>` / `fn:escapeXml`.
- **Không tin dữ liệu từ trình duyệt:** villa, giá món, trạng thái món đều đọc lại từ database. Lọc dị ứng chạy lại khi lưu.
- **Transaction + khoá:** lưu cả ngày trong một transaction; đọc trạng thái với `UPDLOCK`; UPDATE có điều kiện `AND order_status = ?`; hoá đơn đọc với `UPDLOCK` để Module 5 không đóng hoá đơn giữa chừng.
- **Dữ liệu sức khoẻ:** chỉ đọc nhãn dị ứng / chế độ ăn đã đồng ý; F&B Staff không thấy; mọi lần đọc ghi `audit_log`.
- **PRG:** F5 không gửi lại form.

## 16. Mã lỗi M4-0xx
Khai báo trong `constant/FnbErrorCode.java`. Service ném `BusinessException`; servlet bắt lỗi và dịch câu theo ngôn ngữ (`FnbI18nUtil.error`, khoá `error.M4-0xx` trong `fnb_vi.properties`).

| Mã | HTTP | Khi nào |
|---|---|---|
| M4-001 | 400 | Please check your selection and try again. (`VALIDATION`) |
| M4-002 | 409 | Ordering for this meal has closed. (`CUTOFF_PASSED`) |
| M4-003 | 403 | You don't have an active stay for this date. (`NO_ACTIVE_STAY`) |
| M4-004 | 403 | You don't have permission to do this. (`FORBIDDEN`) |
| M4-005 | 409 | One of the dishes is no longer available. (`ITEM_UNAVAILABLE`) |
| M4-006 | 409 | Your villa bill is not open, so extras cannot be charged right now. (`NO_OPEN_FOLIO`) |
| M4-007 | 409 | This order can no longer be changed that way. (`INVALID_TRANSITION`) |
| M4-008 | 409 | This meal is not included in your package. (`NOT_IN_PACKAGE`) |
| M4-009 | 404 | Order not found. (`ORDER_NOT_FOUND`) |
| M4-010 | 409 | A dish you selected does not suit your dietary profile. (`NOT_SAFE`) |
| M4-014 | 409 | Your package includes lunch or dinner each day. Please choose one of the two. (`LUNCH_OR_DINNER`) |
| M4-015 | 409 | You are staying in more than one villa. Please choose the villa you are ordering for. (`STAY_REQUIRED`) |
| M4-016 | 409 | You already chose this meal for another villa on this day. Clear it there first. (`MEAL_IN_OTHER_VILLA`) |
| M4-017 | 409 | The time to change or cancel this order has passed. It has been sent to the kitchen. (`CHANGE_WINDOW_PASSED`) |
| M4-013 | 500 | Something went wrong. Please try again. (`INTERNAL`) |

## 17. Cách đọc các comment đánh dấu trong code
| Dạng comment | Nghĩa |
|---|---|
| `<%-- SuaMon-1 → fnb.js dòng N --%>` | Nút **Sửa món**, bước 1; bước 2 nằm ở `fnb.js` dòng N |
| `// XacNhanMon-8 → dòng N` | Bước 8 của nút Xác nhận món; bước sau ở dòng N cùng file. Dòng code ngay bên dưới là bước đang chạy |
| `→ meal-selection.jsp` / `→ hết` | Hết luồng: trang hiện ra, hoặc nút chỉ chạy JavaScript |
| `// Hàm …:` / `// Dòng này:` | Giải thích hàm / dòng ngay bên dưới làm gì |
| `// ← Lấy từ Module X: …` / `// → Gửi sang Module X: …` | Dữ liệu lấy từ / gửi sang module khác (file, hàm) |
| `// [DB] …` + `// [DB] Xem trong SSMS: …` | Hàm đụng bảng nào (đọc / ghi) và câu SQL để xem bảng đó |
| `LayHoSoSucKhoe-n`, `LocDiUng-n`, `KiemTraLaiKhiLuu-n`, `NguoiDiCung-n`, `CoDiUngBep-n` | Luồng hồ sơ sức khoẻ và lọc dị ứng (mục 13) |
| `// LUỒNG <tên> · a → b: …` | Comment luồng kiểu cũ, vẫn đúng số dòng |

## 18. Câu hỏi vấn đáp thường gặp
**1. Vì sao gõ `/fnb/meals` lại chạy `PreselectMealServlet`?**

Lớp này có `@WebServlet(urlPatterns = {"/fnb/meals", "/fnb/meals/cancel", "/fnb/meals/confirmation"})` (dòng 67). Tomcat quét annotation lúc khởi động, lập bảng URL → servlet, request tới thì so khớp chính xác phần sau context path `/TheGrandHaven` rồi gọi `doGet` / `doPost` theo phương thức HTTP.

**2. Khác nhau giữa `forward` và `sendRedirect`?**

`forward` chuyển request sang JSP **trong server**, URL không đổi, dữ liệu `setAttribute` còn nguyên (dùng để hiện trang). `sendRedirect` trả mã 302 bảo **trình duyệt** gửi request mới tới URL khác, dữ liệu request mất (dùng sau POST theo mẫu PRG; lời nhắn đi qua session bằng flash).

**3. Vì sao lỗi thì không redirect?**

Vì redirect làm mất câu lỗi trong request. Servlet `catch` lỗi (dòng 212) rồi gọi `render` vẽ lại trang ngay, kèm hộp lỗi và mã HTTP 4xx.

**4. Dữ liệu form đi từ đâu tới database?**

`meal-selection.jsp` (form) → `fnb.js` `postForm` (FormData) → `POST /fnb/meals` → `doPost` → `readDay` (dòng 225) thành `DaySelectionRequest` → `saveDaySelections` → `saveMealInTx` → `DailyMealOrderDaoImpl` INSERT (dòng 350) → bảng `daily_meal_order`, `meal_order_item`.

**5. accountId và guestProfileId khác nhau thế nào?**

`accountId` là tài khoản đăng nhập (bảng `account`, nằm trong session). `guestProfileId` là hồ sơ khách (bảng `guest_profile`), và mọi dữ liệu đặt phòng, dị ứng, đơn món đều gắn với nó. `FnbGuard.guestProfileId` (dòng 292) đổi một lần rồi nhớ trong session.

**6. Làm sao biết khách đang ở villa nào?**

`RoomBookingDaoImpl.findActiveStayDetailsForGuest` (dòng 711) lấy các `room_booking` có `status = 'Checked-In'` mà khách là người đặt (`booking.guest_profile_id`) hoặc thành viên (`room_booking_member`). Nhiều villa thì khách chọn ở `/fnb/stays`; không có villa thì M4-003.

**7. Hàm nào lọc dị ứng?**

`MenuSafetyUtil.filter` (dòng 211), dùng `matchedAllergens` (dòng 311) và `missingPreferences` (dòng 337). Dữ liệu dị ứng lấy từ `health_profile` qua `HealthProfileDaoImpl.findOwnDietProfile`. Khi lưu, server lọc lại một lần nữa (M4-010).

**8. Trạng thái món có lưu vào database không?**

Có. `updateStatus` (dòng 804) chạy `UPDATE daily_meal_order SET order_status = ? WHERE meal_order_id = ? AND order_status = ?` (DAO dòng 496), ghi `audit_log` rồi commit.

**9. Hai người cùng bấm đổi trạng thái một lúc thì sao?**

Service đọc trạng thái với khoá `UPDLOCK`, và UPDATE có điều kiện `AND order_status = <trạng thái cũ>`. Người thứ hai sẽ thấy 0 dòng được sửa và nhận lỗi M4-007, không ghi đè.

**10. Vì sao nút "Sửa món" là thẻ `<a>`, nút "Xác nhận" là `<button>`?**

Sửa món chỉ **mở trang** (GET, không đổi dữ liệu) nên dùng link. Xác nhận **gửi dữ liệu để lưu** (POST) nên dùng `<button type="submit">` trong `<form method="post">`. CSS `fnb-btn` làm link trông giống nút.

**11. Polling là gì, ở đâu?**

Trang xác nhận cứ 20 giây hỏi lại server (`setInterval(refreshStatus, …)`, `fnb.js` dòng 950) để cập nhật thanh theo dõi đơn khi bếp đổi trạng thái.

**12. Gọi thêm món tính tiền thế nào?**

`placeOrder` tìm hoá đơn villa đang Open (dòng 293), ghi đơn và món, rồi ghi một dòng vào `folio_line_item` với `source_module = 'M4'` (dòng 354), tất cả trong một transaction. Module 5 cộng các dòng đó vào hoá đơn lúc trả phòng.

**13. F&B Staff có thấy dị ứng không?**

Không. `KitchenRole.seesHealth()` trả false cho F&B Staff, nên Service không đọc `health_profile` (trả danh sách rỗng). Chef thấy, và mỗi lần đọc ghi `audit_log` READ (UC20).

**14. Giờ chốt và 5 phút được tính ở đâu?**

`KitchenCutoffUtil`: `cutoffAt` = giờ phục vụ − 120 phút (dòng 202); `lockAt` = sớm hơn giữa (lúc đặt + 5 phút) và giờ chốt (dòng 243). Service dùng chúng để tính `editable` (dòng 1175) và để chặn khi lưu.

**15. Activity Diagram của Module 4 ở đâu?**

`02-Requirement/Activity Diagram/AD_Module4/AD_Module4_Dietary_FB.drawio` (sơ đồ tổng, vẽ theo code), cùng các sơ đồ con 4.1–4.5.

## 19. Lệnh SQL cho từng phần (demo trong SSMS)

**Cách dùng:** mở **New Query** trong SSMS. Dán khối **chuẩn bị** dưới đây lên đầu, sửa email khách và ngày, rồi dán thêm câu của phần muốn xem bên dưới. **Bôi đen cả khối chuẩn bị lẫn câu đó rồi bấm Execute (F5)**, vì biến `@email`, `@date`, `@gp` chỉ sống trong cùng một lần chạy. Phần nào có thao tác trên web thì chạy câu **trước**, làm thao tác, rồi chạy **lại** để so sánh.

```sql
USE TheGrandHaven;
DECLARE @email NVARCHAR(255) = N'email_khach@...';   -- email khách dùng để demo
DECLARE @date  DATE = '2026-11-25';                   -- ngày đang đặt món
DECLARE @gp INT = (SELECT gp.guest_profile_id FROM account a
                   JOIN guest_profile gp ON gp.account_id = a.account_id WHERE a.email = @email);
SELECT @gp AS guest_profile_id;
```

### 19.1. Đăng nhập và vai trò (Module 1, FnbGuard)
Session lưu `accountId` (bảng `account`) và `role` (tên vai trò trong bảng `role`, gắn qua `account_role`) lúc đăng nhập. `FnbGuard.requireRole` / `requireKitchen` đọc lại hai giá trị đó.

```sql
SELECT a.account_id, a.full_name, a.email, a.account_type, r.role_name AS vai_tro, a.is_active
FROM account a
LEFT JOIN account_role ar ON ar.account_id = a.account_id
LEFT JOIN role r          ON r.role_id     = ar.role_id
WHERE a.email = @email OR r.role_name IN (N'Guest', N'Chef', N'F&B Staff');
```

### 19.2. Đổi accountId → guestProfileId
Đúng câu `GuestProfileDaoImpl.findIdByAccountId` chạy.

```sql
SELECT gp.guest_profile_id, gp.account_id, a.email
FROM guest_profile gp JOIN account a ON a.account_id = gp.account_id
WHERE a.email = @email;
```

### 19.3. Villa đang ở và gói ăn (Module 2, getDayPlan / listStays)
Giống `SQL_ACTIVE_STAY` trong `RoomBookingDaoImpl`: villa **Checked-In** mà khách là người đặt hoặc thành viên. Không ra dòng nào thì trang chọn món báo M4-003; ra từ 2 dòng thì phải chọn villa ở `/fnb/stays`.

```sql
SELECT rb.room_booking_id, rb.assigned_villa_number, rb.status, b.check_in_date, b.check_out_date,
       b.guest_count, rp.package_name, rp.included_meal_plan
FROM room_booking rb
JOIN booking b          ON b.booking_id  = rb.booking_id
JOIN retreat_package rp ON rp.package_id = b.package_id
WHERE rb.status = N'Checked-In'
  AND (b.guest_profile_id = @gp
       OR EXISTS (SELECT 1 FROM room_booking_member m
                  WHERE m.room_booking_id = rb.room_booking_id AND m.guest_profile_id = @gp));
```

### 19.4. Hồ sơ sức khoẻ của khách (Module 1, LayHoSoSucKhoe)
Câu thứ nhất là đúng điều kiện `SQL_OWN_DIET`: chỉ dị ứng / chế độ ăn đã đồng ý và chưa xoá. Câu thứ hai cho xem cả những dòng bị loại, để giải thích vì sao bị loại.

```sql
SELECT health_profile_id, data_category, condition_name, severity
FROM health_profile
WHERE guest_profile_id = @gp
  AND data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND consent_given = 1 AND is_deleted = 0;

SELECT health_profile_id, data_category, condition_name, consent_given, is_deleted
FROM health_profile
WHERE guest_profile_id = @gp;
```

### 19.5. Dị ứng của người đi cùng (NguoiDiCung)
Dị ứng khai theo bản khai cư trú của villa.

```sql
SELECT rd.room_booking_id, rd.declaration_id, rd.guest_name, hp.data_category, hp.condition_name, hp.severity
FROM residence_declaration rd
JOIN health_profile hp ON hp.declaration_id = rd.declaration_id
WHERE rd.room_booking_id IN (SELECT rb.room_booking_id FROM room_booking rb
                             JOIN booking b ON b.booking_id = rb.booking_id
                             WHERE b.guest_profile_id = @gp AND rb.status = N'Checked-In')
  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND hp.consent_given = 1 AND hp.is_deleted = 0;
```

### 19.6. Thực đơn theo bữa và món bị chặn vì dị ứng (LocDiUng)
Câu thứ nhất là món còn bán theo bữa (`findAvailableByMealType`). Câu thứ hai mô phỏng gần đúng việc lọc: món có chất trùng với tên dị ứng của khách. Code thật so **nguyên từ** sau khi tách dấu phẩy (`MenuSafetyUtil.matchedAllergens`), còn câu SQL này so theo chuỗi con nên chỉ để minh hoạ.

```sql
SELECT menu_item_id, item_name, meal_type, category, price, allergens, dietary_tags
FROM menu_item
WHERE meal_type = N'Breakfast' AND is_available = 1;

SELECT DISTINCT m.item_name, m.meal_type, m.allergens, hp.condition_name AS di_ung_cua_khach
FROM menu_item m
JOIN health_profile hp ON hp.guest_profile_id = @gp
                      AND hp.data_category = N'FOOD_ALLERGY'
                      AND hp.consent_given = 1 AND hp.is_deleted = 0
WHERE m.is_available = 1
  AND (',' + REPLACE(LOWER(m.allergens), ' ', '') + ',') LIKE ('%,' + REPLACE(LOWER(hp.condition_name), ' ', '') + ',%');
```

### 19.7. Xác nhận món (XacNhanMon): xem trước và sau khi bấm
Chạy trước khi bấm **Xác nhận món trong ngày**, bấm trên web, rồi chạy lại: có thêm (hoặc đổi) dòng trong `daily_meal_order` và `meal_order_item`.

```sql
SELECT o.meal_order_id, o.room_booking_id, o.order_date, o.meal_time, o.order_status,
       o.special_instructions, o.ordered_at,
       m.item_name, i.quantity, i.item_price_at_order
FROM daily_meal_order o
JOIN meal_order_item i ON i.meal_order_id = o.meal_order_id
JOIN menu_item m       ON m.menu_item_id  = i.menu_item_id
WHERE o.ordered_by_guest_profile_id = @gp AND o.order_date = @date
ORDER BY o.meal_time, m.item_name;
```

### 19.8. Ô ngày có dấu ✓ (những ngày đã đặt)
Giống `findActiveOrderDates`: ngày nào có đơn chưa huỷ thì ô ngày có dấu ✓.

```sql
SELECT DISTINCT o.order_date
FROM daily_meal_order o
WHERE o.ordered_by_guest_profile_id = @gp AND o.order_status <> N'Cancelled'
ORDER BY o.order_date;
```

### 19.9. Sửa món trong 5 phút, giờ chốt (SuaMon)
`ordered_at` là lúc đặt. Bữa còn sửa được khi chưa quá `ordered_at + 5 phút` và chưa tới giờ chốt (giờ phục vụ − 120 phút: sáng 05:00, trưa 10:00, tối 16:30). Câu này tính mốc khoá để đối chiếu với nút Sửa món trên web.

```sql
SELECT o.meal_order_id, o.meal_time, o.order_status, o.ordered_at,
       DATEADD(MINUTE, 5, o.ordered_at) AS het_5_phut,
       DATEADD(MINUTE, -120, CAST(CONVERT(VARCHAR(10), o.order_date, 23) + ' '
               + CASE o.meal_time WHEN N'Breakfast' THEN '07:00' WHEN N'Lunch' THEN '12:00' ELSE '18:30' END AS DATETIME2)) AS gio_chot,
       SYSDATETIME() AS bay_gio
FROM daily_meal_order o
WHERE o.ordered_by_guest_profile_id = @gp AND o.order_date = @date;
```

### 19.10. Huỷ bữa (POST /fnb/meals/cancel)
Huỷ thì `order_status` thành **Cancelled** (không xoá dòng).

```sql
SELECT meal_order_id, meal_time, order_status, ordered_at
FROM daily_meal_order
WHERE ordered_by_guest_profile_id = @gp AND order_date = @date;
```

### 19.11. Gọi thêm món (GoiThemTinhTien): đơn, món, dòng tiền
Sau khi bấm **Gọi thêm · Tính vào biệt thự**, 3 bảng cùng có dòng mới trong một transaction: `extra_fb_order`, `extra_fb_order_item`, `folio_line_item` (Module 5).

```sql
SELECT e.extra_fb_order_id, e.room_booking_id, e.order_date, e.order_time, e.total_amount, e.order_status,
       m.item_name, x.quantity, x.item_price_at_order
FROM extra_fb_order e
JOIN extra_fb_order_item x ON x.extra_fb_order_id = e.extra_fb_order_id
JOIN menu_item m           ON m.menu_item_id      = x.menu_item_id
WHERE e.ordered_by_guest_profile_id = @gp
ORDER BY e.extra_fb_order_id DESC;

SELECT TOP 10 l.line_item_id, l.folio_id, f.room_booking_id, l.charge_type, l.description, l.amount, l.charge_date
FROM folio_line_item l JOIN folio f ON f.folio_id = l.folio_id
WHERE l.source_module = N'M4'
ORDER BY l.line_item_id DESC;
```

### 19.12. Hoá đơn villa và demo lỗi M4-006
Gọi thêm chỉ được khi hoá đơn villa là **Open**. Demo lỗi: đóng tạm hoá đơn, thử gọi thêm, rồi **nhớ trả lại**.

```sql
SELECT f.folio_id, f.room_booking_id, f.folio_status, f.total_extra_fb
FROM folio f
WHERE f.room_booking_id IN (SELECT rb.room_booking_id FROM room_booking rb
                            JOIN booking b ON b.booking_id = rb.booking_id
                            WHERE b.guest_profile_id = @gp AND rb.status = N'Checked-In');

-- Demo M4-006 (thay 1 bằng room_booking_id ở trên)
UPDATE folio SET folio_status = N'Finalized' WHERE room_booking_id = 1;
-- … thử gọi thêm trên web, thấy hộp đỏ M4-006 …
UPDATE folio SET folio_status = N'Open' WHERE room_booking_id = 1;   -- TRẢ LẠI
```

### 19.13. Demo lỗi M4-003 (không có villa Checked-In)
Không cần sửa dữ liệu: đăng nhập bằng một khách **chưa check-in**. Câu dưới tìm những khách như vậy.

```sql
SELECT a.email, gp.guest_profile_id
FROM account a JOIN guest_profile gp ON gp.account_id = a.account_id
WHERE a.account_type = N'Guest'
  AND NOT EXISTS (SELECT 1 FROM booking b JOIN room_booking rb ON rb.booking_id = b.booking_id
                  WHERE b.guest_profile_id = gp.guest_profile_id AND rb.status = N'Checked-In');
```

### 19.14. Bảng bếp: phiếu theo ngày (MealPrepDashboard)
Giống câu `KITCHEN_ROWS`: bếp chỉ thấy **số villa**, không thấy tên khách. Đếm theo trạng thái thì ra số trên các cột của bảng bếp.

```sql
SELECT o.meal_order_id, rb.assigned_villa_number, o.meal_time, o.order_status, m.item_name, i.quantity, o.special_instructions
FROM daily_meal_order o
JOIN room_booking rb   ON rb.room_booking_id = o.room_booking_id
JOIN meal_order_item i ON i.meal_order_id    = o.meal_order_id
JOIN menu_item m       ON m.menu_item_id     = i.menu_item_id
WHERE o.order_date = @date AND o.order_status <> N'Cancelled'
ORDER BY o.meal_time, rb.assigned_villa_number;

SELECT order_status, COUNT(*) AS so_phieu
FROM daily_meal_order
WHERE order_date = @date
GROUP BY order_status;
```

### 19.15. Cờ dị ứng trên phiếu (CoDiUngBep, chỉ Chef thấy)
Dị ứng của khách đặt từng đơn trong ngày.

```sql
SELECT o.meal_order_id, rb.assigned_villa_number, hp.data_category, hp.condition_name, hp.severity
FROM daily_meal_order o
JOIN room_booking rb   ON rb.room_booking_id = o.room_booking_id
JOIN health_profile hp ON hp.guest_profile_id = o.ordered_by_guest_profile_id
WHERE o.order_date = @date
  AND hp.data_category IN (N'FOOD_ALLERGY', N'DIETARY_PREFERENCE')
  AND hp.consent_given = 1 AND hp.is_deleted = 0;
```

### 19.16. Đổi trạng thái (TrangThaiBep): xem trước và sau
Bấm **Bắt đầu nấu** rồi chạy lại: `order_status` đổi Ordered → Preparing. Câu thứ hai cho thấy dòng nhật ký vừa ghi.

```sql
SELECT meal_order_id, meal_time, order_status
FROM daily_meal_order
WHERE order_date = @date
ORDER BY meal_order_id DESC;

SELECT TOP 10 log_id, account_id, action, entity_affected, [timestamp], details
FROM audit_log
WHERE entity_affected LIKE N'daily_meal_order%' OR entity_affected LIKE N'extra_fb_order%'
ORDER BY log_id DESC;
```

### 19.17. Nhật ký đọc dữ liệu sức khoẻ (UC20)
Mỗi lần Chef mở bảng bếp có cờ dị ứng, Module 4 ghi một dòng hành động READ.

```sql
SELECT TOP 10 log_id, account_id, action, entity_affected, [timestamp], details
FROM audit_log
WHERE action = N'READ' AND entity_affected LIKE N'health_profile%'
ORDER BY log_id DESC;
```

### 19.18. Món ăn do Admin quản lý (Module 1, Master Data)
Món bị tắt (`is_available = 0`) sẽ không hiện trên trang chọn món; món đã chọn mà bị tắt thì khi lưu báo M4-005.

```sql
SELECT menu_item_id, item_name, meal_type, category, price, allergens, dietary_tags, is_available
FROM menu_item
ORDER BY meal_type, category, item_name;
```

