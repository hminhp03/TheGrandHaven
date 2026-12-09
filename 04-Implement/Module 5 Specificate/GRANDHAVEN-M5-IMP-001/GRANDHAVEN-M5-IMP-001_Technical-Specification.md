# Module 5 — Consolidated Checkout & Analytics
# Technical Specification — GRANDHAVEN-M5-IMP-001

| Thuộc tính | Giá trị |
|---|---|
| Document ID | GRANDHAVEN-M5-IMP-001 |
| Phiên bản | 2.4 — đối chiếu triển khai hiện tại (as-built) |
| Ngày cập nhật | 2026-11-08 |
| Mốc đối chiếu | Working tree của TheGrandHeaven; HEAD tại lúc kiểm tra: 22eadc63; bao gồm thay đổi local chưa commit |
| Chủ sở hữu | Module 5 — FA26-ISP392-IS2005-G4 |
| Người cập nhật | Đối chiếu mã nguồn theo yêu cầu của thành viên Module 5 |
| Trạng thái | Chờ nhóm review; không phải chứng nhận toàn bộ chức năng đã nghiệm thu |
| Tài liệu kiểm thử | [GRANDHAVEN-M5-TDD-001_Test-Specification.md](GRANDHAVEN-M5-TDD-001_Test-Specification.md) |

## Changelog

| Ngày | Phiên bản | Nội dung |
|---|---|---|
| 2026-10-06 | 1.0 | Bản thiết kế ban đầu. |
| 2026-11-01 | 2.0 | Thay các contract dự kiến bằng tên class/method/URL thực tế; bổ sung Guest Folio, VNPAY IPN/đối soát, VietQR xác nhận thủ công, schema tương thích, UC25 và giới hạn triển khai. |
| 2026-11-06 | 2.1 | Đồng bộ project TheGrandHeaven, callback VNPay, VietQR và kiểm thử hiện tại. |
| 2026-11-08 | 2.2 | Bổ sung sequence diagram UC21–UC25, Guest Folio, cập nhật trạng thái checkout và đối soát theo source hiện tại. |
| 2026-11-08 | 2.3 | Rà soát quyền Admin, callback, số liệu doanh thu và phạm vi test. Cập nhật lệnh biên dịch độc lập và bằng chứng kiểm thử. |
| 2026-11-08 | 2.4 | Đồng bộ retry Sandbox, đối soát VNPay/VietQR, 54 kiểm tra regression và sơ đồ Markdown/draw.io. |

## 1. Phạm vi và nguồn đối chiếu

Tài liệu mô tả code hiện có, không sửa hoặc thay thế use case specification gốc. Contract ghi dưới đây là hành vi quan sát từ source; vấn đề chưa khớp được ghi tại §12, không coi là đã sửa.

Gốc project: `05-Development/TheGrandHeaven`. Các đường dẫn `src/java/...`, `web/...`, `test/...` trong tài liệu tính từ gốc project.

Nguồn tại repository:

1. [Use Case Specification — UC21–UC25](../../../02-Requirement/Docs-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md).
2. [Business Rules](../../../02-Requirement/Docs-Requirement/Business_Rules.md).
3. [Schema SQL Server](../../../03-Design/Database/resort.sql), gồm cả các phần tương thích sau CREATE TABLE.
4. [ADR-001 — MVC + Service + DAO](../../../03-Design/ADR-001_MVC-Pattern.md).
5. [Coding Convention](../../../03-Design/Coding-Convention.md).
6. Controller, Service, DAO, DTO, View và test trong project nêu trên.

Không giữ các mã BR-08…BR-13 với ý nghĩa do bản M5 cũ tự gán: Business_Rules.md hiện dùng một số mã này cho nghiệp vụ khác. Tài liệu này truy vết BR-02 (chặn checkout), BR-03 (phân quyền), BR-07 (tích hợp Folio), còn quy tắc review/doanh thu/công suất được truy vết trực tiếp UC23/24/25, không tạo BR mới.

### 1.1. Ranh giới module

| Chức năng | Phạm vi |
|---|---|
| UC21 | Receptionist xem ledger, kiểm tra dịch vụ, điều chỉnh phí và chốt hóa đơn theo room_booking_id. |
| UC22 | Thu số dư, trả phòng, giải phóng villa; VNPay Credit Card / ATM, VietQR cá nhân, đối soát và số dư 0. |
| UC23 | Guest sở hữu booking gửi một review sau khi toàn bộ phòng đã checkout. |
| UC24 | Admin xem doanh thu của Folio Paid theo ngày checkout thực tế. |
| UC25 | Admin xem báo cáo tháng và xuất Excel công suất villa/hiệu suất Therapist. |
| Guest Folio | Màn hình đọc chi phí của Guest hỗ trợ UC21/BR-07; không thêm số hiệu UC mới. |
| Thanh toán booking | UC07, Module 2: PaymentService/PaymentServiceImpl, booking_payment; chỉ mô tả điểm tích hợp với M5. |
| Spa/F&B | M3/M4 tạo ledger và hoàn tất dịch vụ. M5 kiểm tra readiness, không thay vai trò Therapist/Chef/F&B Staff. |
| Housekeeping | M5 cập nhật villa Vacant/Dirty; quy trình phân công/dọn phòng thuộc M6. Không suy ra M5 tự tạo cleaning_task. |

## 2. Kiến trúc và bản đồ mã nguồn

```mermaid
flowchart LR
  V[JSP / Browser] --> F[CheckoutAuthFilter + CsrfFilter]
  F --> C[controller.checkout Servlets]
  C --> S[CheckoutService / GuestFolioService / ReviewService / AnalyticsService]
  S --> D[DAO interfaces và implementations]
  D --> DB[(SQL Server)]
  S --> G[VnpayGateway / VietQrGateway / ReportWorkbook]
```

| Layer | File/class hiện có |
|---|---|
| Controller UC21 | controller/checkout/GenerateInvoiceServlet.java |
| Controller UC22 | ProcessPaymentServlet, CheckoutSummaryServlet, ConfirmVietQrTransferServlet, VnpayNotificationServlet, VnpayReturnServlet |
| Controller Guest | GuestFolioServlet, SubmitReviewServlet |
| Controller Analytics | RevenueDashboardServlet, ExportReportServlet |
| Service | service/CheckoutService.java; GuestFolioService.java; ReviewService.java; AnalyticsService.java |
| Service implementation | service/impl/CheckoutServiceImpl.java; GuestFolioServiceImpl.java; ReviewServiceImpl.java; AnalyticsServiceImpl.java |
| DAO | CheckoutDao, FolioDao, FolioLineItemDao, PaymentDao, ReviewDao, GuestFolioDao, AnalyticsDao; lớp tương ứng trong dao/impl |
| Entity | model/Folio.java; FolioLineItem.java; Payment.java; Review.java; dùng chung Booking, RoomBooking, Villa, AuditLog |
| Request DTO | PaymentRequest, ReviewRequest, ReconcilePaymentRequest |
| Response DTO | FolioSummaryResponse, ReviewResponse, OccupancyReportResponse, RevenueDashboardResponse, RevenueEntryResponse, VietQrTransferResponse |
| Utility | util/FolioCalculator.java; VnpayGateway.java; VietQrGateway.java; ReportWorkbook.java; JdbcConnectionProvider.java |
| Security | filter/CheckoutAuthFilter.java; filter/CsrfFilter.java (tên filter trong web.xml là CheckoutCsrfFilter) |
| View | web/views/checkout/{invoice,summary,review,dashboard,report,vietqr}.jsp |
| Guest View | web/WEB-INF/views/guest/folio.jsp; web/assets/css/guest-folio.css |
| Charts | web/assets/js/revenue-charts.js — canvas nội bộ, không phụ thuộc Chart.js CDN |

Các interface FolioService, PendingOrdersException, DuplicateReviewException, ReviewExpiredException, processFinalSettlement và PaymentDao.save trong bản 1.0 không phải contract của code M5 hiện tại. Không dùng chúng làm tên API triển khai.

## 3. Dữ liệu và định danh

### 3.1. Phân biệt ID

- `booking_id`: booking tổng, dùng review và thanh toán UC07. Mã hiển thị GH-000014 không phải giá trị truyền trực tiếp vào roomBookingId.
- `room_booking_id`: lượt lưu trú/phòng, dùng hóa đơn và checkout.
- `folio_id`: ledger của một room_booking; constraint UQ_folio_room_booking.
- `gateway_ref`: attempt thanh toán; GH…R…X… cho VNPAY checkout; VQR…R…X… cho VietQR; BK… thuộc thanh toán booking.

Không mặc định booking_id bằng room_booking_id dù dữ liệu demo có thể tình cờ trùng.

### 3.2. Schema liên quan

| Bảng | Cột/constraint code sử dụng |
|---|---|
| folio | folio_id, room_booking_id, total_package_cost, total_extra_spa, total_extra_fb, total_minibar, total_laundry, deposit_paid, balance_due, folio_status, generated_at |
| folio_line_item | line_item_id, folio_id, charge_type, description, amount, charge_date, source_module |
| payment | payment_id, folio_id, payment_type, amount, payment_method, gateway_ref, payment_status, paid_at |
| review | review_id, guest_profile_id, booking_id, star_rating, review_text, submitted_at; UNIQUE booking_id; sao 1–5 |
| room_booking | booking_id, villa_id, status, assigned_villa_number, check_in_actual, check_out_actual |
| villa | front_desk_status, housekeeping_status |
| spa_session / extra_fb_order | Trạng thái dịch vụ theo room_booking_id để chặn checkout. |
| therapist_schedule / maintenance_report | Nguồn khả dụng cho báo cáo UC25. |
| audit_log / account_role / role | Audit cùng transaction nghiệp vụ cần audit, kiểm tra role bằng SQL. |

Đọc toàn bộ resort.sql: CREATE TABLE folio ban đầu có booking_paid; phần [S6] bổ sung deposit_paid và backfill từ booking_paid. Code M5 đọc/ghi deposit_paid; không chỉ chạy phần CREATE TABLE đầu file rồi kết luận schema đủ.

PaymentType Java nhận `Deposit`, `Final Settlement`, `Point of Use`, `Refund`. Phần [S7] mở CHECK để nhận cả tên cũ `Booking Payment` và đổi dữ liệu cũ sang `Deposit`. Enum Java không nhận Booking Payment; cần hoàn tất phần tương thích khi dựng database.

Tiền ledger dùng BigDecimal/DECIMAL(18,2); ngày giờ domain dùng java.time. Tỷ lệ báo cáo chuyển kết quả BigDecimal làm tròn sang double để hiển thị. JDBC legacy còn có Timestamp ở một số DAO; không khẳng định toàn project đã hoàn toàn tuân thủ convention.

## 4. UC21 — Folio và hóa đơn hợp nhất

### 4.1. Công thức ledger

FolioCalculator.calculate(folio, items, payments):

1. Open: cộng amount của line items theo source_module:
   - M2: Package; nếu có ít nhất một dòng M2 thì dùng tổng dòng M2, không cộng thêm snapshot lần nữa.
   - M3: Extra Spa.
   - M4: Extra F&B.
   - M6: charge_type chứa laundry (không phân biệt hoa thường) vào Laundry; còn lại vào Minibar.
2. Không có dòng M2: fallback folio.total_package_cost.
3. Finalized/Paid: dùng snapshot tổng từng loại đã lưu, vẫn trả về danh sách ledger để đối chiếu.
4. Chỉ payment Completed được trừ: cộng Deposit, Point of Use, Final Settlement; Refund trừ khỏi số đã trả.
5. TotalCharges = Package + Spa + F&B + Minibar + Laundry.
6. TotalPaid = tổng tiền Completed không phải Refund − tổng Refund Completed.
7. BalanceDue = TotalCharges − TotalPaid.

Ví dụ các số cùng đơn vị ledger: Package 500 + Spa 95 + F&B 20 − Deposit 500 = còn 115. Nếu món trong gói không có phí ngoài gói thì không tự cộng thêm.

depositPaid trong DTO là tổng payment Deposit Completed; PointOfUsePaid có trường riêng. Không lấy booking.deposit_paid kiểu BIT làm số tiền.

### 4.2. Đọc, kiểm tra và chốt

GET invoice giữ trạng thái folio hiện có. generateConsolidatedInvoice kiểm tra quyền checkout trong SQL, khóa booking/room/folio, tính summary, audit READ rồi commit. CheckoutDaoImpl.requireRole cho phép tài khoản đang hoạt động có role Receptionist hoặc Admin thực hiện nghiệp vụ này.

GET vẫn có thể trả breakdown khi còn dịch vụ chưa xong. Hành vi chặn nằm ở canCheckout, finalizeInvoice và validateSettlement, không phải ném PendingOrdersException khi vừa tải hóa đơn.

Điều kiện canCheckout:
- room_booking.status = Checked-In;
- Folio chưa Paid;
- không còn Spa Scheduled/Pending Payment;
- không còn extra_fb_order Pending Payment/Ordered/Preparing/Ready for Delivery.

Bữa trong gói daily_meal_order hiện không được hasPendingFbOrders truy vấn. Đơn ngoài gói Delivered/Cancelled không thuộc tập đang chặn.

POST action=finalize: kiểm tra lại readiness, không có Final Settlement Pending/Pending Reconciliation, Folio phải Open; lưu snapshot rồi chuyển Finalized.

POST action=adjust: line item phải thuộc folio, amount không âm và scale ≤ 2, folio chưa Paid, không có payment chờ. Sửa amount rồi mở lại Open để xác nhận lại. UI dùng giảm amount về 0 để loại tác động phí; không có action DELETE line item trong controller hiện tại.

## 5. UC22 — Thanh toán và checkout

### 5.1. Trạng thái

```mermaid
stateDiagram-v2
  [*] --> Open
  Open --> Finalized: Receptionist xác nhận hóa đơn
  Finalized --> Open: Điều chỉnh hoặc đối soát
  Finalized --> Paid: Thanh toán/xác nhận hợp lệ hoặc số dư 0
  Paid --> [*]
```

Khởi tạo payment Pending chưa giải phóng villa. Paid là kết quả hoàn tất checkout, không đồng nghĩa Finalized.

CheckoutServiceImpl.transaction dùng SERIALIZABLE, autoCommit=false, kiểm tra role Receptionist, commit hoặc rollback. CheckoutDao.lockRoom dùng UPDLOCK/HOLDLOCK trên booking/room_booking/folio.

validateSettlement kiểm tra:
- đủ readiness và invoice Finalized;
- folioId thuộc roomBookingId;
- amount khớp abs(balanceDue), scale ≤ 2;
- ledger tính động không thay đổi so với snapshot từng loại.

### 5.2. Hai phương thức đang có trên giao diện

| Giá trị form | Hành vi | DB payment_method |
|---|---|---|
| CREDIT_CARD | Credit Card / ATM (VNPAY), bỏ vnp_BankCode để cổng hiển thị phương thức được merchant bật | VNPay |
| BANK_TRANSFER_QR | startVietQrTransfer, render VietQR cá nhân | Bank Transfer |
| NO_PAYMENT_REQUIRED | Nhánh ẩn khi số dư đã đủ: completeZeroBalanceCheckout | Không tạo payment |

Form thanh toán và xác nhận VietQR gửi với target="_top" để chạy ngoài iframe workspace.

Service còn processFinalPaymentAndCheckout hỗ trợ giá trị Cash/Credit Card/Bank Transfer có xác nhận tại quầy, và ghi Refund nếu số dư âm. Đây là contract service được regression test; không coi là các lựa chọn UI đang mở. UI hiện không nối nhánh hoàn tiền âm đến method này; xem §12.

### 5.3. VNPay checkout

1. Chốt hóa đơn, yêu cầu số dư > 0 và chặn tạo lần thu mới nếu đã có Pending hoặc Pending Reconciliation.
2. Tạo reference GH{accountId}R{roomBookingId}X{uuid32} và ký HMAC-SHA512. Gateway ghép origin từ VNPAY_RETURN_URL với context của request và /payments/vnpay/return. Lưu Final Settlement/Pending trước redirect.
3. Với endpoint Sandbox chính thức, browser return của giao dịch GH yêu cầu cùng tài khoản lễ tân đã khởi tạo và quyền còn hợp lệ. Callback kiểm tra merchant, chữ ký, reference, phòng và số tiền bằng luồng xử lý dùng chung với IPN. Tham số vnp_* trùng bị từ chối. Giao dịch đã hoàn tất chuyển đến /checkout/summary. Khi Service trả được invoice chưa Paid, Servlet chuyển về hóa đơn. Nếu Service ném lỗi xác minh hoặc cấu hình, Servlet trả HTTP 400. Sai actor trả 403, lỗi xử lý khác trả 500.
4. Ngoài Sandbox, browser return chỉ hiển thị hướng dẫn. IPN xác thực chữ ký và xử lý giao dịch mà không cần session. vnp_Amount của gateway bằng số VND × 100.
5. Hai mã vnp_ResponseCode và vnp_TransactionStatus cùng 00 và folio còn đủ điều kiện thì ghi Completed và hoàn tất checkout trong một transaction. Mã thất bại chuyển Failed. ResponseCode 00 nhưng trạng thái chưa thành công, hoặc đã thu tiền nhưng điều kiện checkout thay đổi, chuyển Pending Reconciliation.
6. IPN lặp sau khi đã xử lý trả 02 và giữ nguyên payment/loyalty.

RspCode IPN gồm 00 đã xử lý, 01 reference không hợp lệ hoặc không tìm thấy, 02 đã xử lý trước đó, 04 sai số tiền, 97 sai chữ ký hoặc merchant, 99 lỗi xử lý hoặc tham số không hợp lệ.

Giao dịch BK thuộc M2. Browser return chuyển đến /booking/vnpay/return, IPN chuyển cho PaymentServiceImpl.handleVnpayCallback.

### 5.4. VietQR cá nhân

startVietQrTransfer tạo payment Bank Transfer/Pending, reference VQR{accountId}R{roomBookingId}X{uuid32}, rồi tạo URL ảnh img.vietqr.io. Đây là QR chuyển khoản vào tài khoản cấu hình bằng VIETQR_*. Lễ tân xác nhận thủ công sau đối chiếu thực nhận. Code hiện tại không tích hợp SePay.

Receptionist kiểm tra thực nhận và gửi reference + bankReference (6–160 ký tự theo regex của Service). confirmVietQrTransfer kiểm tra đúng room, attempt Pending, số dư chưa đổi và room còn checkout được; cập nhật payment Completed, complete và audit trong cùng transaction.

Quét QR có thể chuyển tiền thật. Hiển thị ảnh, bấm “đã chuyển” ở phía khách hoặc chỉ nhập một mã không chứng minh ngân hàng đã ghi có. Xác minh thực nhận là thao tác vận hành của Receptionist.

### 5.5. Số dư 0 và số dư âm

- Số dư 0: UI gửi NO_PAYMENT_REQUIRED; service yêu cầu Finalized và balance đúng 0; complete không tạo payment 0, không gọi gateway.
- Số dư âm: service processFinalPaymentAndCheckout ghi Refund dương bằng abs(balance); cần xác nhận giao dịch hoàn tại quầy. Nhánh UI/gateway hiện chưa hoàn chỉnh, không mô tả nó là luồng browser đã pass.
- Kiểm tra chống pending/late charge không hoàn toàn giống nhau giữa nhánh 0, VietQR và VNPAY; các ca biên được nêu trong TDD và §12.

### 5.6. Hoàn tất, đối soát và thông báo

complete cập nhật:
- folio Paid và balance_due=0;
- room_booking Checked-Out và check_out_actual;
- booking Checked-Out chỉ khi tất cả phòng đã Checked-Out;
- cộng loyalty nếu GH_LOYALTY_POINTS_PER_STAY > 0, một lần khi phòng cuối hoàn tất;
- villa front_desk_status=Vacant, housekeeping_status=Dirty;
- audit trong transaction.

Không có event bus/Domain Event Publisher trong flow này. Các “events” ở thiết kế cũ là mô tả nghiệp vụ, không phải hạ tầng đã triển khai.

POST action=reconcile dành cho Receptionist hoặc Admin. Service bắt buộc bankVerified, evidenceReference dài 6–160 ký tự và confirmedAmount hợp lệ. Mã ghi nhận cho phép chữ, số, khoảng trắng và các dấu . _ : / -. Đây là dữ liệu audit do lễ tân cung cấp sau khi kiểm tra kết quả. Hệ thống chưa có API xác minh chứng từ ngân hàng.

Service dùng findFinalPayment theo reference và payment_method. Reference bắt đầu VQR chọn Bank Transfer, các reference còn lại chọn VNPay. DAO chỉ lấy Final Settlement đúng phương thức và khóa dữ liệu trong transaction SERIALIZABLE. Service kiểm tra phòng, trạng thái Pending hoặc Pending Reconciliation và folio chưa Paid. RECEIVED yêu cầu confirmedAmount bằng amount attempt, NOT_RECEIVED yêu cầu bằng 0. updateFinalPaymentStatus chỉ cập nhật attempt còn Pending hoặc Pending Reconciliation. Ghi Completed hoặc Failed, chuyển folio Open và audit trong cùng transaction. Lần cập nhật sau khi attempt đã xử lý bị từ chối.

Khi chưa thu tiền, giao diện có mục Chưa thu tiền — cho phép thanh toán lại. Form gửi action=reconcile, outcome=NOT_RECEIVED, confirmedAmount=0, kèm reference, evidenceReference, bankVerified và csrfToken. Sau thành công, lễ tân kiểm tra số dư, chốt lại hóa đơn rồi tạo lần thu mới. Attempt cũ vẫn được giữ trong lịch sử.

Email notifyGuest là best effort sau commit ở các nhánh service có gọi; chỉ chạy khi có cấu hình public URL/SMTP. Không đảm bảo mọi nhánh (đặc biệt zero balance) gửi email, và không có durable outbox/retry worker.

### 5.7. Mở lại nhanh lần thử VNPay Sandbox chưa thanh toán

GET invoice đặt sandboxPaymentRetryEnabled từ VnpayGateway.isSandboxEndpoint(). Nút Mở lại thanh toán Sandbox xuất hiện khi endpoint là Sandbox, phương thức là VNPay và payment còn Pending. Lễ tân tích Tôi chưa thanh toán ở lần thử Sandbox trước rồi gửi POST action=retrySandbox. Form cần roomBookingId, gatewayReference, confirmedUnpaid=on và csrfToken. accountId lấy từ session.

CheckoutServiceImpl.retryUnpaidSandboxPayment kiểm tra lại endpoint Sandbox, checkbox và reference GH{accountId}R{roomBookingId}X{uuid32} ở server. Method tạo ReconcilePaymentRequest với NOT_RECEIVED, amount=0 và evidenceReference tự sinh dạng SANDBOX-DECLARED-UNPAID-{uuid}. bankVerified được đặt true nội bộ để đi qua bộ kiểm tra dùng chung. Audit này ghi khai báo chưa thanh toán trong môi trường thử nghiệm, không phải kết quả truy vấn ngân hàng.

Method gọi private reconcilePayment(request, true), dùng transaction/role/lock/DAO giống §5.6. Chỉ attempt Pending đúng phòng và folio chưa Paid được chuyển Failed và mở folio Open. Reference VQR, trạng thái Pending Reconciliation, attempt đã Completed/Failed và folio Paid đều bị chặn ở luồng mở lại nhanh. Ngoài Sandbox, Service từ chối trước khi đọc DB.

Sau POST, Controller redirect invoice và flash hướng dẫn chốt lại. Thao tác này xử lý attempt cũ, chưa tạo payment mới hay giải phóng villa. Lễ tân chốt lại hóa đơn và chọn thanh toán để nhận reference mới. Code chưa gọi API hủy giao dịch tại VNPay. Bấm Back hoặc hết thời gian chờ riêng lẻ vẫn giữ Pending.

## 6. Guest Folio và UC23

### 6.1. Guest Folio

GET /guest/folio[?roomBookingId=n] trả các folio thuộc booking do chính guest_profile.account_id sở hữu, SQL JOIN lọc ownership trước khi đọc ledger. Không tự cấp quyền cho mọi người ở cùng phòng.

GuestFolioServiceImpl dùng REPEATABLE_READ; audit READ mỗi folio cùng transaction; dùng chung FolioCalculator với invoice. Cho xem cả folio cũ nếu thuộc tài khoản và còn trong DB. Không có folio: empty state giải thích chờ check-in. Guest không được finalize, adjust hoặc checkout.

### 6.2. UC23 review

ReviewServiceImpl.submitReview(ReviewRequest):
- stars 1–5;
- text sau strip dài 10–5000 ký tự;
- lọc từ cấm theo GH_REVIEW_BLOCKED_WORDS (có danh sách mặc định trong code);
- role Guest và booking ownership kiểm tra lại bằng SQL, bỏ qua guestProfileId giả từ request;
- mọi room của booking đã Checked-Out và có check_out_actual; dùng MAX thời điểm checkout;
- không được trước checkout, hạn 30 ngày sau checkout; đúng mốc checkout+30 ngày còn được, sau mốc đó bị từ chối;
- SERIALIZABLE, kiểm tra tồn tại và UNIQUE review.booking_id chống gửi lại;
- audit CREATE và insert review cùng transaction.

GET review có thể đọc review đã có. Điều kiện POST được kiểm tra lại trong Service. ReviewServiceImpl lưu review mới. Điểm trung bình và số lượt đánh giá trên dashboard được AnalyticsDaoImpl tính trực tiếp bằng AVG/COUNT theo review.submitted_at trong khoảng ngày đã chọn.

## 7. UC24 và UC25

### 7.1. UC24 doanh thu

Admin chọn start/end (ISO yyyy-MM-dd), cuối ngày end được tính vào bằng điều kiện SQL < end+1 ngày. Mặc định đầu năm đến hôm nay; không nhận khoảng đảo hoặc dài quá 5 năm.

AnalyticsDaoImpl.findRevenue:
- chỉ folio Paid;
- lọc theo room_booking.check_out_actual, không theo ngày dự kiến booking;
- cộng snapshot Package/Spa/F&B/Minibar/Laundry; TotalRevenue là tổng năm nhóm;
- chuỗi doanh thu theo tháng lấy tổng snapshot của folio Paid;
- nhóm phương thức lấy payment Completed thuộc folio Paid trong kỳ checkout, Refund trừ khỏi tổng tiền đã nhận;
- bảng chi tiết lấy folio_line_item hiện tại, nên có thể lệch snapshot nếu dữ liệu bị sửa ngoài luồng sau khi folio Paid;
- nếu thiếu line M2 thì có dòng Package snapshot để hiển thị chi tiết;
- view render biểu đồ tròn/cột bằng revenue-charts.js và có empty state.

AnalyticsServiceImpl kiểm tra Admin trong SQL, audit READ folio trong transaction REPEATABLE_READ. Tham số category=M2/M3/M4/M6 chỉ lọc danh sách entries ở Controller, giữ các tổng doanh thu, chuỗi tháng và thống kê phương thức trên toàn khoảng ngày.

### 7.2. UC25 công suất Villa

Kỳ tháng là [ngày đầu tháng, ngày đầu tháng sau). DAO liệt kê từng villa-night; một đêm chỉ tính tối đa một lần/villa dù có nhiều bản ghi chồng lấn.

- Chỉ room_booking Checked-In/Checked-Out.
- Bắt đầu theo ngày check_in_actual; thiếu thì fallback booking.check_in_date.
- Kết thúc theo ngày check_out_actual; nếu đang Checked-In và chưa checkout dùng SYSDATETIME(); nhánh còn lại fallback booking.check_out_date.
- Ngày bắt đầu tính vào, ngày kết thúc không tính.
- Loại villa-night có maintenance_report impact_level=OOO giao với ngày đó khỏi mẫu số và tử số; OOS không được loại theo điều kiện này.
- Riêng villa: occupied / available × 100.
- Toàn resort: tổng occupied / tổng available × 100, không lấy trung bình cộng phần trăm từng villa.
- available ≤ 0 trả 0; làm tròn 2 chữ số HALF_UP.

Ví dụ check-in và checkout cùng ngày = 0 đêm. Ba đêm trong tháng 30 đêm khả dụng = 10.00%. Không cần chờ qua ngày ngoài đời để demo: dùng fixture lịch sử riêng.

### 7.3. UC25 hiệu suất Therapist và Excel

Tử số: tổng DATEDIFF(minute,start_time,end_time) của spa_session Completed theo session_date trong tháng. Đây là thời lượng lịch ca, không phải completed_at − giờ bắt đầu; hoàn tất sớm trong demo vẫn tính thời lượng lịch.

Mẫu số: tổng phút therapist_schedule is_available=1, work_date trong tháng. Chỉ account có role Spa Therapist. Aggregate ca và lịch riêng để tránh nhân bản khi JOIN. 360 phút / 480 phút = 75.00%. Không có lịch khả dụng trả 0.

GET HTML báo cáo luôn ở cùng trang; bấm Xem báo cáo cập nhật bảng, timestamp và anchor #report-results. Khi lỗi, JSP hiển thị errorMessage; không giả hiển thị số 0 như báo cáo thành công. Đây không phải nút tải Excel.

GET format=xlsx trả MIME OOXML và attachment:
`Occupancy_Utilization_Report_YYYY_MM.xlsx`.

ReportWorkbook dùng ZipOutputStream/XML, không dùng Apache POI. Ba sheet:
1. Summary.
2. Villa Occupancy.
3. Therapist Utilization.

Ô số là numeric, tên và text là inlineStr/XML escaped (kể cả chuỗi bắt đầu =); không tạo công thức từ dữ liệu người dùng. Xuất lại truy vấn dữ liệu theo tháng, không đóng băng cùng snapshot với lần xem HTML trước đó.

## 8. Contract Service thực tế

| Interface | Method chính |
|---|---|
| CheckoutService | generateConsolidatedInvoice(int roomBookingId,int accountId) → FolioSummaryResponse |
| CheckoutService | finalizeInvoice(int,int); adjustLineItem(int,int,BigDecimal,int) |
| CheckoutService | processFinalPaymentAndCheckout(PaymentRequest,int) → boolean |
| CheckoutService | completeZeroBalanceCheckout(int,int) |
| CheckoutService | startVnpayPayment(PaymentRequest,int,String[,String bankCode]) → String |
| CheckoutService | startVietQrTransfer(PaymentRequest,int) → VietQrTransferResponse |
| CheckoutService | confirmVietQrTransfer(int,String,String,int) → boolean |
| CheckoutService | retryUnpaidSandboxPayment(int roomBookingId,String reference,int accountId,boolean confirmedUnpaid) → void |
| CheckoutService | reconcilePayment(ReconcilePaymentRequest); handleVnpayNotification(Map<String,String>) → String |
| CheckoutService | handleVnpaySandboxReturn(Map<String,String>,int accountId) → FolioSummaryResponse |
| GuestFolioService | getFolios(int accountId,Integer roomBookingId) → List<FolioSummaryResponse> |
| ReviewService | submitReview(ReviewRequest) → boolean; getReviewByBookingId(int,int) → ReviewResponse |
| AnalyticsService | getRevenueDashboardData(int,LocalDate,LocalDate) → RevenueDashboardResponse |
| AnalyticsService | getMonthlyOccupancyAndUtilizationReport(int year,int month,int accountId) → OccupancyReportResponse |
| AnalyticsService | exportReportToXlsx(OccupancyReportResponse) → byte[] |

Đọc khai báo interface trong source khi cần throws/constructor overload đầy đủ. DAO chỉ dùng PreparedStatement; transactions do Service quản lý trong những flow đã mô tả, không tạo connection ở Controller.

## 9. HTTP endpoints và quyền

URL dưới đây tương đối với context deployment (mặc định /TheGrandHaven theo context.xml); JSP không phải URL public để gọi trực tiếp.

| Method / URL | Params chính | Role / kết quả |
|---|---|---|
| GET /checkout/invoice | roomBookingId tùy chọn | Receptionist hoặc Admin; không ID thì hiện form tra cứu |
| GET /reception/checkout/invoice hoặc /checkout | Như trên | Alias cùng auth/behavior |
| POST /checkout/invoice | csrfToken, roomBookingId, action=finalize | Receptionist hoặc Admin, POST/Redirect/GET |
| POST /checkout/invoice | action=adjust, lineItemId, adjustedAmount | Receptionist hoặc Admin, sửa phí và mở Open |
| POST /checkout/invoice | csrfToken, roomBookingId, action=retrySandbox, gatewayReference, confirmedUnpaid=on | Receptionist hoặc Admin, chỉ mở lại attempt VNPay Sandbox Pending |
| POST /checkout/invoice | action=reconcile, gatewayReference, outcome, evidenceReference, confirmedAmount, bankVerified=on | Receptionist hoặc Admin, đối soát có chứng từ |
| POST /checkout/payment | csrfToken, roomBookingId, folioId, amount, paymentMethod | Receptionist hoặc Admin; card redirect, QR forward hoặc zero balance redirect summary |
| POST /reception/checkout/process hoặc /checkout/process | Như payment | Alias |
| POST /checkout/vietqr/confirm | csrfToken, roomBookingId, reference, bankReference | Receptionist hoặc Admin; xác nhận ngân hàng và redirect summary |
| GET /checkout/summary hoặc /reception/checkout/summary | roomBookingId | Receptionist hoặc Admin; chưa Paid thì quay về invoice |
| GET /guest/folio | roomBookingId tùy chọn | Guest; chỉ owner |
| GET/POST /guest/reviews/new, /guest/reviews/submit hoặc /checkout/review | bookingId; POST thêm starRating, reviewText, csrfToken | Guest; chỉ owner; các alias cùng Servlet, không có REST API riêng |
| GET /admin/revenue-dashboard | start, end | Admin |
| GET /admin/analytics/revenue hoặc /checkout/dashboard | start, end | Alias cùng role Admin |
| GET /admin/report | year, month | Admin; HTML |
| GET /admin/export-report hoặc /checkout/report | year, month; format=xlsx để tải | Admin |
| GET /admin/reports/export-monthly | year, month | Admin; luôn xuất xlsx |
| GET /payments/vnpay/return | vnp_* | Sandbox GH xác nhận bằng chữ ký và phiên lễ tân khởi tạo; ngoài Sandbox chỉ hiển thị thông báo; BK chuyển sang luồng booking |
| GET /payments/vnpay/ipn | vnp_* mỗi key đúng một value | Không yêu cầu session; xác thực chữ ký trong Service |

AuthFilter dùng accountId Integer và role String trong session; login thiếu chuyển /auth/login, role sai 403, trực tiếp /views/checkout/* bị 404. CheckoutAuthFilter cho Admin kế thừa các route thao tác staff của M5, còn route Guest vẫn đòi role Guest và ownership. CheckoutDaoImpl.requireRole cũng cho Admin thực hiện yêu cầu quyền Receptionist ở SQL. CsrfFilter tạo token session checkoutCsrf, yêu cầu field csrfToken cho POST checkout/review. VNPAY IPN dùng chữ ký thay CSRF, không ép session của Receptionist.

Controller lỗi nghiệp vụ phần lớn trả flash/forward với message, không có REST JSON ErrorResponse chung hoặc HTTP 409 thống nhất. UC24/UC25 có HTTP 400 cho tham số sai, 403 cho security failure, 500 khi không tải được báo cáo. Không lập bảng ERR_M5_* như thể các mã đó có trong code.

## 10. Cấu hình và môi trường

| Setting | Hiện trạng |
|---|---|
| GH_DB_URL / GH_DB_USER / GH_DB_PASSWORD | DbContext; không chép password local vào tài liệu/repo. |
| VNPAY_TMN_CODE / VNPAY_HASH_SECRET | Bắt buộc tạo/verify URL checkout. Không dùng credential thật trong test. |
| VNPAY_PAYMENT_URL | Mặc định https://sandbox.vnpayment.vn/paymentv2/vpcpay.html; phải HTTPS. |
| VNPAY_RETURN_URL | Bắt buộc. Ví dụ http://localhost:8080/TheGrandHaven/payments/vnpay/return. Luồng tạo URL từ request dùng origin đã cấu hình và context đang chạy. |
| VNPAY IPN URL | Endpoint /payments/vnpay/ipn phải truy cập được từ hệ thống VNPAY; localhost không nhận được server-to-server IPN từ Internet. Code không đọc biến VNPAY_IPN_URL. |
| VIETQR_BANK_CODE | Mã nhận [A-Za-z0-9]{2,20}. |
| VIETQR_ACCOUNT_NUMBER | 6–30 chữ số, giữ số 0 đầu, không khoảng trắng. |
| VIETQR_ACCOUNT_NAME | Tên chủ tài khoản; validate theo regex trong VietQrGateway. |
| GH_LOYALTY_POINTS_PER_STAY | Mặc định 0, số nguyên 0–1000000; lỗi cấu hình thì fail sớm. |
| GH_REVIEW_BLOCKED_WORDS | Danh sách từ cấm cách nhau dấu phẩy; có fallback trong ReviewServiceImpl. |
| GH_PUBLIC_BASE_URL / SMTP_USERNAME | Điều kiện kích hoạt email thông báo sau checkout; các setting mail còn lại theo EmailUtil. |
| GH_SPA_DEMO_MODE=true | M3 cho ghi outcome trước giờ bắt đầu của ca trong hôm nay; JVM property gh.spa.demoMode có ưu tiên cao hơn. Mặc định tắt; không thay cutoff F&B. |

Build tham chiếu: JDK 17, NetBeans Ant web project, Jakarta Servlet trên Tomcat 10.1, SQL Server. Context path không được hard-code vào link JSP; dùng request.contextPath. Thay biến môi trường cần khởi động lại process Tomcat/IDE đang giữ môi trường cũ.

Không chạy lại toàn bộ resort.sql trên dữ liệu cần giữ: file dựng schema có thể DROP/reset dữ liệu. Các phần [S6]/[S7] là tham chiếu tương thích; không tự suy ra đã có migration production được phê duyệt.

## 11. Luồng demo UC21–UC25

1. Guest tạo booking; Receptionist hoàn tất check-in; ghi riêng booking_id và room_booking_id.
2. Guest xem Folio; đặt Spa ngoài gói Charge to room và F&B À-la-carte extras. Bữa trong gói không tự tạo phí thêm.
3. Therapist đúng ca → Completed. Chef: Ordered → Preparing → Ready for Delivery; F&B Staff → Delivered.
4. Receptionist GET invoice bằng roomBookingId; kiểm tra các khoản; POST finalize.
5. Với số dư > 0, chọn Credit Card / ATM (VNPAY) và dùng dữ liệu Sandbox. Trở về cùng phiên lễ tân để kiểm tra Summary. Có thể trình diễn màn VietQR riêng và chỉ xác nhận sau khi đối chiếu thực nhận. Với số dư 0, dùng Hoàn tất trả phòng — đã thanh toán đủ.
6. Nếu bỏ dở VNPay Sandbox chưa thanh toán và attempt còn Pending, dùng Mở lại thanh toán Sandbox, chốt lại invoice rồi tạo lần mới. Với VQR hoặc Pending Reconciliation, dùng đối soát theo §5.6.
7. Xem summary/Paid, room Checked-Out, villa Vacant/Dirty.
8. Guest owner POST review bằng bookingId.
9. Admin chọn ngày checkout thực tế trong Revenue Dashboard; sang /admin/report chọn tháng/năm và xuất xlsx.
10. Để có công suất > 0 dùng fixture lịch sử qua đêm riêng. Không thay ngày checkout của booking thật để làm đẹp demo.

F&B meals chốt mặc định trước giờ phục vụ 120 phút (07:00/12:00/18:30); À-la-carte chỉ cho giờ phục vụ chưa qua, ngày trong active stay. GH_SPA_DEMO_MODE không bỏ khóa này. Đây là phụ thuộc M4, không phải M5 mất dữ liệu.

## 12. Giới hạn và chênh lệch cần review

Các mục này là kết quả đối chiếu source, không phải tính năng đã hoàn tất:

| Mục | Bằng chứng / tác động |
|---|---|
| Đơn vị và độ chính xác | Giá booking, Guest Folio, invoice và doanh thu hiện dùng VND. Ledger giữ DECIMAL(18,2). VietQR yêu cầu số VND nguyên dương, nên cần kiểm tra dữ liệu cũ có phần lẻ trước khi dùng QR. |
| Refund UI | Method service có refund, nhưng ProcessPaymentServlet chỉ nối card/QR/zero; card/QR từ chối balance ≤ 0. Nút hiển thị hoàn tiền trong JSP chưa làm thành flow browser hoàn chỉnh. |
| Gateway và retry | Có thao tác mở lại nhanh thủ công cho VNPay Sandbox Pending sau khai báo chưa thanh toán. Pending Reconciliation và VietQR dùng đối soát có ghi nhận. Chưa có worker tự hết hạn, tự hủy tại gateway hoặc tự retry attempt. |
| Guest đi cùng | Guest Folio và Review truy ownership qua người đặt, không tự chia sẻ theo room_booking_member. |
| Dashboard chi tiết | category chỉ lọc entries. Tổng doanh thu dùng snapshot Paid, bảng chi tiết dùng ledger hiện tại. Cần đối chiếu hai nguồn nếu dữ liệu được sửa trực tiếp ngoài luồng. |
| Guest Folio coverage | Hiện regression có auth route; chưa có suite chuyên sâu SQL kiểm tra mọi trường hợp ownership/read-only ledger của GuestFolioServiceImpl. |
| Zero balance / VietQR guards | completeZeroBalanceCheckout không gọi lockRoom, requireNoGatewayPayment hoặc so live snapshot như validateSettlement. confirmVietQrTransfer không gọi lại toàn bộ validateSettlement/finalized guard. Cần ca concurrency/late-charge riêng; không khẳng định mọi nhánh đồng mức bảo vệ. |
| Bàn giao M6 | Code M5 đã đổi hai trạng thái villa; chưa thấy insert cleaning_task trong complete. |
| Audit/report | UC24 audit trong transaction; UC25 đọc report bằng connection thường, không thấy audit READ/export và transaction snapshot chung. Không tuyên bố mọi truy vấn báo cáo có audit. |
| Quy tắc review 30 ngày | Có trong code và bản thiết kế M5 trước; không gán nhầm thành BR-10 của Business_Rules.md hiện tại. |
| Dữ liệu vận hành | Ca Completed nhưng không có therapist_schedule khả dụng trả 0%; check-in/out cùng ngày trả 0 đêm. Hoàn tất sớm trong demo không đổi thời lượng ca định sẵn. |
| SLA/compliance | Chưa có load test, SLA đo được hay chứng nhận PCI-DSS/USALI trong đợt này. Hai tài liệu là mô tả và kế hoạch kiểm thử, không phải chứng nhận. |

Các test fake pass không chứng minh gateway thật, giao diện, hiệu năng, race condition hoặc hệ thống ngân hàng đã pass E2E. Không sửa code, SQL hay requirement spec trong lần đồng bộ tài liệu này.

## 13. Xác minh, vận hành và rollback

Bằng chứng ngày 2026-11-06:

- JDK 17 biên dịch source Java và sáu lớp test Module 5.
- CheckoutRegressionTest đạt 47/47 kiểm tra với fake DAO/connection. AnalyticsControllerTest đạt suite proxy servlet. VnpayReturnUrlTest đạt 9/9 kiểm tra.
- VnpaySandboxModeTest đạt ba kịch bản gồm Sandbox chính thức, endpoint ngoài Sandbox và hostname giả mạo.
- SQL integration, Playwright, gateway E2E, chuyển khoản VietQR và SMTP chưa chạy lại trong đợt đồng bộ này.

Kiểm tra ban đầu ngày 2026-11-08, trước khi bổ sung retry:

- CheckoutRegressionTest đạt 47/47, AnalyticsControllerTest đạt, VnpayReturnUrlTest đạt 9/9 và ba kịch bản VnpaySandboxModeTest đều đạt.
- javac 17.0.10 sinh được lớp để chạy các suite trên nhưng phát thông báo AccessDeniedException khi đóng JAR ở bước cleanup. Exit code bằng 0. Lần chạy này được ghi nhận có chẩn đoán môi trường, cần xem log cùng exit code khi đánh giá build.
- Đã kiểm tra cấu trúc các khối sequence Mermaid, code fence và đường dẫn tài liệu nội bộ. Chưa render sơ đồ bằng Mermaid renderer.
- SQL integration, browser E2E, gateway và SMTP chưa chạy lại.

Bằng chứng sau khi bổ sung retry trong cùng ngày 2026-11-08:

- Biên dịch source Java và sáu lớp test Module 5 bằng JDK 17 thành công với thư viện Tomcat có quyền truy cập.
- CheckoutRegressionTest đạt 54/54. Bảy kiểm tra thêm bao phủ mở lại nhanh Sandbox, form Controller, lần thu mới VNPay, đối soát VietQR và các trường hợp bị từ chối.
- AnalyticsControllerTest đạt, VnpayReturnUrlTest đạt 9/9 và ba kịch bản VnpaySandboxModeTest đạt. Hai kịch bản ngoài Sandbox kiểm tra cả browser settlement và mở lại nhanh đều bị chặn.
- SQL integration và E2E với browser/gateway thật chưa chạy lại. Kết quả fake không chứng minh trạng thái tài khoản ngân hàng.

Với VNPay Sandbox Pending chưa thanh toán, dùng retrySandbox theo §5.7. Với giao dịch cần đối soát hoặc VietQR cá nhân, đối chiếu ngân hàng và lưu reconcile theo §5.6.

Rollback triển khai: giữ bản artifact/code và backup DB trước thay đổi; rollback application theo phiên bản tương thích schema. Không DROP payment/review/folio để rollback. Không có file M5-MIG-001_proposed.sql hay rollback_M5-MIG-001.sql trong cặp tài liệu hiện tại, vì vậy không hướng dẫn chạy các file không tồn tại.

Checklist review:
- [ ] Nhóm kiểm tra tiền tệ và luồng hoàn tiền.
- [ ] Kiểm tra cả schema gốc và phần tương thích trước deploy.
- [ ] E2E sandbox/IPN trên endpoint thật có thể truy cập.
- [ ] Kiểm thử ownership Guest Folio, QR và zero-balance concurrency.
- [ ] Đối chiếu XLSX bằng Excel, công suất thực tế, OOO và lịch Therapist.
- [ ] Chốt review/sign-off bằng người phụ trách; không tự đánh dấu Approved.

## 14. Sequence Diagram đối chiếu triển khai

Các sơ đồ mô tả lời gọi hiện có trong project TheGrandHeaven tại ngày 2026-11-08. Lifeline DAO nhóm các DAO cùng tham gia một nghiệp vụ để giữ sơ đồ dễ đọc. Actor Receptionist trong luồng checkout cũng có thể là Admin được cấp quyền kế thừa theo Filter và DAO. Service gọi interface và chạy implementation tương ứng. AuthFilter kiểm tra session/role, CsrfFilter kiểm tra token cho POST có bảo vệ trước khi Servlet xử lý. URL tương đối với context deployment.

| Sơ đồ | Luồng | Điểm đối chiếu trong source |
|---|---|---|
| 14.1 | UC21 tra cứu và chốt hóa đơn | GenerateInvoiceServlet, generateConsolidatedInvoice, finalizeInvoice |
| 14.2 | UC22 Credit Card / ATM, return Sandbox và IPN | ProcessPaymentServlet, VnpayReturnServlet, VnpayNotificationServlet |
| 14.3 | UC22 VietQR và số dư bằng 0 | startVietQrTransfer, confirmVietQrTransfer, completeZeroBalanceCheckout |
| 14.4 | UC22 cập nhật folio, booking và villa | CheckoutServiceImpl.complete |
| 14.5 | Guest xem Folio | GuestFolioServlet, GuestFolioServiceImpl |
| 14.6 | UC23 gửi đánh giá | SubmitReviewServlet, ReviewServiceImpl |
| 14.7 | UC24 doanh thu | RevenueDashboardServlet, AnalyticsServiceImpl |
| 14.8 | UC25 HTML và XLSX | ExportReportServlet, ReportWorkbook |
| 14.9 | UC22 đối soát VNPay/VietQR có ghi nhận | GenerateInvoiceServlet, reconcilePayment, findFinalPayment |
| 14.10 | UC22 mở lại nhanh VNPay Sandbox Pending | retryUnpaidSandboxPayment, reconcilePayment(request, true) |

Tên phương thức trong sơ đồ bám source. Các mũi tên mô tả nhiều thao tác DAO được gộp trên một dòng. Phần alt/else thể hiện các nhánh thay thế và không ngụ ý chạy tuần tự mọi nhánh.



### 14.1. UC21 — Tra cứu và chốt hóa đơn

Nguồn gồm GenerateInvoiceServlet, CheckoutServiceImpl.generateConsolidatedInvoice/finalizeInvoice, FolioCalculator và các DAO checkout.

```mermaid
sequenceDiagram
    actor R as Receptionist
    participant C as GenerateInvoiceServlet
    participant S as CheckoutServiceImpl
    participant D as Checkout/Folio/Booking/LineItem/Payment DAO
    participant A as AuditLogDao
    R->>C: GET /checkout/invoice?roomBookingId=n
    C->>S: generateConsolidatedInvoice(n, accountId)
    Note over S,D: SERIALIZABLE transaction, requireRole Receptionist
    S->>D: lockRoom(), đọc phòng, booking, folio, lines, payments
    S->>S: FolioCalculator.calculate()
    S->>D: hasPendingSpaOrders(), hasPendingFbOrders()
    S->>A: insert READ folio
    S->>S: commit
    S-->>C: FolioSummaryResponse
    C-->>R: invoice.jsp với số dư và trạng thái dịch vụ
    R->>C: POST action=finalize, roomBookingId, csrfToken
    C->>S: finalizeInvoice(n, accountId)
    S->>D: requireRole(), lockRoom(), đọc lại ledger
    S->>S: requireReady()
    S->>D: requireNoGatewayPayment(), đọc trạng thái folio
    alt Đang Checked-In, dịch vụ xong, folio Open, không attempt chờ
        S->>D: update snapshot và Folio Finalized
        S->>A: insert UPDATE folio
        S->>S: commit
    else Không đủ điều kiện hoặc lỗi SQL
        S->>S: rollback, ném exception
    end
    S-->>C: Kết quả hoặc lỗi
    C-->>R: Redirect về invoice và flash message
```

### 14.2. UC22 — VNPay và callback

Nguồn gồm ProcessPaymentServlet, VnpayReturnServlet, VnpayNotificationServlet, VnpayGateway và CheckoutServiceImpl. Khối xử lý callback cuối sơ đồ thuộc handleVnpayNotification và được dùng chung cho return Sandbox và IPN. Với return Sandbox, mã RspCode là kết quả nội bộ trước khi Service trả FolioSummaryResponse cho Servlet.

```mermaid
sequenceDiagram
    actor R as Receptionist browser
    participant P as ProcessPaymentServlet
    participant S as CheckoutServiceImpl
    participant D as Checkout/Payment DAO
    participant G as VnpayGateway
    participant V as VNPay
    participant C as Return hoặc Notification Servlet
    R->>P: POST paymentMethod=CREDIT_CARD, DTO, csrfToken
    P->>S: startVnpayPayment(DTO, roomId, IP, bankCode rỗng)
    S->>D: requireRole(), lockRoom(), validateSettlement và chặn attempt chờ
    S->>G: createPaymentUrl với context runtime
    G-->>S: URL có HMAC và return URL đúng context
    S->>D: insert Final Settlement/Pending, audit
    S->>S: commit
    S-->>P: payment URL
    P-->>R: Redirect ngoài iframe
    R->>V: Mở cổng và thao tác thanh toán
    alt Browser return cho GH trên Sandbox
        V-->>R: Redirect với tham số vnp_*
        R->>C: GET /payments/vnpay/return
        C->>S: handleVnpaySandboxReturn(params, sessionAccountId)
        S->>G: isSandboxEndpoint(), verify(params)
        S->>S: Parse reference GH và so accountId
        S->>S: generateConsolidatedInvoice(roomId, accountId) kiểm tra quyền
        S->>S: handleVnpayNotification(params)
    else IPN server-to-server
        V->>C: GET /payments/vnpay/ipn với chữ ký
        C->>S: handleVnpayNotification(params)
    end
    S->>G: verify(params)
    alt Chữ ký và định dạng reference hợp lệ
        Note over S,D: SERIALIZABLE transaction cho xử lý notification
        S->>D: lockRoom(), findGatewayPayment()
        alt Sai phòng hoặc amount
            S->>S: rollback
            S-->>C: RspCode 01 hoặc 04
        else Đúng phòng và amount
        alt Attempt đã xử lý
            S-->>C: RspCode 02, giữ nguyên dữ liệu
        else Gateway thành công và validateSettlement còn hợp lệ
            S->>D: updateGatewayPayment Completed
            S->>S: complete(), audit payment, commit
            S->>S: notifyGuest() sau commit
            S-->>C: RspCode 00
        else Thất bại hoặc cần đối soát
            S->>D: Ghi Failed hoặc Pending Reconciliation
            S->>S: commit, giữ phòng đang lưu trú
            S-->>C: RspCode 00
        end
        end
    else Chữ ký hoặc reference không hợp lệ
        S-->>C: RspCode 97 hoặc 01
    end
    opt Browser return Sandbox đã xử lý xong
        S->>S: generateConsolidatedInvoice(roomId, accountId)
        S-->>C: FolioSummaryResponse mới
        C-->>R: Paid tới summary, invoice chưa Paid tới trang invoice
    end
    Note over C,V: IPN nhận JSON RspCode. Ngoài Sandbox, browser return chỉ hiển thị hướng dẫn.
    Note over C,S: Return thiếu session chuyển login, tham số trùng trả 400, sai actor trả 403
    Note over S,D: Lỗi SQL hoặc runtime trong transaction gây rollback
```

### 14.3. UC22 — VietQR xác nhận thủ công và số dư 0

Nguồn gồm ProcessPaymentServlet, ConfirmVietQrTransferServlet và CheckoutServiceImpl tại endpoint /checkout/vietqr/confirm.

```mermaid
sequenceDiagram
    actor R as Receptionist
    participant C as Payment và QR confirmation Servlet
    participant S as CheckoutServiceImpl
    participant D as Checkout/Payment DAO
    participant Q as VietQrGateway
    alt Chọn BANK_TRANSFER_QR với số dư dương
        R->>C: POST /checkout/payment và csrfToken
        C->>S: startVietQrTransfer(DTO, roomBookingId)
        S->>D: requireRole Receptionist, validateSettlement và requireNoGatewayPayment
        S->>D: insert Bank Transfer/Pending và audit
        S->>Q: create(reference, amount)
        Q-->>S: VietQrTransferResponse chứa URL ảnh
        S->>S: commit
        S-->>C: Transfer DTO
        C-->>R: Forward vietqr.jsp
        Note over R: Đối chiếu giao dịch thực nhận qua ngân hàng
        R->>C: POST /checkout/vietqr/confirm, reference, bankReference, csrfToken
        C->>S: confirmVietQrTransfer(roomId, reference, bankReference, actor)
        S->>D: requireRole, lockRoom, tìm đúng Pending và phòng
        S->>S: Kiểm tra số dư và canCheckout
        alt Hợp lệ
            S->>D: Completed, complete() và audit
            S->>S: commit, notifyGuest() sau commit
            S-->>C: true
            C-->>R: Redirect summary
        else Sai reference, số dư đổi hoặc đã xử lý
            S->>S: rollback và trả lỗi
            S-->>C: Exception
            C-->>R: Redirect invoice kèm checkoutError
        end
    else Chọn NO_PAYMENT_REQUIRED
        R->>C: POST /checkout/payment và csrfToken
        C->>S: completeZeroBalanceCheckout(roomId, actor)
        S->>D: requireRole và đọc summary
        S->>S: requireReady, Finalized và balance bằng 0
        S->>S: complete() và commit
        S-->>C: Hoàn tất
        C-->>R: Redirect summary
    end
    Note over S,D: Nhánh số dư 0 không tạo payment mới. Guard từng nhánh xem mục 12.
```

### 14.4. UC22 — Cập nhật sau thanh toán

Đây là hàm private complete() dùng chung trong transaction của từng nhánh checkout thành công. Nguồn gồm CheckoutServiceImpl và VillaDaoImpl.

```mermaid
sequenceDiagram
    participant S as CheckoutServiceImpl
    participant F as FolioDao
    participant R as RoomBookingDao
    participant C as CheckoutDao
    participant V as VillaDao
    participant A as AuditLogDao
    S->>R: findById(roomBookingId)
    S->>F: findByRoomBookingId(), update Paid và balance 0
    S->>R: updateStatus Checked-Out, updateCheckOutActual
    S->>C: finishBooking(bookingId)
    opt Phòng cuối trả xong và điểm cấu hình lớn hơn 0
        S->>C: awardLoyalty()
        S->>A: Audit cộng điểm
    end
    S->>V: updateStatusForCheckout(villaId)
    Note over V: front_desk_status Vacant, housekeeping_status Dirty
    S->>A: Audit folio, room_booking, booking và villa
    Note over S,A: Caller commit khi toàn bộ thành công, rollback nếu phát sinh exception
```

### 14.5. Guest Folio — Đọc chi phí của người đặt

Nguồn gồm GuestFolioServlet, GuestFolioServiceImpl và GuestFolioDaoImpl.

```mermaid
sequenceDiagram
    actor G as Guest
    participant C as GuestFolioServlet
    participant S as GuestFolioServiceImpl
    participant D as GuestFolio và ledger DAO
    participant A as AuditLogDao
    G->>C: GET /guest/folio với roomBookingId tùy chọn
    C->>S: getFolios(accountId, roomBookingId)
    Note over S,D: Bắt đầu REPEATABLE_READ transaction
    S->>D: requireRole Guest, findOwnedRoomIds(accountId)
    alt ID yêu cầu không thuộc người đặt
        S->>S: rollback và ném SecurityException
        C-->>G: HTTP 403
    else Phòng thuộc người đặt hoặc không lọc ID
        loop Mỗi phòng sở hữu được chọn
            S->>D: Đọc room, booking, folio, lines và payments
            S->>S: FolioCalculator.calculate()
            S->>A: Audit READ folio
        end
        S->>S: commit
        S-->>C: List FolioSummaryResponse
        C-->>G: WEB-INF/views/guest/folio.jsp hoặc empty state
    end
```

### 14.6. UC23 — Gửi đánh giá sau checkout

Nguồn gồm SubmitReviewServlet, ReviewServiceImpl và ReviewDaoImpl.

```mermaid
sequenceDiagram
    actor G as Guest
    participant C as SubmitReviewServlet
    participant S as ReviewServiceImpl
    participant D as CheckoutDao
    participant R as ReviewDao
    participant A as AuditLogDao
    G->>C: POST review, bookingId và csrfToken
    C->>S: submitReview(ReviewRequest với session accountId)
    S->>S: validateContent sao 1-5 và nội dung 10-5000 ký tự
    Note over S,D: Bắt đầu SERIALIZABLE transaction
    S->>D: requireRole Guest, findGuestProfile theo owner
    S->>D: findCheckoutTime(bookingId)
    S->>S: Kiểm tra đã trả hết phòng và trong 30 ngày
    S->>R: existsByBookingId()
    alt Đủ điều kiện và chưa đánh giá
        S->>R: insert(review)
        S->>A: Audit CREATE review
        S->>S: commit
        S-->>C: true
        C-->>G: Redirect trang review của booking
    else Không đủ điều kiện hoặc lỗi DB
        S->>S: rollback khi transaction đã mở
        S-->>C: Exception
        C-->>G: HTTP 403 nếu sai quyền, review.jsp nếu lỗi nội dung hoặc nghiệp vụ
    end
```

### 14.7. UC24 — Revenue Dashboard

Nguồn gồm RevenueDashboardServlet, AnalyticsServiceImpl.getRevenueDashboardData và AnalyticsDaoImpl.

```mermaid
sequenceDiagram
    actor M as Admin
    participant C as RevenueDashboardServlet
    participant S as AnalyticsServiceImpl
    participant D as CheckoutDao và AnalyticsDao
    participant A as AuditLogDao
    M->>C: GET /admin/revenue-dashboard?start=...&end=...
    C->>S: getRevenueDashboardData(accountId, start, end)
    S->>S: Validate khoảng ngày tối đa 5 năm
    Note over S,D: REPEATABLE_READ transaction
    S->>D: requireRole Admin
    S->>D: findRevenue(conn, start, end)
    D-->>S: Doanh thu folio Paid theo ngày checkout thực tế
    S->>A: Audit READ folio
    S->>S: commit
    S-->>C: RevenueDashboardResponse
    C->>C: Lọc entries theo category nếu có, giữ nguyên tổng và biểu đồ
    C-->>M: dashboard.jsp và biểu đồ
    Note over S,A: Lỗi trong transaction gây rollback
```

### 14.8. UC25 — Báo cáo tháng và xuất Excel

Nguồn gồm ExportReportServlet, AnalyticsServiceImpl.getMonthlyOccupancyAndUtilizationReport/exportReportToXlsx và ReportWorkbook.

```mermaid
sequenceDiagram
    actor M as Admin
    participant C as ExportReportServlet
    participant S as AnalyticsServiceImpl
    participant D as CheckoutDao và AnalyticsDao
    participant W as ReportWorkbook
    M->>C: GET /admin/report?year=...&month=...
    C->>S: getMonthlyOccupancyAndUtilizationReport(year, month, accountId)
    S->>S: Validate year 2000-2100 và YearMonth
    S->>D: requireRole Admin, findMonthlyMetrics()
    D-->>S: Villa nights, Completed minutes, available schedule minutes
    S->>S: percentage(), denominator bằng 0 trả 0
    S-->>C: OccupancyReportResponse
    alt HTML
        C-->>M: report.jsp và reportGeneratedAt
    else format=xlsx hoặc alias export-monthly
        C->>S: exportReportToXlsx(report)
        S->>W: create(report)
        W-->>S: byte[] workbook
        S-->>C: byte[]
        C-->>M: XLSX attachment với ba sheet
    end
    Note over C,D: Mỗi request xuất tải lại metrics. UC25 hiện không có audit/export transaction chung như UC24.
```

### 14.9. UC22 — Đối soát VNPay hoặc VietQR đang chờ

Nguồn gồm GenerateInvoiceServlet.doPost, CheckoutServiceImpl.reconcilePayment và CheckoutDaoImpl. Reference VQR chọn Bank Transfer, reference còn lại chọn VNPay. Ghi nhận kiểm tra do lễ tân nhập và được lưu audit trong transaction.

```mermaid
sequenceDiagram
    actor R as Receptionist hoặc Admin
    participant C as GenerateInvoiceServlet
    participant S as CheckoutServiceImpl
    participant D as CheckoutDao và FolioDao
    participant A as AuditLogDao
    R->>C: POST action=reconcile, roomBookingId, csrfToken và kết quả kiểm tra
    C->>S: reconcilePayment(ReconcilePaymentRequest từ session và form)
    S->>S: reconcilePayment(request, false)
    S->>S: Validate bankVerified, outcome, reference, evidence và confirmedAmount
    Note over S,D: Bắt đầu SERIALIZABLE transaction
    S->>D: requireRole Receptionist, lockRoom(roomBookingId)
    S->>S: Chọn Bank Transfer nếu reference VQR, còn lại VNPay
    S->>D: findFinalPayment(conn, reference, paymentMethod)
    S->>S: Kiểm tra đúng phòng và Pending hoặc Pending Reconciliation
    S->>D: findByRoomBookingId(), kiểm tra folio chưa Paid
    alt RECEIVED và confirmedAmount bằng amount attempt
        S->>D: updateFinalPaymentStatus Completed
    else NOT_RECEIVED và confirmedAmount bằng 0
        S->>D: updateFinalPaymentStatus Failed
    else Số tiền không khớp
        S->>S: rollback, ném IllegalArgumentException và dừng xử lý
    end
    Note over S,A: Các bước tiếp theo chỉ chạy khi kết quả hợp lệ
    S->>D: updateStatus folio Open
    S->>A: Audit UPDATE payment với evidenceReference và UPDATE folio
    S->>S: commit
    S-->>C: Hoàn tất đối soát
    C-->>R: Redirect invoice và flash kiểm tra số dư
    R->>C: GET invoice sau đối soát
    C->>S: generateConsolidatedInvoice(roomId, accountId)
    S-->>C: Ledger tính cả payment Completed
    C-->>R: invoice.jsp với số dư mới
    Note over S,D: Sai quyền, phòng, trạng thái hoặc folio Paid bị từ chối và rollback
    Note over R,S: Đối soát mở folio Open. Lễ tân chốt lại trước lần thanh toán mới.
```

### 14.10. UC22 — Mở lại nhanh lần thử VNPay Sandbox chưa thanh toán

Nguồn gồm GenerateInvoiceServlet, invoice.jsp, CheckoutService.retryUnpaidSandboxPayment và private reconcilePayment(request, true). Chữ ký IPN và luồng thanh toán ở sơ đồ 14.2.

```mermaid
sequenceDiagram
    actor R as Receptionist hoặc Admin
    participant C as GenerateInvoiceServlet
    participant S as CheckoutServiceImpl
    participant G as VnpayGateway
    participant D as CheckoutDao và FolioDao
    participant A as AuditLogDao
    R->>C: GET invoice của phòng
    C->>S: generateConsolidatedInvoice(roomId, accountId)
    S-->>C: Invoice và các attempt
    C->>G: isSandboxEndpoint()
    C-->>R: Nút mở lại khi Sandbox, phương thức VNPay và attempt Pending
    R->>C: POST retrySandbox, reference, roomId, confirmedUnpaid=on, csrfToken
    C->>S: retryUnpaidSandboxPayment(roomId, reference, sessionAccountId, true)
    S->>G: isSandboxEndpoint()
    alt Ngoài Sandbox, thiếu xác nhận hoặc reference sai dạng GH
        S-->>C: IllegalStateException hoặc IllegalArgumentException
        C-->>R: Redirect invoice với checkoutError
    else Điều kiện đầu vào hợp lệ
        S->>S: Tạo NOT_RECEIVED, amount 0, evidence SANDBOX-DECLARED-UNPAID-uuid
        S->>S: reconcilePayment(request, true)
        Note over S,D: SERIALIZABLE transaction
        S->>D: requireRole Receptionist và lockRoom(roomId)
        S->>D: findFinalPayment(reference, VNPay)
        alt Đúng phòng, attempt Pending và folio chưa Paid
            S->>D: updateFinalPaymentStatus Failed
            S->>D: updateStatus folio Open
            S->>A: Audit UPDATE payment với khai báo Sandbox và UPDATE folio
            S->>S: commit
            S-->>C: Thành công
            C-->>R: Redirect invoice và hướng dẫn chốt lại
        else Pending Reconciliation, đã xử lý, sai phòng hoặc folio Paid
            S->>S: rollback
            S-->>C: Exception
            C-->>R: Redirect invoice với checkoutError
        end
    end
    opt Mở lại thành công và khách muốn thử lần mới
        R->>C: Kiểm tra và POST finalize invoice
        C->>S: finalizeInvoice(roomId, accountId)
        S-->>C: Folio Finalized
        C-->>R: Invoice cho phép chọn thanh toán
        Note over R,S: Tiếp tục theo sơ đồ 14.2, tạo attempt và reference mới
    end
    Note over R,G: Chỉ khai báo lần thử chưa thanh toán. Code chưa gọi API hủy VNPay.
```
