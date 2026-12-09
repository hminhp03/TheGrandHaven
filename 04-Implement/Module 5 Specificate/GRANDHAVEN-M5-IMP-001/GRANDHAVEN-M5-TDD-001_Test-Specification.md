# Module 5 — Consolidated Checkout & Analytics
# Test Specification — GRANDHAVEN-M5-TDD-001

| Thuộc tính | Giá trị |
|---|---|
| Document ID | GRANDHAVEN-M5-TDD-001 |
| Phiên bản | 2.4 — đối chiếu implementation hiện tại |
| Ngày cập nhật | 2026-11-08 |
| Baseline | TheGrandHeaven working tree, HEAD 22eadc63 và thay đổi local lúc đối chiếu |
| Phạm vi | UC21–UC25, Guest Folio hỗ trợ M5, điểm giao tiếp M2/M3/M4/M6 |
| Tài liệu kỹ thuật | [GRANDHAVEN-M5-IMP-001_Technical-Specification.md](GRANDHAVEN-M5-IMP-001_Technical-Specification.md) |
| Trạng thái | Chờ review; phân biệt test đã chạy, coverage hiện có và test còn kế hoạch |
| Review / Approval | Chưa ký; không suy ra được Red/Green/Refactor lịch sử từ code đang pass |

## Changelog

| Ngày | Phiên bản | Thay đổi |
|---|---|---|
| 2026-10-06 | 1.0 | Tạo kế hoạch test ban đầu. |
| 2026-11-01 | 2.0 | Bỏ exception/interface/fixture giả định; giữ nhóm TC gốc nhưng cập nhật expected result; thêm IPN, QR, Folio, report feedback và giới hạn coverage. |
| 2026-11-06 | 2.1 | Đồng bộ project TheGrandHeaven, callback VNPay, VietQR và kiểm thử hiện tại. |
| 2026-11-08 | 2.2 | Bổ sung sequence diagram UC21–UC25, Guest Folio và luồng kiểm thử theo source hiện tại. |
| 2026-11-08 | 2.3 | Rà soát quyền Admin, callback, số liệu doanh thu và phạm vi test. Cập nhật lệnh biên dịch độc lập và bằng chứng kiểm thử. |
| 2026-11-08 | 2.4 | Đồng bộ retry Sandbox, đối soát VNPay/VietQR, 54 kiểm tra regression và sơ đồ Markdown/draw.io. |

## 1. Cơ sở và quy ước

Nguồn requirement/schema/convention là các link tại §1 Technical Specification. Đặc biệt requirement hiện ở `02-Requirement/Docs-Requirement/UC-GRANDHAVEN-SPEC-2026_Use_Case_Specification.md`, không dùng đường dẫn UC-XOAI cũ không còn tồn tại.

Tài liệu kiểm thử dùng cấu trúc mục tiêu, dữ liệu, thao tác, oracle và bằng chứng; không tuyên bố đã đạt chứng nhận ISO/PCI-DSS. Không tự tạo/gán BR-10 cho review hay BR-12 cho report vì các mã đó không khớp Business_Rules.md hiện tại.

Project root: `05-Development/TheGrandHeaven`; source ở src/java, test ở test, web ở web. Các tên TC dưới đây là mã đặc tả, không nhất thiết trùng tên @Test hoặc từng PASS line. Một main suite có nhiều assertions không được đếm là nhiều test JUnit độc lập.

### 1.1. Phân loại bằng chứng

| Nhãn | Ý nghĩa |
|---|---|
| Chạy lại PASS theo ngày ghi trong §3.2–§3.4 | Có kết quả thực thi của đúng suite trên baseline ghi ở đầu tài liệu. |
| Có coverage source | Có test/đoạn assertion trong source; không mặc định đã chạy lại hoặc bao phủ hết biến thể. |
| Bằng chứng lịch sử | Kết quả lần trước; không thay cho chạy lại baseline mới. |
| Kế hoạch/manual | Chưa có automation đầy đủ hoặc chưa chạy; không gắn PASS. |
| Gap đang có | Source chưa thực hiện contract mong đợi; ghi expected target riêng với actual. |

Không đánh dấu mọi test trong tài liệu “đã Green” như bảng v1.0. Chưa có bằng chứng lịch sử để khẳng định từng ca đã được viết trước implementation hoặc đã qua Red Gate.

## 2. Phạm vi, môi trường và dữ liệu

### 2.1. Cấp độ kiểm thử

| Cấp độ | Kiểm tra |
|---|---|
| Unit / component | FolioCalculator, tỷ lệ, review content, HMAC; CheckoutService với DAO/connection fake; Controller bằng Servlet proxy |
| Integration SQL Server | Query thực, constraint, cập nhật checkout nguyên tử, rollback, ownership/review, metrics ngày thực tế |
| Browser E2E | Session/filter/JSP/form, card sandbox/IPN, QR, role handoff, download và mở Excel |
| Ngoài phạm vi xác nhận tự động hiện tại | Chuyển tiền thật, hoạt động ngân hàng, SMTP delivery, load/race nhiều request; cần môi trường và evidence riêng |

### 2.2. Entry criteria

- JDK 17, Ant/NetBeans project, Tomcat 10.1/Jakarta Servlet, SQL Server.
- Database test có schema resort.sql đầy đủ cả phần [S6] deposit_paid và [S7] Deposit tương thích.
- Tài khoản test đúng role Guest, Receptionist, Admin; không tái sử dụng credential thật.
- Không chạy DROP/reset resort.sql trên database cần giữ.
- Unit/component dùng VNPAY setting giả, tắt GH_PUBLIC_BASE_URL để không gửi mail.
- SQL test dùng fixture tổng hợp, không đưa PII thật; chuẩn bị backup khi dùng DB local dùng chung.
- Role Therapist/Chef/F&B Staff chỉ dùng để chuẩn bị dữ liệu dịch vụ trước checkout.
- Nếu kiểm tra môi trường thường: GH_SPA_DEMO_MODE tắt. Nếu demo early completion: bật có ghi chú, không coi là hành vi production.

### 2.3. Fixture tham chiếu

| Fixture | Dữ liệu |
|---|---|
| Ledger A | Package 500.00, Spa 95.00, F&B 20.00, Deposit Completed 500.00 → totalCharges 615.00, balance 115.00; mọi số cùng đơn vị ledger |
| Ledger B | Package 100.00, Deposit 100.00 → balance 0 |
| Ledger C | Package 100.00, Deposit 120.00 → balance -20.00; refund dương 20.00 qua service đã xác minh |
| Ownership | Guest A có booking A, Guest B có booking B; dùng roomId/bookingId khác nhau, không giả định trùng |
| Booking nhiều phòng | Room 1 checkout trước, room 2 còn Checked-In; booking chưa Checked-Out, chưa được review/award lần cuối |
| Occupancy | Tháng 11/2026: villa 3 đêm/30 đêm khả dụng → 10.00%; cùng ngày check-in/out → 0 đêm |
| Cross-month | 28/09/2026 14:00 → 04/10/2026 11:00 → riêng tháng 10 tính 3 đêm |
| Therapist | Ca Completed 360 phút, lịch khả dụng 480 phút → 75.00%; schedule 0 → 0 |
| Gateway | Merchant/key giả, ref GH1R20X + uuid32, cùng amount; ký callback bằng helper test |
| QR | Bank/account/owner tổng hợp, amount VND nguyên dương; không dùng tài khoản thật trong test tự động |

## 3. Suite thực tế và kết quả xác minh

### 3.1. Inventory Module 5

| File trong test/com/grandhaven/checkout | Kiểu chạy | Coverage chính |
|---|---|---|
| CheckoutRegressionTest.java | public static void main | 54 kiểm tra auth/CSRF, ledger, checkout, đối soát, Sandbox/IPN, loyalty, review và workbook |
| AnalyticsControllerTest.java | public static void main | Validation ngày/tháng/năm, role exception, month navigation, HTML success/error attributes, export aliases; một suite tổng hợp |
| VnpayReturnUrlTest.java | public static void main | 9 kiểm tra URL trả về theo context |
| VnpaySandboxModeTest.java | public static void main | Phân loại endpoint, chặn browser settlement và retryUnpaidSandboxPayment ngoài Sandbox |
| SqlServerReadCheck.java | public static void main | Thực thi revenue/occupancy/utilization queries và từ chối role SQL không hợp lệ; một suite tổng hợp |
| SqlServerCheckoutTest.java | public static void main | Fixture SQL thật, 23 named checks trong lần chạy lịch sử; checkout/rollback/loyalty, metrics, review, đối soát |

Playwright có 10 ca trong 05-Development/system-test/tests/07-m5-checkout.spec.ts. M5-FLOW-03 tự động checkout số dư 0 và skip khi cần gateway thật. M5-FLOW-04 phụ thuộc kết quả checkout của ca trước.

Các file main không tự chạy chỉ nhờ JUnit scan. Không suy ra `ant test` hoặc nút Test Project đã chạy chúng.

Test TherapistSessionServiceImplTest thuộc M3, gồm demoEarlyOutcome; không tính vào số case riêng của Module 5. Các suite Spa/F&B khác có thể ảnh hưởng môi trường demo nhưng không được gắn lại thành test M5.

### 3.2. Kết quả ngày 2026-11-06

| Kiểm tra | Kết quả | Phạm vi |
|---|---|---|
| Biên dịch bằng JDK 17 | PASS | Source Java và sáu lớp test Module 5 |
| CheckoutRegressionTest | 47/47 PASS | Fake DAO/connection, không kết nối ngân hàng |
| AnalyticsControllerTest | PASS | Proxy servlet và fake service. Synthetic report failure là lỗi tạo có chủ ý để kiểm tra nhánh lỗi. |
| VnpayReturnUrlTest | 9/9 PASS | Ghép URL theo context |
| VnpaySandboxModeTest | 3/3 kịch bản PASS | Sandbox chính thức, endpoint ngoài Sandbox, hostname giả mạo |
| SQL Server integration, Playwright, gateway E2E, SMTP và load test | Chưa chạy lại | Cần bằng chứng riêng trên baseline bàn giao |

### 3.3. Kiểm tra lại ngày 2026-11-08

| Kiểm tra | Kết quả quan sát | Giới hạn |
|---|---|---|
| javac 17.0.10 | Sinh được lớp và trả exit code 0, có AccessDeniedException khi đóng JAR ở bước cleanup | Cần xem diagnostic log, chưa xác nhận build sạch trong môi trường này |
| CheckoutRegressionTest | 47/47 PASS | Fake DAO/connection |
| AnalyticsControllerTest | PASS | Proxy servlet và fake service |
| VnpayReturnUrlTest | 9/9 PASS | URL/cấu hình |
| VnpaySandboxModeTest | 3/3 kịch bản PASS | Phân loại endpoint và chặn browser settlement ngoài Sandbox |
| Mermaid, code fence và link nội bộ | Khối điều khiển cân bằng, link tồn tại | Chưa render bằng Mermaid renderer |
| SQL integration, browser E2E, gateway thật và SMTP | Chưa chạy lại | Giữ kế hoạch kiểm tra tại §5–§6 |

### 3.4. Kết quả sau khi bổ sung thanh toán lại ngày 2026-11-08

| Kiểm tra | Kết quả | Phạm vi |
|---|---|---|
| Biên dịch JDK 17 | PASS | Source Java và sáu lớp test checkout với thư viện Tomcat có quyền truy cập |
| CheckoutRegressionTest | 54/54 PASS | Fake DAO/connection, gồm bảy kiểm tra mới cho retry Sandbox và đối soát VNPay/VietQR |
| AnalyticsControllerTest | PASS | Proxy servlet và fake service |
| VnpayReturnUrlTest | 9/9 PASS | Routing context |
| VnpaySandboxModeTest | 3/3 kịch bản PASS | Endpoint chính thức được nhận diện. Endpoint production và hostname giả mạo đều chặn browser settlement và retry. |
| i18n-admin.js | node --check PASS | Cú pháp JavaScript |
| SQL integration, browser E2E, gateway thật và SMTP | Chưa chạy lại | Các ca bổ sung bên dưới cần môi trường tương ứng |

§3.2–§3.3 lưu bằng chứng trước thay đổi retry. §3.4 là lần thực thi mới nhất trên source hiện tại trong phiên làm việc này. Việc sửa tài liệu sau đó không được tính thành một lần chạy test mới.

## 4. Ca unit/component — giữ ID gốc, chỉnh contract

Các ca có thao tác Servlet proxy/fake DAO được gọi component dù tên TC-UNIT giữ lại để truy vết bản 1.0.

| ID | Setup và thao tác | Oracle thực tế | Coverage |
|---|---|---|---|
| TC-UNIT-001 | Folio Open; ledger A; FolioCalculator.calculate | Tổng 615, paid 500, balance 115; M2 không cộng snapshot lần hai; tiền dùng BigDecimal | Có coverage nguyên tắc trong CheckoutRegressionTest; fixture A là ví dụ đặc tả |
| TC-UNIT-002 | Spa Scheduled; GET invoice rồi finalizeInvoice | GET đọc được breakdown, canCheckout=false; finalize ném IllegalStateException; không ghi payment | Có coverage pending fake; biến thể Spa cụ thể cần SQL/manual |
| TC-UNIT-003 | extra_fb_order Ordered/Preparing/Ready for Delivery/Pending Payment | Chặn finalize/settlement, Folio giữ trạng thái; không dùng PendingOrdersException | Có coverage pending fake; mọi status cần integration |
| TC-UNIT-004 | Ledger B; finalize rồi completeZeroBalanceCheckout | Paid, room Checked-Out, không gateway/payment mới | Test cũ dùng direct processFinalPaymentAndCheckout amount 0; controller zero path cần bổ sung ca riêng, không coi tương đương hoàn toàn |
| TC-UNIT-005 | Booking checkout cách now 35 ngày; submitReview(request) | IllegalStateException, không có review | SqlServerCheckoutTest có coverage; không có ReviewExpiredException |
| TC-UNIT-006 | stars 0/6; text <10, >5000; text có từ cấm | IllegalArgumentException; 1–5 và text hợp lệ được chấp nhận | Regression đã kiểm tra 0 và text ngắn; các biên còn lại cần thêm assertions |
| TC-UNIT-007 | percentage(217,310), percentage(1,0) | 70.00 và 0, không chia 0 | Có trong regression |
| TC-UNIT-008 | percentage(7200,9600) | 75.00; 2 chữ số HALF_UP | Có trong regression; không chứng minh query không JOIN nhân bản |

### 4.1. Ca mở rộng theo chức năng đang có

| ID | Kịch bản | Oracle / tình trạng |
|---|---|---|
| TC-UNIT-009 | GET invoice Open; POST finalize; sửa line amount | GET không chốt; Finalized cần xác nhận; adjust mở lại Open; Paid không sửa. Regression có một phần, cần bổ sung điều chỉnh đầy đủ. |
| TC-UNIT-010 | Sửa amount, folioId, roomId trong payment POST | Sai tiền/folio-room/state bị từ chối; không ghi thanh toán. Có regression. |
| TC-UNIT-011 | Sau finalize thêm phí M3 hoặc đổi nhóm phí nhưng giữ tổng | validateSettlement phát hiện khác snapshot từng loại. Regression có late-charge; đổi nhóm cùng tổng cần thêm. |
| TC-UNIT-012 | Tạo URL và xác thực callback VNPay | CREDIT_CARD từ UI bỏ vnp_BankCode. Gateway vẫn hỗ trợ INTCARD khi truyền tường minh. Kiểm tra HMAC, amount, context runtime, quyền lễ tân và ranh giới Sandbox. |
| TC-UNIT-013 | Pending → IPN success; replay | Lần đầu Completed/Paid; replay RspCode=02; không payment/loyalty trùng. Có regression fake. |
| TC-UNIT-014 | IPN thất bại hoặc invoice đổi sau khi ngân hàng thu | Failed hoặc Pending Reconciliation; giữ room Checked-In; chặn thu lần hai. Có regression. |
| TC-UNIT-015 | Reconcile thiếu bankVerified/chứng từ/số tiền khớp | Reject; đúng thì recognize tiền, mở Open, chỉ thu chênh lệch. Có regression. |
| TC-UNIT-016 | Guest/Receptionist/Admin truy route alias, thiếu CSRF, mở JSP | Guest bị chặn checkout, Receptionist bị chặn analytics, Admin được vào checkout và vẫn cần CSRF. Admin/Receptionist bị chặn Guest Folio. Trực tiếp checkout JSP trả 404. Có regression Filter, quyền SQL kế thừa cần fixture riêng. |
| TC-UNIT-017 | Guest Folio A/B; roomId không sở hữu | A không đọc B; role SQL Guest; GET không finalize/payment; empty state nếu chưa folio. Hiện chỉ auth route có test, Service/DAO ownership cần suite riêng. |
| TC-UNIT-018 | UC25 month 0/13, year abc/1999/2101; HTML thành công/lỗi | 400 trước gọi Service; thành công có report/reportGeneratedAt; exception có errorMessage và 500. Có AnalyticsControllerTest. |
| TC-UNIT-019 | Export XLSX text có < & hoặc =1+1 | XML hợp lệ; text inlineStr, không có công thức; đủ ba sheet. Regression tạo file, cần mở/parse file để xác minh đầy đủ. |
| TC-UNIT-020 | VietQrGateway thiếu config, amount lẻ/0/âm, ref sai | Reject; VND nguyên dương + ref đúng tạo image URL encode memo/owner. Cần suite riêng; không ghi PASS từ test VNPAY. |

### 4.2. Ca bổ sung cho thanh toán lại

| ID | Thao tác | Oracle và coverage |
|---|---|---|
| TC-UNIT-021 | Pending VNPay trong Sandbox, confirmedUnpaid=true | Attempt cũ Failed, folio Open, giữ phòng Checked-In. Chốt lại rồi startVnpayPayment tạo reference mới và giữ lịch sử. Có regression. |
| TC-UNIT-022 | Retry thiếu checkbox, ref VQR hoặc Pending Reconciliation | Bị từ chối, giữ nguyên trạng thái. Có regression. |
| TC-UNIT-023 | Retry sai phòng, role bị thu hồi, folio Paid hoặc attempt Completed | Bị từ chối, không mở lại khoản đã xử lý. Có regression. |
| TC-UNIT-024 | POST action=retrySandbox qua GenerateInvoiceServlet | Truyền roomId, reference, session accountId và confirmedUnpaid cho Service, redirect invoice. Có Servlet proxy test. |
| TC-UNIT-025 | Endpoint ngoài Sandbox hoặc hostname giả mạo | retryUnpaidSandboxPayment và browser settlement bị chặn trước DB. Có VnpaySandboxModeTest. |
| TC-UNIT-026 | NOT_RECEIVED cho VietQR Pending/Pending Reconciliation | Ghi Failed và folio Open. Thiếu bankVerified bị từ chối. Cho phép chốt lại và tạo lần VNPay mới. Có fake DAO regression. |
| TC-UNIT-027 | VietQR đối soát sai amount, sai phòng, role bị thu hồi hoặc gửi lại | Bị từ chối. RECEIVED đúng ghi Completed và được trừ vào số dư. Khoản đã Completed không đổi lại thành chưa thu. Có regression. |

## 5. Integration SQL Server

Dùng DB test riêng hoặc transaction fixture; lưu state trước/sau. Không mô tả fake rollback là đã chứng minh rollback SQL Server thật.

| ID | Setup / thao tác | Oracle và coverage |
|---|---|---|
| TC-INT-001 | PaymentDao.insert(conn,payment) với Final Settlement | Insert đúng type/status/amount; FK hợp lệ. SqlServerCheckoutTest có checkout tạo payment. |
| TC-INT-002 | VNPAY attempt Final Settlement/Pending và merchant ref giả | payment_method=VNPay, chưa đổi room; callback/đối soát thao tác đúng record. Có SQL test đối soát, không phải gateway thật. |
| TC-INT-003 | finalize rồi processFinalPaymentAndCheckout với amount đúng | Cùng transaction: payment Completed, Folio Paid/0, room Checked-Out, villa Vacant/Dirty. Booking tổng chỉ đóng khi phòng cuối. Có SQL coverage. |
| TC-INT-004 | Review sau checkout, gửi lại cùng booking | Lần đầu lưu owner, lần hai reject; UNIQUE booking_id chặn trùng. Có SQL coverage tuần tự; race đồng thời cần thêm. |
| TC-INT-005 | Folio Paid/Open/Finalized và filter checkout dates | Chỉ paid snapshot trong khoảng; số dư và pending không vào recognized revenue. SQL test có delta revenue, chưa kiểm mọi matrix status/ngày. |
| TC-INT-006 | Lỗi cập nhật villa sau ghi payment trong checkout | Rollback payment, folio, room, villa và loyalty. SQL test chủ động gây lỗi; outer rollback dọn fixture. |
| TC-INT-007 | Stay qua tháng; cùng ngày; OOO và OOS | Cross-month count đúng; cùng ngày 0; OOO bỏ inventory, OOS không bỏ. SQL test có cross-month; OOO/OOS và same-day cần fixture thêm. |
| TC-INT-008 | Nhiều ca và nhiều schedule cùng therapist | Completed minutes/schedule minutes đúng không nhân bản. SQL test có fixture 360/480. |
| TC-INT-009 | Guest Folio owner và guest cùng phòng | Query hiện chỉ người đặt; không cấp quyền tự động cho member. Cần test ownership SQL riêng. |
| TC-INT-010 | Xác nhận VietQR: ref khác room, replay, amount đổi | Reject các trường hợp sai; success một payment và một checkout. Cần automation riêng; không chuyển tiền thật. |
| TC-INT-011 | Zero balance có late charge hoặc pending attempt/concurrency | Mong đợi không đóng khi chưa giải quyết; actual thiếu một số guard, cần test riêng trước nghiệm thu. |
| TC-INT-012 | Review boundary 30 ngày, nhiều phòng | Chưa checkout mọi phòng/future checkout: reject; đúng 30 ngày cho phép, quá mốc reject. SQL test đã có 35 ngày; boundary/multiroom cần bổ sung. |
| TC-INT-015 | Đối soát VNPay/VietQR và retrySandbox với DAO thật | Kiểm tra findFinalPayment lọc đúng method/type, updateFinalPaymentStatus chỉ đổi Pending/Pending Reconciliation, rollback audit và folio cùng transaction, replay/concurrent IPN. Chưa chạy SQL cho phần retry mới. |
| TC-INT-014 | Admin và Receptionist gọi checkout, Guest gọi analytics | requireRole ở SQL cho Admin kế thừa Receptionist, yêu cầu account đang hoạt động. Guest không kế thừa staff. Cần fixture SQL riêng cho đủ ma trận quyền. |
| TC-INT-013 | Resort.sql hoàn chỉnh trên DB test sạch | Có deposit_paid sau [S6], dữ liệu Deposit sau [S7]; enum không gặp Booking Payment. Chưa chạy reset schema trong lần này. |

SqlServerCheckoutTest dùng connection proxy chặn commit nội bộ, outer transaction rollback ở finally. Identity SQL Server có thể tăng dù dữ liệu rollback; không assert “DB không có thay đổi gì tuyệt đối”. Test còn cần cấu hình loyalty > 0 như lệnh dưới; tránh hiểu sai fail do environment.

## 6. E2E/manual và demo

### TC-E2E-001 — Checkout Receptionist

Tiền đề: Guest đã check-in, folio Open, M3/M4 ngoài gói đã hoàn tất; roomBookingId đúng.

1. Guest /guest/folio xem fee breakdown; Receptionist /checkout/invoice?roomBookingId=n đối chiếu cùng ledger.
2. GET không đổi Folio; POST finalize bằng csrfToken hợp lệ → Finalized.
3. Với balance > 0, chọn Credit Card / ATM (VNPAY). Kiểm tra cổng mở ngoài iframe. Dùng dữ liệu thử của phương thức được merchant Sandbox bật, ví dụ NCB nếu xuất hiện.
4. Trở về đúng context với cùng phiên lễ tân khởi tạo. Callback Sandbox ký hợp lệ có thể hoàn tất checkout. Đối chiếu payment Completed, Summary, phòng Checked-Out và villa Vacant/Dirty.
5. Kiểm tra IPN ký đúng và replay. Ngoài Sandbox, browser return hiển thị hướng dẫn và IPN xử lý kết quả. Thử riêng sai chữ ký, sai amount, sai người khởi tạo và callback về context cũ.
6. Refresh/replay không thu lại; pending thì không tạo lần thanh toán mới.
7. Nhánh balance=0 kiểm tra không redirect gateway và không tạo payment mới.
8. Nhánh BANK_TRANSFER_QR kiểm tra đúng số tiền VND/người nhận, Receptionist nhập bankReference sau xác minh thực nhận → Paid.
9. Bỏ dở một lần VNPay Sandbox chưa thanh toán và quay invoice. Với attempt Pending, tích Tôi chưa thanh toán ở lần thử Sandbox trước rồi bấm Mở lại thanh toán Sandbox. Kiểm tra attempt Failed và folio Open, chốt lại rồi tạo lần mới có reference khác.
10. Với VQR hoặc Pending Reconciliation, dùng form đối soát. NOT_RECEIVED cần confirmedAmount=0, evidenceReference và bankVerified. DEMO-UNPAID-001 là ví dụ ghi nhận kiểm tra trên fixture demo. Hệ thống chưa xác minh chứng từ qua API ngân hàng, chỉ xác nhận sau khi kiểm tra thực tế.
11. Bấm Back hoặc reload riêng lẻ vẫn giữ Pending. Khi còn attempt chờ khác, code tiếp tục chặn tạo lần thu mới.

Evidence: ảnh invoice trước/sau, reference đã che bớt, SQL trạng thái, log IPN đã lọc secrets. Không ghi số thẻ đầy đủ, hash secret hoặc PII vào báo cáo.

Để demo không chuyển tiền thật, dùng VNPay Sandbox cho ca checkout thành công. Có thể dừng luồng VietQR ở màn hiển thị mã và kiểm tra bước xác nhận bằng fixture riêng.

### TC-E2E-002 — Guest review

1. Dùng đúng Guest sở hữu booking đã checkout toàn bộ phòng.
2. GET /guest/reviews/new?bookingId=n; n là booking_id, không phải GH-code/roomBookingId.
3. POST starRating=5, reviewText đủ 10–5000 ký tự và csrfToken.
4. Redirect cùng review URL, thấy review đã lưu.
5. Gửi lại/đổi bookingId sang Guest B/thiếu token → bị chặn.
6. Review quá 30 ngày → thông báo nghiệp vụ.

Sau khi gửi review, có thể kiểm tra điểm trung bình và số lượt review trên dashboard với bộ lọc ngày chứa submitted_at. AnalyticsDaoImpl tính AVG/COUNT lúc tải dashboard, ReviewServiceImpl không ghi cột tổng hợp điểm.

### TC-E2E-003 — Admin UC24/UC25

1. Admin /admin/revenue-dashboard chọn start/end chứa ngày checkout thực tế.
2. So snapshot Paid với tổng Package/Spa/F&B/Minibar/Laundry và chuỗi tháng. Đối chiếu biểu đồ phương thức với payment Completed trừ Refund của folio Paid trong kỳ. category chỉ lọc bảng entries, giữ nguyên các tổng và biểu đồ.
3. Bấm báo cáo tháng hoặc /admin/report?year=2026&month=10.
4. Bấm Xem báo cáo: vẫn cùng trang, nhảy #report-results, có thông báo thành công và thời gian cập nhật.
5. Sửa month/year: request mang đúng params, bảng đúng tháng; không nhầm reload cùng giá trị với nút hỏng.
6. Bấm Xuất file Excel → file Occupancy_Utilization_Report_2026_10.xlsx.
7. Mở Excel, đối chiếu Summary / Villa Occupancy / Therapist Utilization với query; text không trở thành công thức.
8. Inject lỗi Service ở môi trường test → báo lỗi nhìn thấy, không hiện số 0 giả thành dữ liệu thành công.
9. Receptionist truy analytics/report → 403, không dùng Admin Dashboard overview thay cho Revenue Dashboard.

### Các kiểm tra browser bổ sung chưa tự động hóa

- User session hết hạn, cache/back sau logout, submit token cũ.
- Guest Folio không có dữ liệu, nhiều folio, lọc roomId, layout mobile.
- Ngân hàng thu tiền nhưng IPN không tới: xác minh, đối soát, tránh thu trùng.
- F&B meals đóng trước 120 phút khác À-la-carte đóng khi qua giờ phục vụ.
- Spa demo bật/tắt; hoàn tất sớm không bỏ quyền Therapist và chỉ tác động ca trong hôm nay.
- 0% Villa khi ở trong ngày là expected theo code; 0% Therapist khi không có lịch làm việc không chứng minh ca Completed bị mất.

## 7. Cách chạy và thu bằng chứng

Các đoạn lệnh là PowerShell; chạy tại gốc project. Đường dẫn JDK/Ant/Tomcat tùy máy. Không đưa secret production vào lệnh test.

### 7.1. Biên dịch source và sáu lớp test Module 5

Chạy tại gốc project TheGrandHeaven. Lệnh dùng thư viện servlet-api, tomcat-jdbc và tomcat-juli của Tomcat cùng các JAR của ứng dụng. Output nằm trong thư mục TEMP riêng.

```powershell
$projectDir = (Get-Location).Path
$javaDir = 'D:/JAVA/JDK17'
$tomcatDir = 'C:/Users/Dell/Documents/TOMCAT/apache-tomcat-10.1.48'
$outputDir = Join-Path $env:TEMP ('grandhaven-m5-' + [guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $outputDir | Out-Null
$sourceFiles = @(
    Get-ChildItem (Join-Path $projectDir 'src/java') -Recurse -Filter '*.java'
    Get-ChildItem (Join-Path $projectDir 'test/com/grandhaven/checkout') -Filter '*.java'
) | ForEach-Object { '"' + $_.FullName.Replace('\', '/') + '"' }
$sourceList = Join-Path $outputDir 'sources.txt'
[IO.File]::WriteAllLines($sourceList, $sourceFiles, [Text.UTF8Encoding]::new($false))
$testClasspath = "$outputDir;$projectDir/web/WEB-INF/lib/*;$tomcatDir/lib/servlet-api.jar;$tomcatDir/lib/tomcat-jdbc.jar;$tomcatDir/bin/tomcat-juli.jar"
& "$javaDir/bin/javac.exe" -encoding UTF-8 -cp $testClasspath -d $outputDir "@$sourceList"
if ($LASTEXITCODE -ne 0) { throw 'Module 5 compilation failed.' }
```

Nếu javac in compiler exception hoặc AccessDeniedException khi đóng JAR, lưu nguyên diagnostic log và kiểm tra quyền truy cập thư viện. Exit code 0 đơn lẻ chưa đủ kết luận build sạch. Tình huống thực tế của lần đối chiếu này được ghi tại §3.3.

### 7.2. Chạy các suite main Module 5

Chạy trong process PowerShell riêng rồi đóng cửa sổ để setting test không bị dùng khi khởi động ứng dụng.

```powershell
# Dùng $javaDir và $testClasspath từ bước 7.1 trong cùng cửa sổ.
$env:VNPAY_TMN_CODE = 'TEST1234'
$env:VNPAY_HASH_SECRET = 'module5-regression-only-not-a-real-key'
$env:VNPAY_RETURN_URL = 'http://localhost:8080/TheGrandHaven/payments/vnpay/return'
$env:VNPAY_PAYMENT_URL = 'https://sandbox.vnpayment.vn/paymentv2/vpcpay.html'
$env:GH_PUBLIC_BASE_URL = ''
$env:GH_LOYALTY_POINTS_PER_STAY = '10'

& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.CheckoutRegressionTest "$env:TEMP/grandhaven-test-report.xlsx"
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.AnalyticsControllerTest
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.VnpayReturnUrlTest
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.VnpaySandboxModeTest true
$env:VNPAY_PAYMENT_URL = 'https://pay.vnpay.vn/paymentv2/vpcpay.html'
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.VnpaySandboxModeTest false
$env:VNPAY_PAYMENT_URL = 'https://sandbox.vnpayment.vn.example.test/paymentv2/vpcpay.html'
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.VnpaySandboxModeTest false
```

Kỳ vọng 54 kiểm tra regression, AnalyticsControllerTest PASS, 9 kiểm tra URL và 3 kịch bản phân loại endpoint PASS. Kiểm tra $LASTEXITCODE sau mỗi lệnh. Các URL là dữ liệu đầu vào cho test, không phát sinh thanh toán. Runner test/run-module5-tests.ps1 còn dùng endpoint giả cho regression và chưa phản ánh các ca Sandbox hiện tại.

### 7.3. SQL integration (chỉ database test)

Sau khi xác nhận GH_DB_* trỏ DB test, có data nền role/package/category và loyalty setting như trên, chạy bằng classpath đã biên dịch ở §7.1. Quy trình này cần môi trường SQL riêng được chuẩn bị trước.

```powershell
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.SqlServerReadCheck
& "$javaDir/bin/java.exe" -cp $testClasspath com.grandhaven.checkout.SqlServerCheckoutTest
```

Không chạy resort.sql reset như bước tiền đề tự động. Nếu DB không truy cập/thiếu schema: ghi Blocked hoặc Failed infrastructure kèm log đã che secrets; không sửa test assertion để ép pass.

### 7.4. Báo cáo toàn project

Báo cáo nhiều module đã lưu tại 05-Development/test-report/grandhaven-test-dashboard.html và 05-Development/test-report/grandhaven-test-detail.html. Xem §3.2–§3.4 cho bằng chứng Module 5 và giới hạn từng lần chạy.

TDD không yêu cầu chạy lại toàn bộ test nhiều module cho lần chỉnh Markdown. Khi code/schema thay đổi, chạy lại nhóm tương ứng và cập nhật bằng chứng, không thay ngày của báo cáo cũ.

## 8. Traceability và exit criteria

| UC / rule | Test tiêu biểu |
|---|---|
| UC21 / BR-02 / BR-07 | TC-UNIT-001…004, 009…011; TC-INT-001/003/006; TC-E2E-001 |
| UC22 / BR-02 / BR-03 | TC-UNIT-010…016/020…027; TC-INT-002/003/006/010/011/014/015; TC-E2E-001 |
| UC23 / BR-03 | TC-UNIT-005/006; TC-INT-004/012; TC-E2E-002 |
| UC24 / BR-03 | TC-INT-005; AnalyticsControllerTest; TC-E2E-003 |
| UC25 | TC-UNIT-007/008/018/019; TC-INT-007/008; TC-E2E-003 |
| Guest Folio / BR-03 / BR-07 | TC-UNIT-016/017; TC-INT-009; manual Guest A/B |

Điều kiện nghiệm thu đề xuất (chưa đánh dấu đạt):
- [ ] Các suite main M5 và SQL integration trên baseline bàn giao đều pass.
- [ ] Các ca độ chính xác VND, refund, zero-balance và VietQR đã xử lý hoặc có quyết định chấp nhận rõ ràng.
- [ ] Sandbox card/ATM có bằng chứng browser return và IPN; QR thực nhận đã xác minh nếu dùng tiền thật.
- [ ] Guest ownership/read-only có test ở cả Filter và SQL, không chỉ menu.
- [ ] XLSX mở đúng và số liệu đối chiếu tháng/OOO/schedule.
- [ ] Không log secret/PII; secrets không commit.
- [ ] Nhóm review/sign-off; không tự coi fake suite pass là full E2E pass.

## 9. Gap phải theo dõi, không che bằng test xanh

1. UI và ledger dùng VND. Đối chiếu số tiền VND trên folio với giá trị vnp_Amount (VND × 100) bằng fixture độc lập.
2. Kiểm tra folio cũ có phần lẻ. VietQR yêu cầu số tiền nguyên dương theo VND.
3. Refund service có nhưng ProcessPaymentServlet chưa nối UI hoàn tiền âm; test trực tiếp service pass không chứng minh browser refund pass.
4. Zero balance chưa revalidate live ledger/lockRoom/requireNoGatewayPayment đầy đủ như validateSettlement; VietQR confirm cũng không gọi toàn bộ finalized/snapshot checks. Cần kiểm concurrency/late mutation.
5. M5 hasPendingFbOrders chỉ xét extra_fb_order; không nói mọi daily_meal_order cũng chặn.
6. UC25 thiếu audit/export audit và snapshot transaction chung; cần yêu cầu/evidence riêng nếu nhóm muốn đảm bảo.
7. Guest Folio chỉ người đặt sở hữu, chưa có suite SQL chuyên sâu; không tự suy ra mọi room member được xem.
8. M5 bàn giao villa Vacant/Dirty nhưng không có insert cleaning_task trong complete.
9. Auto-expire gateway attempt, worker đối soát, outbox mail và load/SLA chưa được chứng minh.
10. retrySandbox chỉ xử lý VNPay Sandbox Pending theo khai báo chưa thanh toán của operator. Hệ thống chưa truy vấn ngân hàng hoặc gọi API hủy attempt tại VNPay. Giữ test race/late callback trong kế hoạch.
11. Không đo được branch coverage %, mutation score, TDD Red Gate hoặc race-safety chỉ từ số PASS; không đưa số 100% không có báo cáo công cụ.

## 10. Cleanup và xử lý sự cố test

- Fake tests dùng cấu hình giả; workbook ghi vào TEMP, không làm thay đổi payment thật.
- SQL fixture rollback ở finally; kiểm tra không còn record prefix M5TEST nếu lần chạy bị dừng bất thường. Không xóa dữ liệu bằng wildcard nếu chưa đối chiếu chính xác fixture.
- Lưu log exit code, runtime, revision và cấu hình đã ẩn giá trị nhạy cảm.
- Payment pending thật không được xóa hoặc đổi Failed chỉ để test lại; xác minh ngân hàng rồi dùng đối soát có audit.
- Không sửa requirement spec hay đặt thêm mã UC/BR để hợp thức hóa behavior chưa đúng.

## 11. Sequence Diagram kiểm thử Module 5

Các sơ đồ sau truy vết hành động kiểm thử đến Servlet, Service và trạng thái quan sát được. Các chuỗi được ghép từ những ca độc lập để minh họa thứ tự nghiệp vụ, mỗi ca component có fixture riêng. AnalyticsControllerTest dùng byte[] giả cho export, nên kiểm tra workbook thực cần CheckoutRegressionTest và mở hoặc parse XLSX riêng. Mục 3.2 lưu bằng chứng ngày 2026-11-06, mục 3.3 ghi lần kiểm tra ban đầu ngày 2026-11-08 và mục 3.4 ghi kết quả sau bổ sung retry. Các sơ đồ mô tả kịch bản và điểm kiểm tra. Sơ đồ nghiệp vụ chi tiết nằm tại mục 14 của Technical Specification.


### 11.1. UC21–UC22 — Component test và callback giả lập

Đối chiếu CheckoutRegressionTest, VnpayReturnUrlTest, VnpaySandboxModeTest và TC-UNIT-009 đến TC-UNIT-016.

```mermaid
sequenceDiagram
    participant T as Test main
    participant S as CheckoutServiceImpl
    participant D as Fake DAO và connection proxy
    T->>D: Tạo fixture folio Open, ledger và role
    T->>S: generateConsolidatedInvoice(roomId, actor)
    S->>D: Đọc ledger, audit và commit fake
    S-->>T: Summary
    T->>T: Assert GET không Finalized
    T->>S: finalizeInvoice(roomId, actor)
    S->>D: Snapshot Finalized
    T->>S: startVnpayPayment(request, roomId, IP)
    S->>D: Insert Pending
    S-->>T: URL thanh toán
    T->>T: Kiểm tra URL và tạo callback có chữ ký bằng key test
    T->>S: handleVnpaySandboxReturn(params, actor)
    S->>D: Xác thực, Completed và complete()
    S-->>T: Summary Paid
    T->>T: Assert payment, room, villa và loyalty
    T->>S: handleVnpayNotification(params) lần nữa
    S-->>T: RspCode 02
    T->>T: Assert không tạo payment hoặc cộng điểm lần hai
    Note over T,D: Ca sai chữ ký, amount và actor kiểm tra từ chối, không gọi ngân hàng thật
```

### 11.2. UC22 — SQL integration và rollback

Đối chiếu SqlServerCheckoutTest và TC-INT-003/006. Luồng này cần database test. Kết quả SQL chưa chạy lại trong lần cập nhật tài liệu.

```mermaid
sequenceDiagram
    participant T as SqlServerCheckoutTest
    participant P as Connection proxy
    participant S as CheckoutServiceImpl
    participant D as DAO và SQL Server test
    T->>D: Mở outer transaction và tạo fixture
    T->>P: Inject connection provider, chặn commit nội bộ
    T->>S: finalize và processFinalPaymentAndCheckout
    S->>P: Mở connection và bắt đầu xử lý
    S->>D: Ghi payment, folio và phòng
    alt Ca hoàn tất hợp lệ
        S->>D: Cập nhật villa và loyalty
        S->>P: commit nội bộ bị chặn
        S-->>T: Thành công
        T->>D: Đọc trạng thái để assert
    else Chủ động gây lỗi cập nhật villa
        D-->>S: SQLException
        S->>P: rollback
        S-->>T: Exception
        T->>D: Assert không giữ payment hoặc checkout dở dang
    end
    T->>D: finally rollback outer transaction và đóng connection
    Note over T,D: Identity có thể tăng dù dữ liệu fixture được rollback
```

### 11.3. UC21–UC23 — Kịch bản browser và QR

Truy vết TC-E2E-001/002, TC-INT-010 và TC-UNIT-017. Playwright M5-FLOW-03 tự động nhánh số dư 0, skip nhánh cần gateway thật. Guest Folio ownership và QR cần ca kiểm riêng.

```mermaid
sequenceDiagram
    actor T as Người kiểm thử
    participant G as Guest browser
    participant R as Receptionist browser
    participant A as Ứng dụng
    participant V as VNPay Sandbox hoặc VietQR
    T->>G: Mở Guest Folio của booking đã check-in
    G->>A: GET /guest/folio
    A-->>G: Chi phí theo quyền người đặt
    T->>R: Tra roomBookingId và chốt invoice
    R->>A: POST finalize với csrfToken
    A-->>R: Folio Finalized
    alt Số dư 0
        R->>A: NO_PAYMENT_REQUIRED
        A-->>R: Summary Paid
    else Credit Card / ATM
        R->>A: CREDIT_CARD
        A-->>R: Redirect ngoài iframe
        R->>V: Dùng thông tin thử Sandbox
        V-->>R: Callback có chữ ký
        R->>A: Return bằng cùng session lễ tân
        A-->>R: Summary nếu đã Paid hoặc invoice cần kiểm tra
    else QR chuyển khoản cá nhân
        R->>A: BANK_TRANSFER_QR
        A-->>R: VietQR và payment Pending
        Note over T,V: Demo dừng tại QR nếu không chuyển tiền thật
        opt Có giao dịch đã đối chiếu thực nhận
            R->>A: Xác nhận reference và bankReference
            A-->>R: Summary Paid
        end
    end
    opt Booking đã trả hết phòng
        G->>A: POST review với csrfToken
        A-->>G: Đánh giá đã lưu
        G->>A: Gửi lại cùng booking
        A-->>G: Từ chối đánh giá trùng
    end
    opt Bỏ dở lần Sandbox chưa thanh toán và attempt còn Pending
        R->>A: POST retrySandbox, confirmedUnpaid và csrfToken
        A-->>R: Attempt Failed, folio Open
        R->>A: Chốt lại hóa đơn và chọn thanh toán lần mới
        A-->>R: Reference mới và payment Pending
    end
    opt VQR chưa thu tiền và đã kiểm tra kết quả
        R->>A: POST reconcile, NOT_RECEIVED, amount 0 và evidence
        A-->>R: Attempt Failed, folio Open
    end
    T->>A: Kiểm tra owner khác và POST thiếu CSRF
    A-->>T: Từ chối theo quyền hoặc token
```

### 11.4. UC24–UC25 — Controller test, metrics và Excel

Đối chiếu AnalyticsControllerTest, TC-UNIT-007/008/018/019, TC-INT-005/007/008 và TC-E2E-003. Fake service kiểm tra phản hồi Controller. SQL fixture kiểm tra truy vấn và mẫu số, browser kiểm tra hiển thị và file tải.

```mermaid
sequenceDiagram
    participant T as Test hoặc người kiểm thử
    participant C as RevenueDashboardServlet và ExportReportServlet
    participant S as Fake AnalyticsService hoặc AnalyticsServiceImpl
    participant D as SQL fixture cho integration
    T->>C: Request ngày hoặc tháng hợp lệ
    C->>S: getRevenueDashboardData hoặc getMonthlyOccupancyAndUtilizationReport
    opt Chạy SQL integration với implementation thật
        S->>D: findRevenue hoặc findMonthlyMetrics
        D-->>S: Số liệu fixture đã biết
    end
    S-->>C: DTO báo cáo
    C-->>T: HTML attributes hoặc giao diện
    T->>T: Assert filters, occupancy và utilization
    T->>C: Request format=xlsx hoặc alias export-monthly
    C->>S: Lấy report và exportReportToXlsx
    S-->>C: Workbook bytes
    C-->>T: Content-Type và attachment XLSX
    T->>T: Kiểm tra ba sheet và đối chiếu số liệu
    T->>C: Month 0 hoặc 13, year sai
    C-->>T: HTTP 400
    T->>C: Request dùng fake service ném SQLException
    C->>S: Lấy report
    S-->>C: Synthetic report failure
    C-->>T: HTTP 500 và errorMessage
```

### 11.5. UC22 — Regression mở lại Sandbox và đối soát VietQR

Truy vết TC-UNIT-021–027 và bảy named checks mới trong CheckoutRegressionTest. Sơ đồ thể hiện các ca độc lập, không dùng cùng fixture cho mọi nhánh.

```mermaid
sequenceDiagram
    participant T as CheckoutRegressionTest
    participant S as CheckoutServiceImpl
    participant D as Fake CheckoutDao và connection
    T->>S: Tạo Pending VNPay trên fixture Sandbox
    T->>S: retryUnpaidSandboxPayment(roomId, GH reference, actor, true)
    S->>D: findFinalPayment VNPay, update Failed và folio Open
    S-->>T: Thành công
    T->>T: Assert giữ lịch sử, phòng Checked-In và attempt cũ Failed
    T->>S: finalizeInvoice rồi startVnpayPayment
    S-->>T: Reference mới
    T->>T: Assert có hai attempt và reference khác nhau
    alt Fixture thiếu checkbox hoặc reference VQR
        T->>S: retryUnpaidSandboxPayment với input không hợp lệ
        S-->>T: IllegalArgumentException
    else Fixture Pending Reconciliation hoặc đã xử lý
        T->>S: retryUnpaidSandboxPayment
        S-->>T: IllegalStateException
    end
    T->>S: reconcilePayment cho VQR với NOT_RECEIVED và bankVerified
    S->>D: findFinalPayment Bank Transfer, update Failed và folio Open
    S-->>T: Hoàn tất
    T->>T: Assert amount, room, role và replay guards trên fixture riêng
    Note over T,S: VnpaySandboxModeTest kiểm tra từ chối retry ngoài Sandbox trước DB
```
