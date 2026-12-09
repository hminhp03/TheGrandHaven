# Đọc hiểu code và ôn bảo vệ Module 1 — The Grand Haven

Ngày đối chiếu mã nguồn: 04/11/2026. Tài liệu học từ code hiện tại, không thay thế SPEC, không sửa code và không chứng nhận tuân thủ pháp luật. Các nhận xét là kết quả đọc tĩnh, không đồng nghĩa đã kiểm thử mọi đường chạy.

## 1. Học tài liệu này như thế nào?

Phạm vi theo phần việc bạn mô tả: tài khoản, quản trị nhân viên và quyền, master data, villa, trạng thái, giao diện admin/staff, hồ sơ sức khỏe, consent, chính sách bảo vệ dữ liệu, xuất PDF và xóa dữ liệu. Các nghiệp vụ lễ tân/spa/buồng phòng hiển thị trong admin có thể thuộc Module 2–6; không tự nhận chúng thành code Module 1.

Với mỗi chức năng, hãy trả lời năm câu: nhận dữ liệu gì, kiểm tra gì, đọc/ghi bảng nào, trả kết quả gì, lỗi thì xử lý ra sao. Đọc theo URL → Servlet → Service → DAO → SQL → JSP. Không học thuộc từng biến hoặc chỉ đọc comment đầu file.

Tất cả đường dẫn ngắn trong phần giải thích tính từ `05-Development/TheGrandHeaven-Merged`; phụ lục cuối có liên kết tuyệt đối để mở code.

## 2. Kiến trúc cần giải thích được

```text
Browser gửi GET/POST
  → Filter theo mapping: đăng nhập, vai trò, trạng thái, ngôn ngữ...
  → Servlet: đọc HTTP, lấy danh tính từ session, gọi Service
  → Service: kiểm tra nghiệp vụ, điều phối DAO và transaction
  → DAO: PreparedStatement → SQL Server
  → Model/DTO → Servlet đặt request attributes
  → JSP/JSTL/EL → HTML, CSS, JavaScript trên trình duyệt
```

| Thành phần           | Nhiệm vụ                                   | Ví dụ               |
| ---------------------- | -------------------------------------------- | --------------------- |
| Controller             | Điều phối HTTP, chọn view hoặc redirect | MasterDataServlet     |
| Service interface      | Hợp đồng chức năng                      | MasterDataService     |
| Service implementation | Nghiệp vụ cụ thể                         | MasterDataServiceImpl |
| DAO                    | Đọc/ghi, ánh xạ ResultSet                | VillaDaoImpl          |
| Model                  | Dữ liệu thực thể                         | Villa, HealthProfile  |
| Request DTO            | Dữ liệu đầu vào                         | HealthProfileRequest  |
| Response DTO           | Dữ liệu chuyển ra view                    | StaffAccountDto       |
| JSP                    | Cấu trúc hiển thị và form               | master-data.jsp       |

Interface tách hợp đồng khỏi cách làm, hỗ trợ thay giả lập khi test. Việc dùng `new ...Impl()` vẫn là ghép phụ thuộc thủ công, không phải framework tự tiêm phụ thuộc.

`forward` dùng cùng request, giữ attributes; `sendRedirect` yêu cầu browser gửi request mới. Sau lưu thành công thường redirect để tránh refresh gửi lại form: Post/Redirect/Get. Không phải mọi nhánh hiện tại đều áp dụng giống nhau.

Request chỉ sống trong một lượt xử lý; session giữ danh tính/ngôn ngữ qua nhiều lượt; database lưu bền. JS đổi chữ hoặc màu không đồng nghĩa SQL đã cập nhật.

## 3. Bản đồ dữ liệu và chức năng

| Phần                         | Điểm bắt đầu                                  | Bảng chính                                                   |
| ----------------------------- | -------------------------------------------------- | -------------------------------------------------------------- |
| Đăng ký/đăng nhập/email | LoginServlet, RegisterServlet, AuthServiceImpl     | account, account_token, account_role, role                     |
| Liên hệ/mật khẩu          | AccountSettingsServlet, AccountServiceImpl         | account, account_token                                         |
| Nhân viên                   | StaffManagementServlet, StaffServiceImpl           | account, account_role, role, audit_log                         |
| Danh mục                     | MasterDataServlet, MasterDataServiceImpl           | villa_category, villa, spa_service, retreat_package, menu_item |
| Health chính khách          | HealthProfileServlet, HealthProfileServiceImpl     | guest_profile, health_profile, consent_record                  |
| Khách đi cùng              | CompanionHealthServlet, CompanionHealthServiceImpl | residence_declaration, health_profile và bảng booking        |
| Xóa sức khỏe               | DataDeletionServlet, DataDeletionServiceImpl       | health_profile, consent_record, audit_log                      |
| PDF/xóa account              | AccountPrivacyServlet, AccountPrivacyServiceImpl   | account, guest_profile, booking, payment, folio...             |

Phân biệt `account_id` với `guest_profile_id`: tài khoản và hồ sơ khách là hai thực thể. `booking_id` là đơn đặt; `room_booking_id` là phần đặt phòng trong đơn; `declaration_id` định danh khách khai báo. Không đổi các ID này cho nhau dù dữ liệu demo tình cờ có cùng số.

## 4. Đăng ký, email, đăng nhập và session

### Đăng ký

Đọc `AuthServiceImpl.register()` theo thứ tự:

1. Yêu cầu email; kiểm tra PasswordPolicy và confirmPassword.
2. Sinh verification token bằng SecureRandom; hạn hiện tại 16 phút.
3. Email đã verified thì từ chối. Account chưa verified có thể cập nhật thông tin/token.
4. Nếu account mới: insert account, assignRole Guest.
5. Gọi DAO lưu verification token qua cơ chế account_token.
6. Gửi link `/auth/verify-email?token=...` bằng EmailUtil.
7. Trả AccountResponse trạng thái UNVERIFIED.

`verifyEmail()` tìm token chưa hết hạn/chưa dùng, mark account verified, mark token used. `verifyOtp()` hiện trả false và ghi deprecated: không nhận OTP đăng ký là luồng chính đang chạy. Xác minh email đăng ký cũng không phải xác thực hai yếu tố mỗi lần login.

### Đăng nhập

`AuthServiceImpl.login()` tìm account bằng email hoặc role name; kiểm tra khóa tạm, active, verified, mật khẩu; reset đếm sai và lấy role từ DB. Tài khoản thường có khóa khoảng 15 phút khi đạt ngưỡng sai; demo có ngoại lệ.

LoginServlet tạo session mới, đặt `accountId`, `role`, `user`, thời gian bất hoạt 30 phút và CSRF token; hàm `destination()` quyết định trang theo role. Không chỉ dựa vào tên menu để giải thích điều hướng.

### Mật khẩu: phải trình bày đúng code

PasswordPolicy yêu cầu 8–32 ký tự, có A–Z, a–z, số và ký tự đặc biệt. Đây là kiểm tra độ mạnh, khác việc hash trước khi lưu.

**Hiện chưa thể nói mọi mật khẩu đều được BCrypt.** `register()` đang gán mật khẩu trực tiếp vào passwordHash; `login()` còn plain-text, so không phân biệt hoa thường, nhánh mật khẩu trống và bypass demo. Có hỗ trợ BCrypt nhưng không loại bỏ các nhánh này. Code còn log link xác minh chứa token.

Khi bảo vệ: nêu đây là giới hạn bản demo; hướng hoàn thiện là thống nhất BCrypt, bỏ bypass, kiểm tra phân biệt hoa thường và không log token. Không nói “an toàn tuyệt đối” dựa vào tên cột password_hash.

## 5. Quản trị nhân viên, quyền và trạng thái tài khoản

AuthFilter cho Admin/Manager vào `/admin/*`; Receptionist hoặc Admin vào `/reception/*`. Spa, housekeeping, checkout có filter/service riêng. Ẩn menu không thay thế phân quyền server.

Trong admin, mở nghiệp vụ staff vẫn cần giữ danh tính Admin thật; không phải đăng nhập giả danh người khác. Admin có quyền thao tác rộng nhưng không bỏ consent, quyền sở hữu và điều kiện nghiệp vụ. Có query sức khỏe yêu cầu đúng Admin, nên không suy rộng Manager luôn tương đương Admin ở mọi lớp.

`StaffServiceImpl`:

- `searchStaff()`: lọc role, active và từ khóa qua DAO.
- `createStaff()`: tên/email bắt buộc, kiểm tra email trùng, tạo account, ghi audit.
- `updateStaff()`: kiểm tra email trùng loại trừ ID đang sửa; không đổi vai trò quản trị viên cuối cùng khi không còn Admin/Manager active khác.
- `toggleStaffStatus()`: chặn tự vô hiệu hóa và vô hiệu hóa quản trị viên cuối cùng; cập nhật trạng thái, ghi audit.

Vô hiệu hóa giữ lịch sử và tham chiếu, khác xóa cứng. AccountStatusFilter/AuthFilter kiểm tra trạng thái tại các URL được mapping; không khẳng định mọi session role được làm mới ngay lập tức nếu chưa xem luồng cụ thể.

| Trường/trạng thái  | Ý nghĩa                                      |
| ---------------------- | ---------------------------------------------- |
| account.is_active      | Tài khoản có được hoạt động           |
| is_verified            | Email đã xác minh; khác active             |
| locked_until           | Khóa tạm do đăng nhập sai                 |
| catalog.is_active      | Có được khai thác/bán mới               |
| menu_item.is_available | Món có được đặt/phục vụ mới          |
| front_desk_status      | Tình trạng sử dụng căn villa              |
| housekeeping_status    | Sạch/bẩn độc lập với có khách          |
| booking/payment status | Trạng thái đơn/tiền, không phải account |

### Dashboard thật và phần còn tĩnh

AdminDashboardServlet lấy staff thật để tính totalStaff/activeStaff/inactiveStaff và danh sách review. Nhưng dashboard.jsp vẫn có số cảnh báo 5, một số tổng hợp danh mục và sự kiện giờ 10:21/09:58/09:41 viết cứng. DAO ghi audit và UI đọc audit là hai việc khác nhau. Không nhận các dòng mẫu là nhật ký thời gian thực.

## 6. Quản lý villa và master data

### Hạng villa khác villa vật lý

`villa_category`: loại sản phẩm, tên, sức chứa, phòng ngủ, diện tích, giá cơ bản/đêm, mô tả/ảnh, active. `villa`: căn thực tế, mã/số căn, category ID, ghi chú và trạng thái vận hành. Một hạng có nhiều căn.

Ví dụ Private Pool Wellness là hạng; V-101 là một căn. Đặt hạng chưa đồng nghĩa đã gán căn. Chưa có assigned villa trước check-in có thể đúng nghiệp vụ.

### Luồng GET và lưu

```text
GET /admin/master-data?tab=...
 → MasterDataServlet → MasterDataServiceImpl → DAO
 → request attributes → master-data.jsp
POST /admin/master-data/save hoặc /toggle
 → parse tham số/ảnh → Service validate → DAO insert/update
 → audit → phản hồi và đọc dữ liệu mới
```

Nhóm chính hiện thấy: hạng villa, villa vật lý, spa, gói nghỉ dưỡng, món ăn. Không tự gọi sáu tab nếu code/UI chỉ có năm nhóm này.

### Quy tắc hạng villa

`saveVillaCategory()` yêu cầu tên không trống; sức chứa, số phòng ngủ, diện tích > 0; giá BigDecimal không âm; tên không trùng (loại trừ chính ID đang sửa). Update sang inactive bị chặn khi còn booking chưa hoàn tất. Insert tạo ID mới, update giữ ID.

BigDecimal tránh sai số nhị phân của double cho tiền. Hiển thị `2.061.280` là định dạng; server vẫn cần số chuẩn để parse. Đổi hậu tố VNĐ không tự đổi tỷ giá hay đơn vị dữ liệu.

### Quy tắc villa thực tế

`saveVilla()` trim số villa, giới hạn 50 ký tự, giới hạn mẫu ký tự; category ID > 0; kiểm tra trùng số. Nếu có booking mở thì không cho đổi hạng/số căn. `toggleVilla()` không cho ngừng khi có open bookings hoặc Occupied. DAO còn guard ở SQL.

### Ngừng hoạt động phải có hiệu lực ở luồng bán

Chỉ ẩn ở UI chưa đủ: request cũ vẫn gửi được. Booking/spa/menu phải kiểm tra lại active/available trước ghi giao dịch. Service kiểm tra giúp thông báo rõ; SQL guard/khóa hạn chế dữ liệu đổi đồng thời.

| Đối tượng  | Điều kiện chặn ngừng đã thấy                                   |
| -------------- | ---------------------------------------------------------------------- |
| Hạng villa    | Còn booking chưa hoàn tất                                          |
| Villa vật lý | Booking mở hoặc đang có khách                                     |
| Spa            | Session Scheduled hoặc booking gói có liên quan                    |
| Gói retreat   | Booking chưa hoàn tất; gói base Bed and Breakfast bị chặn riêng |
| Món ăn       | DAO kiểm tra đơn chưa Delivered/Cancelled                          |

`acknowledgeImpact` không phải quyền vượt qua điều kiện đang sử dụng. Không khẳng định mọi race condition đã được chứng minh an toàn chỉ vì có một lần SELECT kiểm tra.

### Ảnh/chữ từ admin ra trang khách

MasterDataServlet gọi ImageStorageService cho ảnh mới; dữ liệu đường dẫn được lưu qua Service/DAO. Trang khách phải đọc cùng nguồn. Với Dining: getDiningContent() trả name/description/image/available theo slot; DishImageFilter cấp dữ liệu, saveMenuItem() invalidate DishImages. Không phải copy HTML thủ công.

Giới hạn: Dining còn mapping slot theo ID seed và fallback. Không hứa mỗi món tạo mới tự sinh khối quảng bá ở mọi vị trí tĩnh. Bản dịch seed cũng có thể khiến tên hiển thị khác raw value.

## 7. Các trạng thái vận hành villa trong admin

Đây là tích hợp nghiệp vụ Module 2. Đọc FrontDeskStatus, HousekeepingStatus, VillaStatusPolicy và VillaStatusServiceImpl.

| Giá trị DB     | Nghĩa                             |
| ---------------- | ---------------------------------- |
| Vacant           | Trống                             |
| Occupied         | Có khách                         |
| Departure        | Đến hạn rời phòng             |
| Expected Arrival | Dự kiến nhận phòng             |
| Out of Order     | Hỏng/ngừng khai thác do sự cố |
| Out of Service   | Tạm ngừng phục vụ              |
| Clean / Dirty    | Trục sạch/bẩn riêng            |

`canCheckIn()` yêu cầu Vacant hoặc Expected Arrival và Clean. Luồng nhận phòng còn điều kiện active, assignment, có người ở... nên policy không phải toàn bộ kiểm tra.

`receptionistTargets()` tính chuyển trạng thái hợp lệ: có khách không thể tùy ý thành trống; Occupied sang Departure khi đến hạn; Departure có thể về Occupied. Maintenance chưa xử lý thì không mở lại tùy tiện. Occupied/Expected Arrival không phải tùy chọn đặt tay tự do.

`changeStatus()` dùng transaction và compare-and-set: update theo trạng thái cũ; không đổi dòng nào thì báo dữ liệu đã thay đổi, yêu cầu tải lại. Đây là tránh ghi đè khi hai người thao tác. `getBoard()` còn gọi lifecycle/night audit theo ngày. Muốn giải thích job phải đọc thêm VillaLifecycleServiceImpl/HousekeepingJobRuntime, không nhận là CRUD đơn giản.

## 8. Hồ sơ sức khỏe: học theo cả dữ liệu và luồng

### Các nhóm

| data_category      | Nội dung                              |
| ------------------ | -------------------------------------- |
| PHYSICAL_CONDITION | Tình trạng thể chất/chấn thương |
| DIETARY_PREFERENCE | Chế độ ăn                          |
| FOOD_ALLERGY       | Dị ứng và mức độ                 |

Tên lưu và tên dịch UI khác nhau. Mã severity cần thống nhất trong DB; dịch Moderate thành Vừa chỉ thay nhãn.

### GET hồ sơ chính khách

HealthProfileServlet lấy accountId trong session, resolve guestProfileId, gọi service đọc profile theo role, chia physicalList/dietaryList/allergyList cho JSP. CompanionHealthPage bổ sung bối cảnh kỳ nghỉ/khách đi cùng. Đặt villa không tự tạo chẩn đoán sức khỏe.

### POST và batch save

Form gửi consentGiven, isBatch, physicalCondition/physicalSeverity/physicalNotes, selectedDiets, selectedAllergies và ghi chú. Servlet kiểm tra consent rồi tạo DTO. Nếu physicalCondition trống, không có dòng thể chất mới. Vì vậy nhập ăn chay/dị ứng không làm số “Tình trạng thể chất” tăng.

`saveBatchProfiles()`:

1. Không consent → từ chối; requests rỗng → trả về.
2. Mở connection, autoCommit=false.
3. Xác định các category được gửi lên, xóa dữ liệu cũ trong các category đó.
4. Tạo dòng mới; encrypt ghi chú; insert health_profile.
5. Ghi consent và audit cùng connection.
6. Commit; có exception thì rollback; đóng connection.

Nhóm không gửi không tự xóa. Bỏ chọn hết không nhất thiết là xóa toàn bộ: cần dùng thao tác xóa riêng. `saveProfile()` đơn lẻ không có transaction bao trùm consent/insert/audit như batch; không mô tả chúng nguyên tử giống nhau.

### Khách đi cùng

CompanionHealthServiceImpl lấy kỳ nghỉ/người qua StayService và SpaSessionService. Khách có account riêng được phân biệt với người chỉ có declaration. `requireAccess()` đối chiếu booking và khách được chọn; không chỉ tin declarationId từ browser.

`save()` kiểm tra confirmed, quyền, HealthOptions, chuyển form thành rows; thay category gửi lên, ghi consent/audit trong transaction. shareWithSpa kiểm soát chia sẻ thể chất; có grant-only cho dòng cũ. Không đồng nhất đồng ý lưu với tất cả loại chia sẻ.

Xóa theo gói/khách đi cùng kiểm tra kỳ nghỉ đã kết thúc và xác nhận danh tính; ghi rút đồng ý. Account người khai không phải ID của người được khai.

### Ai đọc gì?

Trong getProfileForRole(): Guest đọc profile được truyền vào theo luồng own-profile; Therapist nhóm thể chất; Chef nhóm chế độ ăn/dị ứng và không có conditionNotes trong DTO; Admin dùng query shared yêu cầu Admin active, consent và chưa xóa; các vai trò khác từ chối.

**Giới hạn phải biết:** generic findByCategory() chỉ lọc guest/category/is_deleted, không tự có đủ assignment/consent của Therapist. Các màn session/spa có đường kiểm tra riêng. Muốn chứng minh “chỉ chuyên viên được phân công thấy” phải mở đúng query của màn session, không chỉ viện hàm generic. Một số READ audit còn bỏ qua lỗi; riêng admin shared-read có transaction với audit.

## 9. Bảo mật: phân biệt nguyên tắc và thực tế

Authentication: ai đang dùng? Authorization: được thao tác dữ liệu nào? Validation: dữ liệu có hợp lệ? Encryption: bảo vệ nội dung lưu. Một cơ chế không thay ba cơ chế còn lại.

PreparedStatement truyền giá trị qua `?` giúp chống SQL injection. Ví dụ delete health item có cả health_profile_id và guest_profile_id, giảm nguy cơ đoán ID xóa bản ghi người khác. `<c:out>` escape HTML giúp hạn chế XSS; phải kiểm tra đúng view, không suy rộng toàn dự án.

EncryptionUtil dùng AES/GCM/NoPadding, IV ngẫu nhiên 12 byte, tag 128 bit; gộp IV+ciphertext rồi Base64 để lưu. Giải mã cần cùng key. Base64 chỉ là mã biểu diễn, không phải bảo mật. Cùng ghi chú mã hóa hai lần có thể khác do IV.

Key đọc AES_SECRET_KEY; vẫn còn fallback phát triển viết cứng. Production cần key riêng/độ dài hợp lệ; thay key mà không chuyển dữ liệu cũ có thể mất khả năng giải mã. Không chép key hoặc mật khẩu cấu hình vào slide.

Trong luồng health đã đọc, chỉ notes_encrypted được encrypt; condition_name và severity còn rõ. Không nói “mã hóa toàn bộ hồ sơ”. Có tên nghị định/checkbox không đồng nghĩa đã đạt tuân thủ pháp lý đầy đủ.

### Những điểm còn cần hoàn thiện

- AuthServiceImpl còn plaintext, case-insensitive comparison, demo bypass, log token.
- AuthFilter gọi DAO trực tiếp và nhánh lỗi DB cho đi tiếp; không phải fail-closed hoàn chỉnh.
- HealthProfileServlet còn xóa bằng GET; nên thống nhất POST và CSRF cho mutation.
- resolveGuestProfileId() fallback accountId khi lỗi, dù hai ID không tương đương.
- Một số staff/master-data update và audit không cùng transaction; audit master data còn best-effort.
- Một số query generic health chưa đủ assignment/consent.

Đây là điểm đọc code để biết trả lời và hướng sửa, không phải tuyên bố đã kiểm thử khai thác. Không tự nhận mọi luồng đều bảo mật chỉ từ một filter.

## 10. Chính sách bảo vệ dữ liệu và modal

personal-data-policy-body.jspf là nội dung chính sách; personal-data-policy.jsp là trang độc lập. Health edit include cùng nội dung trong dialog. healthPolicyLink mở healthPolicyDialog bằng showModal(), không rời form.

health-policy-dialog.js chặn navigation, reset cuộn nội dung, khóa scroll nền; đóng qua nút/backdrop/Escape; khôi phục focus. Mở chính sách không tự tick consent. Server vẫn kiểm tra đồng ý khi lưu.

Văn bản chính sách là thông tin hiển thị; enforcement nằm ở Service/DAO/Filter. Cam kết về chuẩn thanh toán, lưu trữ, phạm vi chia sẻ... không tự được chứng minh chỉ vì có câu trong chính sách. Phụ lục tham khảo bên ngoài không phải văn bản pháp lý do nhóm tự ban hành. Tài liệu này không xác nhận nội dung chính sách hợp pháp đầy đủ.

## 11. PDF, xóa sức khỏe và xóa tài khoản

### Xuất dữ liệu

POST /account/privacy, action=export và password. Servlet lấy user từ session, không nhận accountId do form chỉ định; kiểm tra accountPrivacyCsrf; giới hạn xác nhận sai trong session. Service khóa/xác minh account, DAO đọc các trường cho phép, audit READ và commit. AccountDataPdf chuyển JSON nội bộ thành PDF, trả application/pdf và attachment, no-store.

PDF gồm account, hồ sơ cơ bản, booking, booking payments, folio, folio payments và consent theo truy vấn. Không xuất mật khẩu/token/giấy tờ/sức khỏe. “Đầy đủ” nghĩa là đủ trong phạm vi cho phép, không phải SELECT * toàn database.

### Xóa sức khỏe riêng

DataDeletionServiceImpl xác nhận mật khẩu, chặn còn kỳ nghỉ active/upcoming, hard-delete health, ghi consent withdrawal và audit trong transaction. Không tự xóa account hay booking. Luồng companion có phạm vi gói/declaration khác.

### Xóa tài khoản

AccountPrivacyServiceImpl yêu cầu confirmed và password, chỉ Guest không có staff role; chặn kỳ nghỉ/khoản chưa hoàn tất. SERIALIZABLE + transaction gom erase và audit. DAO dọn health/token/role, rút consent, làm trống profile, ẩn danh account bằng email ngẫu nhiên và vô hiệu hóa, giữ chứng từ liên kết. Servlet hủy session.

Vì vậy “xóa tài khoản” không phải xóa mọi hàng lịch sử. Privacy password verification nghiêm hơn login demo; mật khẩu mặc định demo không tự vượt kiểm tra này. Code dọn identity SSO cũ không chứng minh có login SSO đang được cung cấp.

## 12. UI, song ngữ và chuyển trang

JSP tạo HTML/dữ liệu; CSS font/màu/khoảng cách; JS modal/menu/điều hướng. CSS không ghi SQL. Lỗi font có thể do specificity, thứ tự tải hoặc font tải muộn, không phải mặc định Java chậm.

admin-workspace.js và staff-workspace.js giữ shell sidebar/topbar, tải nghiệp vụ trong iframe cùng origin; chuẩn bị class embed để ẩn shell trang con, đổi pane phải khi sẵn sàng, phối hợp URL/history/form. Đây không phải React SPA; truy vấn DB/request thật vẫn có độ trễ.

Ví dụ root cause đã sửa: đường /spa-services được nhận nhưng /spa-services/detail từng thiếu allowed rule, nên trang con render shell đầy đủ tạo hai sidebar. Bổ sung đường detail để đi qua prepare đúng. Chỉ ẩn một phần tùy tiện không giải quyết nguyên nhân navigation.

staff-first-paint áp class sớm; site-motion hỗ trợ chuyển trang khách; asset version giúp lấy bản mới. Mục tiêu là giảm nhấp nháy/giữ bố cục, không hứa mọi thao tác không load hoặc không lỗi.

LocaleFilter đồng bộ lang/cookie/session và request attributes, bundle msg. messages*.properties, SpaI18n và i18n-admin.js phục vụ các vùng khác nhau. Cần dịch cả dữ liệu động/thông báo lỗi. Không dịch tên người, email hoặc đổi mã enum DB sang tiếng Việt. Ngôn ngữ EN vẫn có thể dùng VNĐ.

## 13. Tự debug theo triệu chứng

**Ngừng hoạt động vẫn bán:** trace action và ID đúng category hay villa → service → SQL rows affected; sau đó đọc luồng tạo booking kiểm tra active trước insert. Badge đỏ không chứng minh chặn server.

**Health không có giá trị:** kiểm tra đang chọn account hay declaration; ID đúng không; POST có physicalCondition/consent không; tạo DTO chưa; transaction rollback không; GET category/role đúng không. Dị ứng không phải thể chất.

**Ảnh không đổi:** Part upload → ImageStorageService → image_path DB → GET ngoài khách → fallback/cache/slot → URL ảnh trong network. UPDATE thành công nhưng view hardcode vẫn có thể sai.

**500:** lấy root cause và class/method/dòng; phân biệt cấu hình, schema, nghiệp vụ, JSP. Không chỉ giấu lỗi khi dữ liệu vẫn hỏng. Không in token/email/health ra log hoặc slide để debug.

## 14. Demo bảo vệ 10–15 phút

1. Nêu phạm vi mình thực sự làm; mở một luồng Servlet → Service → DAO.
2. Minh họa đăng ký/xác minh email/login bằng dữ liệu thử; không chiếu secret/token.
3. Admin tìm/lọc/sửa nhân viên, giải thích role và chặn admin cuối.
4. Phân biệt hạng villa/căn; sửa bản ghi thử không có booking và kiểm tra trang khách.
5. Item đang sử dụng bị chặn ngừng; không thay đơn khách thật để demo.
6. Nhập ba nhóm health, mở chính sách, chưa consent bị từ chối rồi lưu thành công.
7. Trình bày quyền đọc bằng đúng query màn demo; không chỉ ẩn menu.
8. Xuất PDF; chỉ demo xóa với account thử đủ điều kiện.
9. Nêu giới hạn biết rõ và hướng hoàn thiện.

Chuẩn bị SQL Server/Tomcat/SMTP và dữ liệu trước; không cần ngrok/VNPay để giải thích CRUD Module 1. Không nhận toàn bộ module staff hiển thị trong admin là do mình viết.

## 15. Câu hỏi phản biện và đáp án gợi ý

| Câu hỏi                                          | Cách trả lời                                                                                         |
| -------------------------------------------------- | ------------------------------------------------------------------------------------------------------- |
| Vì sao tách Service/DAO?                         | HTTP, nghiệp vụ và truy cập dữ liệu có trách nhiệm riêng; dễ test/bảo trì.                 |
| Interface có tự tạo transaction không?         | Không; implementation phải quản lý connection/commit/rollback.                                      |
| Admin sao không ngừng được villa có khách?  | Có quyền truy cập không được phá điều kiện nghiệp vụ.                                      |
| Deactivate khác DELETE?                           | Chặn khai thác mới nhưng giữ dữ liệu và lịch sử.                                              |
| Đặt hạng sao chưa có số villa?               | Loại sản phẩm và assignment căn thực tế là hai bước khác.                                    |
| Clean sao không check-in được?                 | Còn front status, active, khách đang ở và điều kiện booking.                                    |
| Transaction dùng khi nào?                        | Các ghi cần cùng thành công/thất bại, như batch health+consent+audit.                           |
| PreparedStatement có đủ phân quyền không?    | Không; còn WHERE ownership/role và kiểm tra server.                                                 |
| Consent tại sao kiểm tra hai chỗ?               | UI thể hiện lựa chọn; server ngăn request bị sửa/bỏ qua.                                        |
| AES khác BCrypt?                                  | AES giải mã bằng key; BCrypt kiểm tra mật khẩu một chiều; code hiện chưa thống nhất BCrypt. |
| Base64 có bảo mật không?                       | Không, chỉ là biểu diễn bytes thành text.                                                         |
| Tại sao thể chất vẫn 0?                        | Không có physical row; các category độc lập.                                                      |
| Xóa health khác xóa account?                    | Phạm vi dữ liệu khác, account còn ẩn danh/thu hồi quyền.                                        |
| Vì sao export lấy ID từ session?                | Tránh người dùng sửa ID để xuất dữ liệu người khác.                                        |
| PDF có xuất mọi dữ liệu không?               | Không; chỉ các trường cho phép, loại trừ dữ liệu nhạy cảm đã nêu.                        |
| Menu không đổi vì sao?                         | Shell ngoài iframe giữ nguyên, chỉ thay nội dung nghiệp vụ.                                      |
| Audit trên dashboard có thật hết không?       | Không; hiện còn dòng mẫu, khác với DAO ghi audit.                                                |
| Email verification có phải 2FA?                  | Không; xác minh đăng ký khác yếu tố thứ hai mỗi lần đăng nhập.                            |
| Có đảm bảo tuân thủ pháp luật hoàn toàn? | Không tự chứng nhận; chỉ trình bày cơ chế đã làm và giới hạn.                            |
| Ưu tiên sửa gì?                                | Auth/plaintext/bypass, query quyền, POST+CSRF, audit transaction, bỏ dashboard mẫu.                  |

## 16. Kế hoạch học ba buổi

Buổi 1: kiến trúc, session, auth, StaffService. Buổi 2: category/villa, active, chuyển trạng thái; đọc một action đến SQL. Buổi 3: health/consent/AES/export-delete/UI; thực hành demo và tự trả lời bảng câu hỏi. Mỗi buổi ghi năm câu chưa hiểu rồi tìm đúng method.

Lời mở đầu tham khảo: “Phần em phụ trách quản lý tài khoản, phân quyền, dữ liệu danh mục và hồ sơ sức khỏe. Em dùng Servlet điều phối request, Service kiểm tra nghiệp vụ và DAO truy cập SQL Server. Em phân biệt quyền thao tác với điều kiện dữ liệu: Admin vẫn không được ngừng một villa đang có khách. Với sức khỏe, consent được kiểm tra ở server. Sau đây em trình bày một luồng cụ thể đến database.” Chỉ dùng cách nói này cho phần bạn thực sự tham gia.

## 17. Phụ lục liên kết mã nguồn

Các liên kết bên dưới dựa trên file hiện tại; dòng sẽ thay đổi khi sửa code. Comment UC/BR cũ có chỗ chưa thống nhất: không tự coi đó là số hiệu BR mới hoặc thay nguồn chuẩn.

### Kien truc

- [03-Design/ADR-001_MVC-Pattern.md](D:/fal26-isp392-is2005-g4/03-Design/ADR-001_MVC-Pattern.md)
- [03-Design/Coding-Convention.md](D:/fal26-isp392-is2005-g4/03-Design/Coding-Convention.md)
- [03-Design/Database/resort.sql](D:/fal26-isp392-is2005-g4/03-Design/Database/resort.sql)

### Auth va quyen

- [AuthServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AuthServiceImpl.java)
  - [register()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AuthServiceImpl.java:38)
  - [verifyEmail()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AuthServiceImpl.java:145)
  - [login()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AuthServiceImpl.java:161)
- [LoginServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/auth/LoginServlet.java)
- [RegisterServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/auth/RegisterServlet.java)
- [AccountServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AccountServiceImpl.java)
- [PasswordPolicy.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/util/PasswordPolicy.java)
- [AuthFilter.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/filter/AuthFilter.java)
- [AccountStatusFilter.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/filter/AccountStatusFilter.java)
- [StaffServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/StaffServiceImpl.java)
- [StaffManagementServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/admin/StaffManagementServlet.java)
- [AdminDashboardServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/admin/AdminDashboardServlet.java)

### Villa va danh muc

- [MasterDataServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/admin/MasterDataServlet.java)
- [MasterDataServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java)
  - [saveVilla()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:71)
  - [toggleVilla()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:104)
  - [saveVillaCategory()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:186)
  - [saveSpaService()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:221)
  - [saveRetreatPackage()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:245)
  - [saveMenuItem()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:268)
  - [toggleVillaCategory()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/MasterDataServiceImpl.java:299)
- [VillaDaoImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/dao/impl/VillaDaoImpl.java)
- [VillaCategoryDaoImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/dao/impl/VillaCategoryDaoImpl.java)
- [VillaStatusPolicy.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/util/VillaStatusPolicy.java)
  - [canCheckIn()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/util/VillaStatusPolicy.java:25)
  - [receptionistTargets()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/util/VillaStatusPolicy.java:54)
- [VillaStatusServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/VillaStatusServiceImpl.java)
  - [changeStatus()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/VillaStatusServiceImpl.java:140)
- [ImageStorageServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/ImageStorageServiceImpl.java)

### Health va privacy

- [HealthProfileServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/auth/HealthProfileServlet.java)
- [HealthProfileServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java)
  - [saveProfile()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java:43)
  - [saveProfile()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java:48)
  - [saveBatchProfiles()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java:80)
  - [saveBatchProfiles()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java:85)
  - [getProfileForRole()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java:161)
  - [getProfileForRole()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/HealthProfileServiceImpl.java:166)
- [HealthProfileDaoImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/dao/impl/HealthProfileDaoImpl.java)
- [CompanionHealthServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/CompanionHealthServiceImpl.java)
  - [save()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/CompanionHealthServiceImpl.java:366)
  - [requireAccess()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/CompanionHealthServiceImpl.java:442)
- [CompanionHealthServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/auth/CompanionHealthServlet.java)
- [DataDeletionServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/DataDeletionServiceImpl.java)
  - [permanentDelete()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/DataDeletionServiceImpl.java:53)
- [AccountPrivacyServlet.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/controller/auth/AccountPrivacyServlet.java)
- [AccountPrivacyServiceImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AccountPrivacyServiceImpl.java)
  - [exportData()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AccountPrivacyServiceImpl.java:37)
  - [deleteAccount()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AccountPrivacyServiceImpl.java:55)
  - [passwordMatches()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/service/impl/AccountPrivacyServiceImpl.java:91)
- [AccountPrivacyDaoImpl.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/dao/impl/AccountPrivacyDaoImpl.java)
  - [exportData()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/dao/impl/AccountPrivacyDaoImpl.java:69)
  - [eraseData()](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/dao/impl/AccountPrivacyDaoImpl.java:116)
- [EncryptionUtil.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/util/EncryptionUtil.java)
- [AccountDataPdf.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/util/AccountDataPdf.java)

### UI

- [web/views/admin/dashboard.jsp](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/views/admin/dashboard.jsp)
- [web/views/admin/master-data.jsp](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/views/admin/master-data.jsp)
- [web/views/admin/staff-management.jsp](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/views/admin/staff-management.jsp)
- [web/views/health/health-profile-edit.jsp](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/views/health/health-profile-edit.jsp)
- [web/views/health/health-profile.jsp](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/views/health/health-profile.jsp)
- [web/views/pages/personal-data-policy-body.jspf](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/views/pages/personal-data-policy-body.jspf)
- [web/assets/js/health-policy-dialog.js](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/assets/js/health-policy-dialog.js)
- [web/assets/js/admin-workspace.js](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/assets/js/admin-workspace.js)
- [web/assets/js/staff-workspace.js](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/assets/js/staff-workspace.js)
- [web/assets/css/admin-workspace-headings.css](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/web/assets/css/admin-workspace-headings.css)
- [LocaleFilter.java](D:/fal26-isp392-is2005-g4/05-Development/TheGrandHeaven-Merged/src/java/com/grandhaven/filter/LocaleFilter.java)
