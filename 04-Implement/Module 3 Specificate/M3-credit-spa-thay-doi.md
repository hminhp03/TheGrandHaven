# Module 3 (Spa) — Ghi chép thay đổi credit spa của gói nghỉ dưỡng

Tài liệu ghi lại toàn bộ thay đổi về credit spa đã thống nhất và thực hiện cho vấn đề 1 (một số liệu trình 60 phút không dùng được credit) và vấn đề 2 (credit tăng quá nhanh theo số khách và số đêm), cùng quy ước credit cho từng loại gói, các gói đặc biệt và việc chặn đặt spa ở ngày check-out.

Người phụ trách: Võ Quang Trường (Module 3 — Spa & Therapy).

---

## 1. Hai vấn đề ban đầu

**Vấn đề 1.** Khi đặt phòng kèm gói nghỉ dưỡng có spa, một số liệu trình 60 phút không dùng được credit, khách phải trả tiền. Ví dụ gói Daily Spa Ritual Stay (FS-02) có 4 liệu trình 60 phút nhưng chỉ Aromatherapy Massage và Radiance Renewal Facial dùng được credit, còn Couples Massage và Balinese Body Scrub thì không.

- Nguyên nhân: credit spa chỉ đến từ các dòng trong bảng `package_spa_inclusion` của gói mà phòng đang ở. Các gói spa chung chung chỉ có dòng cho Aromatherapy (dịch vụ 1) và Facial (dịch vụ 5), không có dòng cho Couples Massage (dịch vụ 7) và Balinese Body Scrub (dịch vụ 11). Dịch vụ không có dòng thì bị tính là ngoài gói và phải trả tiền.

**Vấn đề 2.** Số credit tăng theo số khách × số đêm (ví dụ 17, 34, 51 buổi), trong khi spa là dịch vụ thu lợi nhuận. Gói nghỉ dưỡng không nên thành "spa gần như miễn phí".

- Nguyên nhân: code nhân hạn mức với toàn bộ số khách của đơn đặt phòng, dù mô tả gói chỉ hứa cho một số khách nhất định (2 khách, 4 khách ở Presidential, hoặc tối đa 4 khách). Gói 2, 4, 5 còn nhân thêm theo từng đêm.

---

## 2. Quy ước chung của credit spa

1. **Credit chỉ đến từ gói của phòng.** Mỗi gói có một danh sách dịch vụ spa được tặng (bảng `package_spa_inclusion`). Dịch vụ ngoài danh sách thì trả tiền. Gói không có dòng spa thì dùng số cố định `retreat_package.included_spa_sessions`.
2. **Mỗi buổi spa trừ 1 credit**, bất kể dịch vụ 30, 45, 60 hay 90 phút. Việc credit "không loãng" được đảm bảo bằng cách mỗi dòng gói chỉ cho đúng dịch vụ mô tả, và mỗi nhóm lựa chọn chỉ chứa dịch vụ cùng thời lượng.
3. **Credit dùng chung cho cả phòng.** Hệ thống đếm theo phòng (`room_booking_id`), không theo từng người. Ai trong phòng đặt trước thì dùng trước, hết thì trả tiền. Hệ thống không gán sẵn buổi cho từng khách. Quy tắc này giữ nguyên.
4. **Mỗi buổi có một người nhận.** Couples Massage tính theo từng người: mỗi khách đặt một buổi, cùng giờ, cùng villa (ghép vào phòng đôi), nên 2 người trừ 2 credit. Không cần sửa code cho việc này.
5. **Buổi đã hủy không tính, buổi No-Show vẫn tính.**
6. **Nhóm lựa chọn (`choice_group`).** Các dịch vụ cùng nhóm (đang dùng nhóm "A") là phương án thay thế của nhau, dùng chung một hạn mức, tính một lần vào tổng credit của phòng. Mỗi dịch vụ trong nhóm có hạn mức riêng bằng hạn mức của cả nhóm.
7. **Khi đặt lịch hệ thống kiểm tra hai điều:** phòng còn credit không, và dịch vụ đó còn hạn mức không. Còn cả hai thì đặt bằng credit và không được chọn trả tiền cho dịch vụ đó (lỗi M3-018). Hết thì đặt và trả tiền.
8. **Phạm vi nhân của mỗi dòng gói (`quantity_scope`):**

| Phạm vi | Cách tính | Ví dụ |
|---|---|---|
| `PER_STAY` | Cố định cả lần đặt | CR-06: 2 buổi Couples Massage |
| `PER_GUEST_STAY` | Số buổi × số khách | CR-11: 2 buổi mỗi khách, 2 khách được 4 |
| `PER_GUEST_NIGHT` | Số buổi × số khách × số đêm | FS-02: 2 khách ở 3 đêm được 6 |

9. **Số đêm** = ngày check-out trừ ngày check-in. Kỳ lưu trú 28/10 – 03/11 là 6 đêm, FS-02 cho 2 khách × 6 đêm × 1 buổi = **12 buổi** (không phải 14, vì ngày check-out không có đêm nào).

---

## 3. Dịch vụ spa dùng trong gói

| Mã | Dịch vụ | Thời lượng | Giá (USD) |
|---|---|---|---|
| 1 | Aromatherapy Massage | 60 phút | 80 |
| 4 | Head, Neck & Shoulder Massage | 30 phút | 45 |
| 5 | Radiance Renewal Facial | 60 phút | 85 |
| 7 | Couples Massage | 60 phút (giá tính mỗi người) | 90 |
| 8 | Herbal Foot Ritual | 45 phút | 55 |
| 9 | Stretch & Wellness Massage | 45 phút | 70 |
| 10 | Balinese Massage | 90 phút | 105 |
| 11 | Balinese Body Scrub | 60 phút | 75 |

Bốn dịch vụ 60 phút được dùng trong các nhóm lựa chọn là: 1, 5, 7, 11.

---

## 4. Credit theo từng loại gói

Mô tả của các gói chia thành 3 loại, mỗi loại cách dùng credit khác nhau.

### Loại 1 — Gói nêu đích danh một liệu trình

Mỗi credit gắn đúng liệu trình đó, không đổi sang liệu trình khác.

| Gói | Credit |
|---|---|
| CR-06 Moonlit Reconnection | 2 buổi Couples Massage cho cả lần đặt (cho 2 người) |
| CR-08 Spice Garden Kitchen | 1 Herbal Foot Ritual (45 phút) mỗi khách |
| CR-09 Breath & Balance Yoga | 1 Stretch & Wellness Massage (45 phút) mỗi khách |
| CR-15 Wholesome Table Nutrition | 1 Stretch & Wellness Massage (45 phút) mỗi khách, tối đa 4 khách |
| CR-10 Balinese Heritage Spa | 1 Balinese Massage (90 phút) và 1 Balinese Body Scrub (60 phút) mỗi khách, hai hạn mức riêng |
| FS-04 Total Ease, FS-05 Linger Longer | 1 Head, Neck & Shoulder Massage (30 phút) mỗi khách mỗi đêm |

### Loại 2 — Gói nêu "spa treatment 60 phút" chung chung

Khách chọn 1 trong các liệu trình 60 phút (nhóm "A": Aromatherapy, Radiance Renewal Facial, Couples Massage, Balinese Body Scrub), dùng chung một hạn mức.

| Gói | Credit |
|---|---|
| FS-02 Daily Spa Ritual | 1 buổi mỗi khách mỗi đêm (xem mục 5.1) |
| CR-07 Deep Rest Sleep | 1 buổi "relaxation" 60 phút mỗi khách |
| CR-11 Reset & Replenish | 2 buổi mỗi khách |
| CR-12 Sea Breeze Renewal | 1 buổi "afternoon spa ritual" mỗi khách |
| CR-14 Family Roots & Nature | 1 buổi mỗi người lớn đăng ký (xem mục 7) |
| CR-16 Milestone Celebration | 2 buổi cố định cho khách danh dự |
| CR-18 Presidential Sanctuary | 2 buổi mỗi khách, tối đa 4 khách (xem mục 5.2) |

CR-07 và CR-12 giữ nguyên danh sách cả 4 liệu trình, theo quyết định của người phụ trách, dù mô tả chỉ nói "relaxation" và "afternoon spa ritual".

### Loại 3 — Gói nêu một nhóm liệu trình (massage)

Khách chọn trong các massage 60 phút: Aromatherapy Massage và Couples Massage (nhóm "A"), không có facial hay scrub.

| Gói | Credit |
|---|---|
| CR-13 Vital Energy Active | 1 "recovery massage" mỗi khách |
| CR-17 Ayurveda-Inspired Balance | 2 "warm-oil massage" mỗi khách, tối đa 4 khách |

---

## 5. Giới hạn số khách được tính credit (vấn đề 2)

Mô tả gói luôn ghi số khách được hưởng. Hệ thống nay chỉ nhân với số khách đó, phần dư không được thêm buổi. Credit vẫn dùng chung cả phòng, ví dụ CR-15 với 6 khách trong villa chỉ có 4 buổi chung.

### 5.1. Gói 2, 4, 5 (tính theo khách × đêm)

Mô tả ghi "2 khách (4 khách ở Presidential Royal Villa)". Số khách được tính là số nhỏ hơn giữa số khách đặt phòng và số khách được hưởng theo loại villa.

| Loại villa | Số khách được hưởng |
|---|---|
| Villa thường (mọi loại trừ Presidential) | 2 |
| Presidential Royal Villa | 4 |

Ví dụ FS-02: 3 khách ở 3 đêm trong villa thường được 2 × 3 = 6 buổi (trước đây 9). Presidential 4 khách ở 3 đêm vẫn được 12 buổi.

Số khách được hưởng lưu trong bảng riêng của M3 `spa_villa_guest_allowance` (khối `[S15]`), không viết cứng trong code. Villa chưa có dòng trong bảng được tính 2 khách. Giới hạn này chỉ áp cho dòng `PER_GUEST_NIGHT`.

### 5.2. CR-15, CR-17, CR-18

Ba gói này ghi "tối đa 4 khách" nhưng villa của gói chứa 6, 8, 10 khách, nên trước đây cho dư credit.

| Gói | Credit mỗi khách | Sức chứa villa | Trước đây | Hiện tại |
|---|---|---|---|---|
| CR-15 | 1 | 6 | 6 buổi | 4 buổi |
| CR-17 | 2 | 8 | 16 buổi | 8 buổi |
| CR-18 | 2 | 10 | 20 buổi | 8 buổi |

Giới hạn lưu ở cột `package_spa_inclusion.max_guests` (khối `[S16]`), bằng 4 cho các dòng của gói 15, 17, 18. Để trống nghĩa là không giới hạn. Đặt ít hơn 4 khách thì tính theo số khách thật.

### 5.3. Các gói khác

CR-06 đến CR-14 và CR-16 không cần giới hạn số khách, vì mỗi gói chỉ bán cho một loại villa có sức chứa khớp số khách mô tả, hoặc credit cố định cả lần đặt.

---

## 6. Phân tích tỷ lệ giá trị spa trên giá gói

Tính theo giá niêm yết, số khách theo mô tả gói, mỗi buổi tính theo liệu trình đắt nhất mà khách được chọn trong gói. Đây là ước lượng để so sánh, không phải lợi nhuận thật vì chi phí thật của spa thấp hơn giá bán.

| Gói | Giá trị spa (USD) | Giá gói (USD) | Tỷ lệ |
|---|---|---|---|
| CR-16 | 180 | 2.820 | 6% |
| CR-08 | 110 | 1.540 | 7% |
| CR-09, CR-15 | 140–280 | 1.400 / 3.190 | 9–10% |
| CR-11 | 360 | 3.200 | 11% |
| CR-13, 14, 06, 07, 12, 17 | 180–720 | 980–3.750 | 14–19% |
| CR-10 (gói chủ đề spa) | 360 | 1.440 | 25% |
| FS-04, FS-05 | 90 mỗi đêm | 590 / 420 | 15% / 21% |
| FS-02 | 180 mỗi đêm | 430 mỗi đêm | 42% |

Các gói CR nằm ở mức 6–25% giá gói nên giữ nguyên. FS-02 có tỷ lệ cao nhất vì là gói "spa mỗi ngày"; chỉ giới hạn số khách, giữ nguyên "1 buổi mỗi khách mỗi đêm" như mô tả (đã cân nhắc thêm giới hạn số đêm có credit nhưng không áp dụng).

---

## 7. Các gói đặc biệt và điểm còn tồn tại

- **CR-06 Moonlit:** 2 buổi Couples Massage cố định cho cả lần đặt, đúng cho 2 người (mỗi người một buổi, mỗi buổi 1 credit).
- **CR-10 Balinese Heritage:** hai dịch vụ khác loại (massage 90 phút và scrub 60 phút), mỗi loại hạn mức riêng, không đổi lẫn.
- **CR-16 Milestone:** 2 buổi cố định cho khách danh dự, bất kể số khách (tối đa 8 khách).
- **CR-07 và CR-12:** giữ cả 4 liệu trình (có Body Scrub) theo quyết định của người phụ trách.
- **CR-14 Family Roots:** mô tả ghi "mỗi người lớn đăng ký" nhưng hệ thống nhân theo tổng số khách (`guest_count`), có thể gồm trẻ em. Chưa xử lý; cần hỏi người phụ trách phần đặt phòng (Module 2) xem `guest_count` có gồm trẻ em không.
- **FS-04 Total Ease:** là gói trọn bữa nhưng vẫn có một dòng spa 30 phút. Giữ nguyên, chỉ áp giới hạn số khách.
- **Buổi trả tiền:** luật M3-018 vẫn giữ nguyên, không cho đặt buổi trả tiền khi dịch vụ đó còn credit trong gói.
- **Giới hạn số buổi mỗi người mỗi ngày:** đã cân nhắc rồi quyết định không làm vì không sát thực tế và phải thêm nhiều thứ không cần thiết.

---

## 8. Chặn đặt spa ở ngày check-out

- **Vấn đề:** code chỉ chặn ngày sau ngày check-out nên ngày check-out vẫn đặt được ở mọi khung giờ, kể cả buổi tối khi khách đã rời villa, trong khi credit tính theo đêm.
- **Quy ước mới:** khách và lễ tân chỉ đặt spa từ ngày check-in đến ngày trước ngày check-out. Kỳ lưu trú 28/10 – 03/11 đặt được từ 28/10 đến 02/11 (6 ngày cho 6 đêm). Lưu trú 1 đêm thì đặt được đúng ngày check-in.
- **Cách làm:** thêm `ActiveStay.lastSpaDay()` (ngày trước check-out, không sớm hơn check-in). Các nơi kiểm tra ngày, thanh chọn ngày, gợi ý ngày trống và ô chọn ngày của lễ tân đều dùng ngày này. Đặt vào ngày check-out báo lỗi M3-002. Dòng "Lưu trú 28/10 – 03/11" trên trang vẫn hiện đủ.
- **Không đổi DB.**

---

## 9. Cải thiện trải nghiệm: gợi ý liệu trình còn buổi trong gói

### 9.1. Dòng xanh ở danh sách liệu trình

Trên màn hình **Spa & Trị liệu** (`/spa-services`), liệu trình nào đang còn buổi miễn phí trong gói của phòng sẽ hiện thêm một dòng chữ xanh lá ngay trong thẻ liệu trình: **"Đề xuất vì còn số buổi trong gói"** (tiếng Anh: "Recommended: sessions left in your package"). Nhờ đó khách nhìn là biết liệu trình nào đang được miễn phí.

**Khi nào hiện dòng này:**
- Khách đã đăng nhập, đang lưu trú (đã check-in) và kỳ lưu trú vẫn còn ngày đặt được (theo mục 8).
- Phòng còn credit **và** chính liệu trình đó còn hạn mức trong gói (cùng điều kiện để đặt bằng credit ở trang đặt lịch).
- Credit dùng chung cả phòng nên mọi người trong phòng cùng thấy đúng một tập liệu trình.

**Khi nào không hiện:** khách chưa đăng nhập, tài khoản nhân viên, khách chưa check-in, phòng hết credit, liệu trình đã hết hạn mức, hoặc kỳ lưu trú không còn ngày đặt được. Khi đó trang hiển thị như cũ, không báo lỗi. Lỗi khi đọc dữ liệu credit cũng chỉ làm mất phần gợi ý, không làm hỏng trang công khai.

**Cách làm:**
- `SpaCatalogServlet` lấy trang đặt lịch của khách (`getBookingPage`) và gom mã các liệu trình có cờ `includedAvailable`, đặt vào thuộc tính `includedServiceIds`; hàm gom là phương thức tĩnh `includedServiceIds(SpaBookingPageResponse)` để kiểm thử.
- `spa-services.jsp` thêm dòng chữ dùng lớp CSS sẵn có `gh-included-note` (màu xanh `--gh-ok`, giống dòng "Còn buổi miễn phí trong gói" ở trang đặt lịch).
- Khóa i18n mới `services.includedRecommend` ở cả `spa.properties` (VI) và `spa_en.properties` (EN).
- Không đổi DB, không đổi cách tính credit.

### 9.2. Ghi chú cạnh "Giá buổi trả phí" ở trang chi tiết

Ở trang chi tiết liệu trình (`/spa-services/detail`), dòng **"Giá buổi trả phí"** (ví dụ `$55.00`) có thêm một ghi chú nhỏ màu xanh lá ngay sau giá tiền khi liệu trình còn buổi miễn phí trong gói: **"(đang còn buổi miễn phí, hiện tại không cần thanh toán)"** (tiếng Anh: "(a free package session is still available, no payment needed right now)").

- **Còn credit** (cùng điều kiện với dòng xanh ở mục 9.1: đã đăng nhập, đã check-in, kỳ lưu trú còn ngày đặt được, phòng còn credit và liệu trình còn hạn mức): hiện ghi chú sau giá.
- **Hết credit** (phòng hết credit hoặc liệu trình đã hết hạn mức), chưa đăng nhập, tài khoản nhân viên, chưa check-in, hoặc kỳ lưu trú hết ngày đặt: giữ nguyên, chỉ hiện giá như cũ.
- Giá vẫn được hiển thị đầy đủ vì khi hết credit khách vẫn đặt được bằng giá trả phí (theo quy tắc M3-018, khi liệu trình còn credit thì không đặt trả phí).

**Cách làm:**
- `SpaCatalogServlet` đặt thuộc tính `includedServiceIds` cho cả trang danh sách lẫn trang chi tiết (dùng chung một hàm tính, không thêm truy vấn mới).
- `spa-service-detail.jsp` thêm ghi chú sau `item.priceLabel` khi `includedServiceIds` chứa mã liệu trình; dùng lại lớp CSS `gh-included-note` kèm `gh-small`, không thêm CSS mới.
- Khóa i18n mới `detail.includedNoPay` ở cả `spa.properties` (VI) và `spa_en.properties` (EN).
- Không đổi DB, không đổi cách tính credit.

### 9.3. Thẻ "Buổi trong gói của phòng" ở trang chọn liệu trình

Đầu trang **Spa & Trị liệu** (`/spa-services`) có thêm thẻ **"Buổi trong gói của phòng"**, giống hệt thẻ ở trang đặt lịch: số buổi còn lại / tổng số buổi (ví dụ `2 / 2 còn lại`), dãy thanh nhỏ (thanh đậm là buổi còn, thanh nhạt là buổi đã dùng) và ngày lưu trú. Nhờ đó khách vừa chọn liệu trình vừa theo dõi được số buổi còn lại của cả phòng.

- **Khi nào hiện:** khách đã đăng nhập, đang lưu trú (đã check-in) và gói có buổi spa (tổng số buổi lớn hơn 0). Thẻ vẫn hiện khi đã hết buổi (ví dụ `0 / 12 còn lại`).
- **Khi nào không hiện:** chưa đăng nhập, tài khoản nhân viên, chưa check-in, lỗi đọc dữ liệu hoặc gói không có buổi spa. Khi đó trang giữ bố cục một cột như cũ.
- Số buổi là số của cả phòng (dùng chung theo quy tắc credit), nên mọi người trong phòng thấy cùng một số.

**Cách làm:**
- `SpaCatalogServlet` lấy trang đặt lịch của khách một lần (`stayPage`), dùng cho cả tập `includedServiceIds` lẫn thuộc tính mới `spaCredit`; không thêm truy vấn mới.
- `spa-services.jsp` thêm thẻ vào phần đầu trang (dùng lại lớp CSS `gh-credit`, `gh-dots`, `gh-dot`) và chuyển phần đầu sang hai cột khi có thẻ.
- Dùng lại khóa i18n `booking.creditLabel`, `booking.creditOf`, `common.stay` nên không thêm khóa mới.
- Không đổi DB, không đổi cách tính credit.

## 10. Danh sách thay đổi

### 10.1. Cơ sở dữ liệu (`03-Design/Database/resort.sql`, tất cả chạy lại được)

| Khối | Nội dung |
|---|---|
| Seed `package_spa_inclusion` | Thêm 17 dòng (id 24–40) cho liệu trình 60 phút còn thiếu; chuyển dòng Aromatherapy của CR-07, CR-13, CR-17 vào nhóm "A" |
| `[S14]` | Với DB đã có dữ liệu: cập nhật nhóm "A" và thêm các dòng còn thiếu, không tạo dòng trùng |
| `[S15]` | Tạo bảng `spa_villa_guest_allowance` (số khách được hưởng theo loại villa: 2, riêng Presidential 4) |
| `[S16]` | Thêm cột `package_spa_inclusion.max_guests`, đặt 4 cho gói 15, 17, 18 |
| `[S10]` | (có từ trước mục này) Thêm cột `quantity_scope` và `choice_group` cho `package_spa_inclusion` |

**Lưu ý về nhãn khối (kiểm tra ngày 1/11).** Trong `resort.sql` các nhãn `[S9]` và `[S14]` được dùng hai lần: `[S9]` ở khối M1 (ảnh dịch vụ spa) và khối M3 (ràng buộc và chỉ mục của `spa_session`); `[S14]` ở khối M2 (VNPay Sandbox, đầu phần đồng bộ) và khối M3 (dòng gói spa 60 phút, gần cuối file). Khối `max_guests` cũng xuất hiện hai lần với cùng nội dung (`[S16]` của M3 và `SYNC [S16]` ở cuối file), chạy lại không hại vì cùng idempotent. Khi chạy riêng lẻ trên DB đã có dữ liệu, tìm khối theo dòng chú thích có chữ **"M3 —"** chứ không chỉ theo số.

### 10.2. Code (`05-Development/TheGrandHeaven-Merged`)

- `service/impl/PackageCredits.java`: tính hạn mức theo số khách được hưởng và `max_guests`.
- `dto/response/SpaInclusion.java`: thêm trường `maxGuests`.
- `spa/support/dao/RetreatPackageDaoImpl.java`: đọc cột `max_guests`.
- `spa/support/dao/ActiveStay.java` và `RoomBookingDaoImpl.java`: thêm số khách được hưởng theo loại villa; thêm `lastSpaDay()`.
- `dto/response/LockedStay.java` và `dao/impl/SpaResourceLockDaoImpl.java`: truyền số khách được hưởng xuống bước đặt có khóa.
- `service/impl/SpaSessionServiceImpl.java`, `SpaBookingEngine.java`, `ReceptionSpaServiceImpl.java`: dùng số khách được hưởng; trang khách và lễ tân dùng `lastSpaDay()`.
- `service/impl/SpaTimeRules.java`, `controller/spa/ScheduleSpaSessionServlet.java`, `dto/response/SpaBookingPageResponse.java`, `ReceptionStayPageResponse.java`, `web/views/spa/reception-spa.jsp`: chặn ngày check-out.
- `controller/spa/SpaCatalogServlet.java`, `web/views/spa/spa-services.jsp`, `i18n/spa.properties`, `i18n/spa_en.properties`: dòng gợi ý "Đề xuất vì còn số buổi trong gói" (mục 9.1).
- `controller/spa/SpaCatalogServlet.java`, `web/views/spa/spa-service-detail.jsp`, `i18n/spa.properties`, `i18n/spa_en.properties`: ghi chú "(đang còn buổi miễn phí, hiện tại không cần thanh toán)" cạnh giá ở trang chi tiết (mục 9.2).
- `controller/spa/SpaCatalogServlet.java`, `web/views/spa/spa-services.jsp`: thẻ "Buổi trong gói của phòng" ở đầu trang chọn liệu trình (mục 9.3).

### 10.3. Test

- `PackageCreditsTest`: thêm các trường hợp giới hạn số khách theo villa, `max_guests`, và các phạm vi khác không bị giới hạn.
- `PackageSpaSeedTest` (mới): đọc `resort.sql` và kiểm tra mỗi nhóm lựa chọn chỉ chứa dịch vụ cùng thời lượng (bỏ qua nếu không tìm thấy file SQL).
- `ActiveStayTest` (mới): kiểm tra `lastSpaDay()`.
- `SpaCatalogServletTest` (mới): kiểm tra tập liệu trình được đánh dấu (chỉ liệu trình còn đặt được bằng credit, rỗng khi kỳ lưu trú hết ngày đặt hoặc chưa có trang đặt lịch).
- `SpaSessionServiceImplTest`: sửa 1 test cũ, thêm test ngày check-out bị chặn.
- Kết quả trong môi trường kiểm thử lúc viết mục này: 99/99 test của M3 đạt (số liệu hiện tại xem mục 15.6); hai trang `spa-services.jsp` và `spa-service-detail.jsp` biên dịch JSP không lỗi. Mục 9.2 dùng chung hàm tính của mục 9.1 nên đã được `SpaCatalogServletTest` bao phủ; thẻ ở mục 9.3 chỉ lấy lại số liệu của trang đặt lịch (đã có test) nên chỉ kiểm tra bằng biên dịch JSP.

---

## 11. Việc cần làm sau khi pull

1. Pull trước khi commit, vì Minh cũng sửa `resort.sql`.
2. Chạy các khối `[S14]`, `[S15]`, `[S16]` của M3 trong `resort.sql` (nhãn `[S14]` còn trùng với khối của M2, xem lưu ý ở mục 10.1) trên SQL Server của từng máy. Thiếu `[S15]` hoặc `[S16]` thì trang đặt spa báo lỗi vì code đọc bảng và cột mới.
3. Chọn **Clean and Build** trong NetBeans (Shift+F11) trước khi chạy, rồi chạy lại bộ test M3. Nếu chỉ Run, bản biên dịch cũ có thể gây lỗi `NoSuchMethodError` ở trang đặt spa.
4. Kiểm tra nhanh: thanh chọn ngày không còn ngày check-out, số buổi trong gói khớp quy ước (ví dụ FS-02, 2 khách, 6 đêm là 12 buổi), trang Spa & Trị liệu hiện dòng xanh "Đề xuất vì còn số buổi trong gói" ở các liệu trình còn credit, và trang chi tiết của các liệu trình đó hiện ghi chú "(đang còn buổi miễn phí, hiện tại không cần thanh toán)" sau giá (liệu trình hết credit thì chỉ hiện giá), và đầu trang Spa & Trị liệu có thẻ "Buổi trong gói của phòng" với số buổi còn lại khớp với trang đặt lịch.
5. Báo nhóm biết `resort.sql` có thêm 3 khối migrate. Các thay đổi còn lại chỉ nằm ở file M3.

---

## 12. Ngoài phạm vi credit: giao diện tài khoản Therapist

Trang của Therapist (`/spa/therapist/schedule` và `/spa/therapist/session`) chuyển sang cùng khung với phần Lễ tân đã thống nhất: sidebar tối bên trái (thương hiệu, "Vận hành nhân viên", nhãn "Không gian Trị liệu viên", nhãn "Đang ca làm", hai tab "Lịch trị liệu" và "Dịch vụ spa", thẻ "Cơ sở" có ngày hôm nay, tên và vai trò người dùng) cùng thanh trên trắng (breadcrumb, ngày, nút EN/VIE, Đăng xuất). Chữ và tab ở sidebar lớn hơn khung Lễ tân một chút (thương hiệu 22px thay vì 18,5px, tab cao 46px chữ 15px thay vì 35px chữ 12px).

Khung này là của Module 3 và không dùng chung `rc-top.jspf` của Lễ tân, nên không đụng tới file của Module 1 và 2. Fragment có `pageEncoding="UTF-8"` riêng nên không dính lỗi chữ bị vỡ (`Báº£ng Ä‘iá»u khiá»ƒn`) khi include tĩnh.

Hiệu ứng, dùng lại token và easing sẵn có của Module 3 (`--gh-ease`), tự tắt khi người dùng bật `prefers-reduced-motion`:

- Chuyển trang: sidebar và thanh trên đứng yên (View Transitions, `view-transition-name`), chỉ phần nội dung mờ ra rồi hiện dần. Trình duyệt chưa hỗ trợ thì nội dung mờ đi khoảng 0,17 giây trước khi chuyển và hiện dần ở trang mới.
- Tab ở sidebar: nền và màu đổi mượt khi rê chuột, tab dịch nhẹ sang phải.
- Thẻ thống kê và từng buổi trị liệu: hiện lần lượt khi mở trang, nổi nhẹ khi rê chuột.
- Nút EN/VIE vẫn dùng cơ chế đổi ngôn ngữ của Module 3 (giữ vị trí cuộn).

File thay đổi (đều trong `05-Development/TheGrandHeaven-Merged`):

| File | Thay đổi |
|---|---|
| `web/views/spa/includes/staff-head.jspf`, `staff-top.jspf`, `staff-bottom.jspf` | Mới: font, CSS, sidebar, thanh trên, đóng khung và script ngày |
| `web/assets/css/gh-spa-staff.css` | Mới: kiểu của khung và hiệu ứng |
| `web/views/spa/therapist-schedule.jsp`, `session-detail.jsp` | Dùng khung mới thay cho header và footer của khách |
| `web/views/spa/spa-services.jsp`, `spa-service-detail.jsp` | Với Therapist thì dùng khung mới (hero chữ, không ảnh); với vai trò khác giữ nguyên |
| `spa.properties`, `spa_en.properties` | Thêm 6 khoá `staff.*` (hai file khớp nhau) |

Tab "Dịch vụ spa" cũng nằm trong khung này: Therapist bấm vào thì danh sách liệu trình (`/spa-services`) và trang chi tiết liệu trình (`/spa-services/detail`) hiện ngay trong sidebar, không chuyển sang giao diện khách. Khách và các vai trò khác vẫn thấy giao diện cũ (header trên cùng, ảnh hero, thẻ credit). Hai trang này chọn khung theo `spaUser.therapist`, và nút đặt lịch vốn chỉ hiện với khách nên Therapist không thấy.

Hai trang Therapist (lịch và chi tiết buổi) không còn footer chung, giống các trang Lễ tân.

Từ ngày 31/10 khung này còn được Admin dùng trong chế độ nhúng (`?embed=admin`) và từ 1/11 Therapist xem chi tiết mọi buổi được phân công, không chỉ buổi hôm nay; xem mục 15.3 và 15.4.

---

## 13. Tài khoản có nhiều phòng Checked-In: chọn phòng trước khi đặt spa

### 13.1. Vấn đề

Một tài khoản có thể đặt nhiều phòng (nhiều gói), và có thể cùng lúc có từ hai phòng Checked-In (là người đặt hoặc thành viên đã gắn). Trước đây `findActiveStayForGuest` chỉ trả MỘT phòng (`TOP 1`, nhận phòng gần nhất), nên khách bị đặt spa vào phòng đó mà không được chọn, không biết mình đang dùng số buổi của phòng nào, và phòng còn lại không đặt được từ phía khách. Hạn mức, buổi đã dùng và dòng phí vốn đã khóa theo `room_booking_id` (ADR-M3-007), nên lỗi chỉ nằm ở bước chọn phòng, không đổi DB.

### 13.2. Cách làm

Đơn vị chọn là **phòng** (`room_booking`), không phải gói hay booking, vì trạng thái Checked-In, hạn mức và dòng phí đều tính theo phòng; một booking có thể có nhiều phòng và hai phòng cùng gói vẫn có hạn mức khác nhau (số khách được phủ theo loại villa).

- Khách có **từ 2 phòng Checked-In trở lên** thì các đường vào `/spa/schedule` ("Spa & Trị liệu"), `/spa-services` và `/spa-services/detail` chuyển sang màn **`/spa/stays`** (Chọn phòng để đặt spa) trước.
- Mỗi thẻ là một phòng, hiện đủ để so sánh: tên gói, villa, mã booking, kỳ lưu trú và số đêm, số khách, số buổi trong gói còn lại của CHÍNH phòng đó (kèm thanh chấm), từng liệu trình trong gói còn bao nhiêu, và số buổi spa đã đặt sắp tới.
- Chọn thẻ thì mọi bước sau chạy trên phòng đó qua tham số `stay` (xem liệu trình, chọn giờ, đặt trong gói, đặt trả phí, đổi, huỷ, xác nhận). Từ đó mỗi trang hiện thanh "Đang đặt cho Villa …" kèm nút **Đổi gói** để quay lại màn chọn.
- **Chỉ có 1 phòng** thì không hiện màn chọn: `/spa/stays` chuyển thẳng tới đích. **Không có phòng** thì về trang đặt lịch như cũ (M3-002).
- Sau khi chọn xong, `/spa/schedule?stay=…` và các link trong trang giữ tham số `stay`; mở hai tab cho hai phòng khác nhau không lẫn nhau vì không lưu lựa chọn trong session.

### 13.3. Độc lập dữ liệu giữa các phòng

- Hạn mức, buổi đã dùng, dấu xanh "còn buổi miễn phí" và thẻ credit tính theo phòng đang chọn.
- Danh sách "Lịch spa của tôi" ở trang đặt lịch chỉ gồm buổi của phòng đang chọn (`getMySessions` vẫn trả mọi buổi của người nhận).
- Đổi lịch và huỷ lấy phòng **từ chính buổi** (`spa_session.room_booking_id`), nên không cần chọn lại và buổi luôn ở đúng phòng của nó. Màn chọn giờ khi đổi lịch từ chối buổi thuộc phòng khác (M3-003).
- Dòng phí `Extra Spa Session` vẫn ghi vào folio của `room_booking` đã chọn (BR-07, không đổi).

### 13.4. Bảo mật (bổ sung cho ADR-M3-007)

`stay` chỉ là **lựa chọn** của khách, không bao giờ được tin. `SpaSessionServiceImpl.requireStay(guestProfileId, roomBookingId)` luôn kiểm tra phòng còn Checked-In và khách là người đặt hoặc thành viên (`isMemberOfStay`); sai thì ném M3-002, cùng mã với "không có phòng" nên không lộ phòng của người khác tồn tại hay không (chống IDOR). Tài khoản nhiều phòng mà không gửi `stay` thì ném mã mới **M3-019** ("Cần chọn phòng", HTTP 409) và servlet chuyển sang màn chọn. Đích sau khi chọn (`to=schedule|services|detail|start`) lấy từ danh sách cố định, mã dịch vụ ép về số nguyên, không nhận URL tuỳ ý (không open redirect).

### 13.5. File thay đổi (đều trong `05-Development/TheGrandHeaven-Merged`)

| File | Thay đổi |
|---|---|
| `spa/support/dao/RoomBookingDao`, `RoomBookingDaoImpl` | Thêm `findActiveStaysForGuest` (mọi phòng Checked-In của khách; `default` bọc hàm cũ để bản giả cũ vẫn chạy) |
| `spa/support/dao/RetreatPackageDao`, `RetreatPackageDaoImpl` | Thêm `findPackageName` (tên gói cho thẻ chọn phòng) |
| `dto/request/GuestSlotRequest`, `SpaBookingRequest`, `PaidSpaBookingRequest` | Thêm `roomBookingId` (constructor cũ giữ nguyên, = `null`) |
| `dto/response/SpaStayChoice` (mới), `SpaBookingPageResponse`, `SpaSessionResponse` | Thẻ chọn phòng; trang đặt lịch kèm phòng, mã booking, tên gói, số phòng; buổi kèm `roomBookingId` |
| `service/SpaSessionService`, `service/impl/SpaSessionServiceImpl` | `getBookingPage(guest, roomBookingId)`, `listStays`, `requireStay(guest, roomBookingId)`; đổi lịch lấy phòng từ buổi; tách `creditView` dùng chung |
| `controller/spa/SpaStaySelectServlet` (mới), `ScheduleSpaSessionServlet`, `RescheduleSpaSessionServlet`, `CancelSpaSessionServlet`, `SpaCatalogServlet`, `SpaServletSupport`, `SpaMessages` | Màn `/spa/stays`; truyền và chuyển tiếp `stay`; M3-019 → màn chọn |
| `web/views/spa/spa-stays.jsp`, `includes/stay-bar.jspf` (mới) | Màn chọn phòng; thanh "Đang đặt cho…" + nút Đổi gói |
| `spa-booking.jsp`, `spa-time-slot.jsp`, `spa-booking-confirmation.jsp`, `spa-services.jsp`, `spa-service-detail.jsp` | Gắn `stay` vào link / form; hiện thanh phòng đang đặt |
| `web/assets/css/gh-spa.css` | Kiểu `.gh-stays`, `.gh-stay*`, `.gh-staybar*` (cuối file) |
| `spa.properties`, `spa_en.properties` | Khóa `error.M3-019` và `stays.*` (hai file khớp nhau) |

Không đổi DB, `resort.sql`, `web.xml`, M1, M2, M4 (`ActiveStay` của M4 ở `dto/response` là lớp khác, không liên quan), M5 (`FolioCalculator`).

### 13.6. Test

`SpaSessionServiceImplTest` thêm 6 test: nhiều phòng mà chưa chọn → M3-019 ở mọi bước, hai phòng độc lập (đặt ở phòng này không làm đổi số buổi phòng kia), chống đặt vào phòng của người khác, `listStays`, đổi lịch lấy phòng từ buổi, danh sách buổi chỉ gồm phòng đang chọn. `SpaStaySelectServletTest` (mới, 3 test): đích sau khi chọn theo danh sách cố định, ký tự nối `?`/`&`, M3-019 có lời nhắn và HTTP 409. `SpaI18nTest.bundlesMatch` vẫn đạt với các khóa mới.

### 13.7. Việc cần làm sau khi pull

1. `git add` các file mới: `SpaStaySelectServlet.java`, `SpaStayChoice.java`, `spa-stays.jsp`, `stay-bar.jspf`, `SpaStaySelectServletTest.java`.
2. Clean and Build, chạy lại test, restart Tomcat, Ctrl+F5 (CSS mới).
3. Thử bằng tài khoản có hai đặt phòng cùng Checked-In: vào "Spa & Trị liệu" phải ra màn chọn phòng; chọn phòng A đặt một buổi, quay lại chọn phòng B thấy số buổi và lịch của B không đổi.
4. Báo nhóm: M3 thêm mã lỗi M3-019 và hàm DAO mới ở `spa/support/dao` (của M3). Các trang M1/M2 link tới `/spa-services` hoặc `/spa/schedule` không cần sửa (khách nhiều phòng sẽ được chuyển qua màn chọn); trang giới thiệu `/spa` vẫn công khai như cũ.

---

## 14. Phòng nhiều người: chọn người dùng liệu trình

### 14.1. Vấn đề

Một phòng có nhiều người dùng chung (người đặt phòng và các thành viên đã gắn phòng), nhưng trước đây buổi spa luôn gán cho chính hồ sơ khách đang đăng nhập. Hậu quả: không biết buổi đó dành cho ai; kiểm tra sức khỏe và chống chỉ định của therapist theo người nhận nên có thể sai người; chặn trùng giờ theo người nhận nên hai người cùng phòng đặt cùng giờ bị báo trùng dù là hai người khác nhau; và chỉ người nhận mới thấy, đổi, huỷ được buổi của mình.

### 14.2. Quyết định đã chốt

| Câu hỏi | Quyết định |
|---|---|
| Ai đặt cho ai | Mọi người trong phòng (người đặt phòng và thành viên) đặt hộ được cho bất kỳ ai trong CÙNG phòng |
| Người dùng liệu trình chưa có hồ sơ sức khỏe | Vẫn cho đặt, kèm cảnh báo mềm (không chặn) |
| Hạn mức buổi trong gói | Giữ nguyên là quỹ chung của phòng (không chia theo người) |

### 14.3. Cách làm

- Phòng có **từ 2 người trở lên**: sau khi chọn liệu trình và trước khi chọn giờ, khách vào màn **`/spa/members`** (Ai sẽ dùng liệu trình này?). Mỗi thẻ là một người: tên, nhãn "Bạn" / "Người cùng phòng" / "Người đặt phòng", số buổi sắp tới của người đó, và cảnh báo nếu chưa có hồ sơ sức khỏe thể chất. Nút "Đặt cho tôi" hoặc "Đặt hộ người này".
- Phòng **chỉ có 1 người**: bỏ qua bước này như cũ, không thêm click.
- Chọn xong, tham số `member` (mã hồ sơ khách của người dùng liệu trình) đi theo trang chọn giờ, form đặt, các link đổi ngày. Trang chọn giờ có thanh "Người dùng liệu trình: … · Đổi người", ô "Người dùng" ở phần tóm tắt, và các bước hiện thành 4 bước.
- Mọi đường vào chọn giờ (nút "Chọn giờ" trên trang đặt lịch, nút "Đặt lịch" ở chi tiết dịch vụ, gõ thẳng URL) mà thiếu `member` trong phòng nhiều người đều được chuyển sang `/spa/members`; server không tự gán cho người đăng nhập.
- **Đổi giờ** giữ nguyên người dùng liệu trình của buổi (người đổi không chọn lại); thanh hiện tên người đó nhưng không có nút "Đổi người".
- Trang đặt lịch liệt kê lịch của **cả phòng** (gộp lịch từng người), mỗi buổi ghi "Dành cho …"; thành viên nào trong phòng cũng đổi giờ / huỷ được buổi của nhau (còn hơn 24 giờ, Q10). Trang xác nhận có dòng "Người dùng liệu trình". Màn chọn phòng đếm buổi sắp tới của cả phòng.

### 14.4. Cái gì tính theo người nhận, cái gì theo phòng

- **Theo người nhận:** hồ sơ sức khỏe mà therapist thấy (`recipient_guest_profile_id`, không đổi), chặn trùng giờ của một người (`existsOverlapForRecipient`), tìm slot cho đúng người.
- **Theo phòng (`room_booking`):** quỹ buổi trong gói, số buổi đã dùng, dòng phí vào folio, khóa theo thứ tự BR-01. Đặt cho ai cũng trừ vào cùng một quỹ.
- **Người thao tác** vẫn là tài khoản đăng nhập: `actorAccountId` ghi vào `audit_log`, nên biết ai đặt hộ ai.

### 14.5. Bảo mật

- `member` chỉ là **lựa chọn**, không bao giờ được tin. `SpaSessionServiceImpl.recipientOf` kiểm tra người đó là người đặt hoặc thành viên của đúng phòng đang đặt (`isMemberOfStay`); sai thì ném **M3-014** (đã có sẵn, dùng chung với lễ tân), không tìm slot, không ghi gì. Thành viên của phòng khác (kể cả cùng tài khoản đặt phòng khác) cũng bị chặn.
- Xem / đổi / huỷ buổi: `findSessionForMember` chấp nhận khi khách là người nhận hoặc là thành viên của phòng có buổi; người ngoài phòng nhận **M3-003** như "buổi không tồn tại" (không lộ buổi có thật hay không). Engine vẫn tự kiểm tra buổi thuộc về người nhận dưới khóa khi huỷ / đổi (service truyền hồ sơ người nhận của buổi).
- Cảnh báo sức khỏe chỉ là **cờ "chưa có hồ sơ thể chất đã chia sẻ"** (`HealthProfileDao.countSharedPhysical` chỉ đếm hồ sơ `PHYSICAL_CONDITION` đã đồng ý, chưa xóa); không bao giờ trả tên bệnh, mức độ hay ghi chú cho người đặt hộ (BR-03). Dị ứng thực phẩm, hồ sơ chưa đồng ý và hồ sơ đã xóa không tính.
- Đích sau khi chọn người là trang chọn giờ cố định (mã dịch vụ và phòng ép về số, chế độ chỉ `PAID` / `INCLUDED`), không nhận URL từ request.

### 14.6. File thay đổi (đều trong `05-Development/TheGrandHeaven-Merged`)

| File | Thay đổi |
|---|---|
| `spa/support/dao/HealthProfileDao`, `HealthProfileDaoImpl` | Thêm `countSharedPhysical` (chỉ đếm; `default` trả 1 nên bản giả cũ vẫn chạy) |
| `dto/request/GuestSlotRequest`, `SpaBookingRequest`, `PaidSpaBookingRequest` | Thêm `recipientGuestProfileId` (constructor cũ giữ nguyên, = `null` = chính khách) |
| `dto/response/SpaMemberChoice` (mới), `SpaSessionResponse`, `SpaBookingPageResponse` | Thẻ chọn người; buổi kèm người dùng liệu trình; trang đặt lịch kèm `memberCount` / `isMultiMember()` |
| `service/SpaSessionService`, `service/impl/SpaSessionServiceImpl`, `SpaMapper`, `SpaServiceFactory` | `listMembers`; `recipientOf`, `findSessionForMember`; đặt / tìm slot / đổi / huỷ / xem theo người nhận + thành viên; lịch cả phòng; nối `HealthProfileDao` vào service |
| `controller/spa/SpaMemberSelectServlet` (mới), `ScheduleSpaSessionServlet`, `CancelSpaSessionServlet`, `SpaServletSupport` | Màn `/spa/members`; truyền `member`; M3-014 → chọn lại người |
| `web/views/spa/spa-members.jsp` (mới), `spa-time-slot.jsp`, `spa-booking.jsp`, `spa-booking-confirmation.jsp` | Màn chọn người; thanh + tóm tắt người dùng liệu trình; "Dành cho …"; 4 bước |
| `web/assets/css/gh-spa.css` | `.gh-people`, `.gh-person` (cuối file; dùng lại `.gh-stay`) |
| `spa.properties`, `spa_en.properties` | Khóa `members.*`, `steps.who`, `booking.forWho`, `booking.mineNoteRoom` (hai file khớp nhau) |

Phần 14.1–14.8 không đổi DB, `resort.sql`, `web.xml`, M1, M2, M4, M5 (mục 14.9 thêm một cột cho `spa_session`, có script riêng). Lưu ý: `HealthProfileDao` ở `spa/support/dao` là bản tạm của M3; khi merge vào `dao.HealthProfileDao` của M1 thì mang theo hàm `countSharedPhysical`.

### 14.7. Test

`SpaSessionServiceImplTest` thêm 7 test: đặt hộ (người nhận đúng, actor đúng, mặc định là chính mình), người nhận ngoài phòng bị M3-014 ở mọi bước, quỹ buổi dùng chung, trùng giờ tính theo người nhận, thành viên đổi / huỷ / xem buổi của nhau còn người ngoài phòng nhận M3-003, trang đặt lịch liệt kê cả phòng kèm tên, `listMembers` (thứ tự, cờ thiếu hồ sơ, phòng khác, M3-019). Bốn test cũ dùng "người ngoài phòng" thay cho "thành viên khác" vì quyền đã mở rộng cho cả phòng. `SpaMemberSelectServletTest` (mới, 3 test): đích chọn giờ cố định, tra người được chọn trong phòng, M3-014 có lời nhắn và HTTP 409.

### 14.8. Việc cần làm sau khi pull

1. `git add` các file mới: `SpaMemberSelectServlet.java`, `SpaMemberChoice.java`, `spa-members.jsp`, `SpaMemberSelectServletTest.java`.
2. Clean and Build, chạy lại test, restart Tomcat, Ctrl+F5 (CSS mới).
3. Thử với phòng có từ 2 người (người đặt phòng + 1 thành viên đã gắn): bấm "Chọn giờ" một liệu trình phải ra màn chọn người; đặt hộ thành viên, đăng nhập bằng tài khoản thành viên thấy buổi đó ghi "Dành cho …" và huỷ / đổi được; người chưa có hồ sơ sức khỏe thấy cảnh báo vàng nhưng vẫn đặt được.
4. Báo nhóm: không đổi mã lỗi (dùng M3-014 có sẵn); M1 nên biết `countSharedPhysical` khi gộp `HealthProfileDao`.

### 14.9. Khách lưu trú chỉ có tên (không tài khoản)

**Vấn đề.** Booking GH-000004 có hai khách "Caseoh Mr" và "John Cena" nhưng cả hai không có tài khoản. Tên khách nằm ở hai chỗ của M2: `booking.guest_details` (chuỗi "Guest n: …" nhập ở bước Details) và `residence_declaration` (bản khai lưu trú lúc check-in). `room_booking_member` chỉ có dòng khi một tài khoản thật tự gắn vào phòng. Trước 14.9, M3 chỉ coi người đặt phòng và `room_booking_member` là người trong phòng, nên phòng này chỉ có 1 người và bước chọn người dùng bị bỏ qua.

**Quyết định.** Lấy danh sách từ `residence_declaration`, không parse `guest_details`. Check-in của M2 chặn tới khi khai đủ `guest_count` người nên phòng Checked-In luôn có đủ khách; mỗi dòng có `declaration_id` ổn định; M3 chỉ đọc id và tên, không đụng số giấy tờ hay quốc tịch.

**Cách làm.**

- Cột mới `spa_session.recipient_declaration_id` (nullable, FK tới `residence_declaration`). Mỗi buổi có đúng MỘT trong hai cột `recipient_guest_profile_id` (tài khoản) hoặc `recipient_declaration_id` (khách chỉ có tên); ràng buộc CHECK giữ điều đó. Script: khối `SYNC [S19]` ở cuối `resort.sql` (không có file migration riêng theo quy ước nhóm; chạy được nhiều lần).
- Trong code, người dùng liệu trình là một **khoá số nguyên** (`spa/support/RecipientKey`): dương = `guest_profile_id`, âm = `-declaration_id`. Tham số `member` có thể âm. Nhờ vậy tìm slot, chặn trùng giờ, đổi lịch, hủy dùng chung một đường; chỉ DAO tách khoá thành hai cột.
- Danh sách ở màn `/spa/members`: người đặt, thành viên, rồi các khách đã khai. Dòng khai báo trùng tên với một tài khoản trong phòng (bỏ danh xưng, bỏ dấu, không phân biệt thứ tự từ, xem `PersonNames`) bị bỏ để không lặp một người; ưu tiên tài khoản vì có hồ sơ sức khỏe.
- Thẻ khách chỉ có tên ghi "Khách lưu trú · chưa có tài khoản" và luôn có cảnh báo vàng riêng (không có hồ sơ sức khỏe trên hệ thống, hãy báo trực tiếp với therapist hoặc lễ tân). Vẫn đặt được.
- Chặn trùng giờ tính riêng theo `recipient_declaration_id`, không ảnh hưởng lịch tài khoản hay khách khác. Khách này không có `guest_profile` để khóa; `room_booking` đã bị khóa ở bước 1 và mọi buổi của người đó thuộc cùng phòng nên các lần đặt vẫn tuần tự.
- Quỹ buổi trong gói vẫn dùng chung cả phòng. Người thao tác vẫn là tài khoản đăng nhập (audit_log).
- Therapist và lễ tân thấy tên khách từ bản khai (đổi `JOIN` thành `LEFT JOIN`). Hồ sơ sức khỏe join theo `recipient_guest_profile_id` (NULL với khách này) nên therapist không thấy hồ sơ của ai khác trong buổi này.

**Bảo mật.** Khoá âm cũng chỉ là lựa chọn: `recipientOf` kiểm tra bản khai thuộc đúng phòng đang đặt (`isDeclaredGuest`), sai thì M3-014 (không tìm slot, không ghi). Người ngoài phòng vẫn nhận M3-003 khi xem, đổi, hủy.

**Giới hạn đã biết.**

- ~~Lễ tân (`/spa/reception`) vẫn chỉ đặt hộ cho tài khoản trong phòng.~~ Đã đổi ngày 1/11: lễ tân đặt được cho mọi người đang ở phòng, kể cả khách chỉ có tên (xem mục 15.1).
- Bản khai gồm cả trẻ em; M3 không lọc theo tuổi.
- Hai khách khác nhau mà trùng tên sẽ hiện thành hai thẻ giống nhau (khử trùng lặp chỉ áp dụng giữa khách khai báo và tài khoản).
- Sau check-in không xóa được bản khai (M2 chỉ cho xóa trước check-in) nên khóa ngoại không bị vướng.

**File thay đổi.**

| File | Thay đổi |
|---|---|
| `spa/support/RecipientKey` (mới) | Khoá người dùng liệu trình, ghép / tách hai cột |
| `spa/support/dao/DeclaredGuest` (mới), `RoomBookingDao`, `RoomBookingDaoImpl` | `findDeclaredGuests`, `isDeclaredGuest` (chỉ đọc id + tên) |
| `model/SpaSession`, `dto/response/GuestSessionRow` | Thêm `recipientDeclarationId`, `recipientKey()` |
| `dao/SpaSessionDao`, `SpaSessionDaoImpl`, `SpaResourceLockDaoImpl` | Cột mới, `existsOverlapForDeclaration`, `findUpcomingByDeclaration`, `LEFT JOIN` tên người nhận |
| `service/impl/SpaBookingEngine`, `BookingCommand` | Khóa, kiểm tra trùng giờ, ghi buổi, hủy / đổi theo khoá |
| `service/impl/SpaSessionServiceImpl`, `PersonNames` (mới) | `roomPeople`, `recipientOf` nhận khoá âm, tên theo khoá |
| `dto/response/SpaMemberChoice`, `controller/spa/*` | `getKey()`, `isAccount()`; `member` có thể âm |
| `spa-members.jsp`, `spa-time-slot.jsp`, `spa.properties`, `spa_en.properties` | Nhãn và cảnh báo cho khách không tài khoản |
| `03-Design/Database/resort.sql` (`CREATE TABLE spa_session` và khối `SYNC [S19]`) | Thêm cột, FK, CHECK, chỉ mục. Không có file `.sql` riêng |

**Test.** `SpaSessionServiceImplTest` thêm 5 test (danh sách có khách khai báo và khử trùng lặp, đặt cho khách không tài khoản, bản khai phải đúng phòng, trùng giờ theo từng khách, thành viên đổi và hủy buổi của khách) cộng 1 test phòng chỉ có người đặt nhưng đã khai khách; `PersonNamesTest` (mới, 2 test).

**Việc cần làm trước khi chạy.**

1. Chạy khối `SYNC [S19]` trong `resort.sql` trên database `TheGrandHaven` TRƯỚC khi chạy bản code này (thiếu cột thì mọi truy vấn `spa_session` báo `Invalid column name`).
2. `git add` các file mới: `RecipientKey.java`, `DeclaredGuest.java`, `PersonNames.java`, `PersonNamesTest.java` (không còn file `.sql` riêng).
3. Clean and Build, restart Tomcat, thử với phòng có khách khai báo (GH-000004): bước chọn phải hiện đủ người, đặt cho một khách, buổi hiện "Dành cho …".
4. Báo nhóm: cột `recipient_declaration_id` của `spa_session` (bảng của M3) đã được thêm vào `03-Design/Database/resort.sql` (trong `CREATE TABLE` và khối SYNC [S19] ở cuối file; DB đã có chỉ chạy khối [S19]). Các bản sao `web/sql/resort.sql` và `resort_sync_existing_db.sql` đã không còn trong repo (kiểm tra 1/11), `03-Design/Database/resort.sql` là bản duy nhất. M2 không phải sửa gì, chỉ cần giữ chặn check-in khi chưa khai đủ khách.

### 14.10. Chọn người dùng liệu trình ngay trên trang chọn giờ

**Thay đổi so với 14.3.** Màn riêng `/spa/members` bị bỏ vì tách hai trang nghe rời rạc. Việc chọn người nay nằm ở đầu trang chọn giờ (`/spa/schedule/slots`), bên dưới thanh "Đang đặt cho phòng …":

- Một hàng thẻ người của phòng (người đặt phòng, thành viên, khách chỉ có tên). Thẻ ghi tên, nhãn "Bạn" / "Người cùng phòng" / "Khách lưu trú · chưa có tài khoản", "Người đặt phòng" và số buổi đã đặt.
- **Mặc định chọn sẵn chính khách đang đăng nhập** (thẻ tô đậm). Bấm thẻ khác thì tải lại trang với `member=<khoá>`, giữ nguyên ngày; danh sách slot, dải ngày và cảnh báo sức khỏe tính lại theo người đó. Ô "Người dùng" ở phần tóm tắt luôn ghi tên người đang chọn.
- Phòng chỉ có một người: không hiện hàng thẻ, như cũ. Đổi giờ: người dùng liệu trình giữ nguyên nên chỉ hiện tên, không có thẻ để đổi.
- Các bước trở lại 3 bước (Liệu trình, Chọn giờ, Xác nhận) cho mọi phòng.
- `member` thiếu thì dùng mặc định (chính khách). `member` không thuộc phòng thì báo M3-014 ngay trên trang và quay về mặc định; POST đặt giờ gặp M3-014 thì quay lại trang chọn giờ (không còn chuyển sang trang chọn người). Server vẫn kiểm tra lại người nhận khi đặt, nên mặc định chỉ là gợi ý, không phải quyền.
- `/spa/members` vẫn còn như đường chuyển tiếp: mọi liên kết hoặc dấu trang cũ được chuyển sang trang chọn giờ, giữ `member` nếu có (đích cố định, không nhận URL từ request).

**File thay đổi.** `SpaServletSupport` (`memberChoiceUrl` đổi thành `slotsUrl`), `ScheduleSpaSessionServlet` (`resolveRecipient`, bỏ chuyển hướng sang trang chọn người), `SpaMemberSelectServlet` (còn là đường chuyển tiếp), `spa-time-slot.jsp` (hàng thẻ), `gh-spa.css` (`.gh-whopick*`), `spa.properties` / `spa_en.properties` (khóa `members.pickLabel`), `SpaMemberSelectServletTest` (bỏ test đích cố định, thêm test mặc định là chính khách).

**Dọn dẹp (nên làm).** `web/views/spa/spa-members.jsp` không còn được dùng; xóa file này (kiểm tra 1/11: file vẫn còn trong repo, chưa ai xóa). Các khóa `members.title`, `members.eyebrow`, `members.heading`, `members.lead`, `members.listAria`, `members.chooseSelf`, `members.chooseOther`, `members.change`, `steps.who` cũng không còn dùng, có thể xóa ở cả hai file properties (giữ lại cũng không hại).

### 14.11. Chỉ hiện những người đang ở trong phòng

**Vấn đề.** Trang chọn người hiện cả người đặt phòng dù họ không ở lại: ví dụ GH-000001 chỉ có 2 khách khai lưu trú (form đặt phòng M2 nhập người đặt ở phần "Booked by", còn `guest_count` dòng tên khách là người ở), nhưng spa hiện thêm thẻ "Bạn" của người đặt thành 3 người.

**Quy tắc mới (ban đầu viết trong `SpaSessionServiceImpl.roomPeople`; từ 1/11 nằm ở lớp dùng chung `RoomPeople`, xem mục 15.2).** Người dùng liệu trình = người ở trong phòng, lấy từ bản khai lưu trú (`residence_declaration`):

- Mỗi người đã khai là một thẻ. Nếu tên trùng một tài khoản trong phòng (so khớp bằng `PersonNames`, bỏ danh xưng và dấu) thì dùng tài khoản đó, để đăng nhập được và có hồ sơ sức khỏe.
- Thành viên đã gắn phòng (`room_booking_member`) luôn có mặt.
- **Người đặt phòng chỉ có mặt khi có tên trong bản khai.** Nếu họ đặt hộ mà không ở thì không hiện thẻ, không tự đặt cho mình được (M3-014), nhưng vẫn đặt hộ được cho khách đã khai, vẫn xem, đổi, huỷ buổi của phòng.
- Phòng chưa có bản khai nào (dữ liệu cũ) thì dùng các tài khoản của phòng để trang không trống.
- Nếu người đăng nhập không có trong danh sách thì thẻ đầu tiên được chọn sẵn.

`recipientOf` kiểm tra người nhận theo đúng danh sách này (thay cho `isMemberOfStay` / `isDeclaredGuest`).

**Cần lưu ý.** Nếu tên người đặt ghi khác tên khai lúc check-in (ví dụ sai chính tả, đổi thứ tự họ tên) thì không khớp và thẻ người đặt biến mất; lễ tân sửa tên khai cho khớp. Hạn mức số buổi vẫn tính theo `guest_count`, không đổi.

**File thay đổi.** `SpaSessionServiceImpl` (`roomPeople`, `recipientOf`), `ScheduleSpaSessionServlet` (chỉ chú thích), `SpaSessionServiceImplTest` (người đặt có trong `withDeclaredGuests`, thêm test `bookerNotDeclaredIsNotAResident`).

---

## 15. Cập nhật sau ngày 31/10 (đối chiếu code ngày 1/11, commit `2bd0764`)

Mục này bổ sung những thay đổi của M3 xảy ra sau lần ghi chép trước và sửa các chỗ ở trên đã không còn đúng. Mọi nội dung lấy từ code và `resort.sql` ở commit `2bd0764`.

### 15.1. Trang lễ tân: chọn gói lưu trú và người nhận (commit `0dcd6d37`)

**Vấn đề.** Trang `/spa/reception/stay` chỉ có người đặt và các tài khoản đã gắn phòng, nên lễ tân không đổi được sang gói khác của cùng người đặt và không đặt được cho khách chỉ có tên.

**Cách làm.**

- Ô **"Gói lưu trú"** (`#stayPick`): liệt kê các kỳ lưu trú Checked-In cùng người đặt, mỗi dòng gồm tên gói, mã booking và số villa. Chọn gói khác thì tải lại trang `/spa/reception/stay?roomBookingId=…` của phòng đó. Danh sách luôn chứa phòng đang xem; lỗi đọc danh sách chỉ làm còn lại phòng hiện tại, không làm hỏng trang (`ReceptionSpaServiceImpl.stayChoices`, `StayChoiceDto`).
- Thẻ **"Người đang ở phòng"**: bảng ba cột `#`, "Tên khách", "Loại khách" (nhãn "Người đặt" hoặc "Khách đi cùng"), kèm câu giải thích lễ tân đặt được cho bất kỳ ai đang ở phòng kể cả khách không có tài khoản. Nhãn "tài khoản gắn phòng" đã bỏ vì không cần thiết (khóa `rec.linkedAccount` đã xóa).
- Ô **"Người nhận"** lấy đúng danh sách này (`ReceptionStayPageResponse.getRecipients()`), mỗi dòng ghi thêm "· Người đặt" hoặc "· Khách đi cùng". Giá trị gửi lên vẫn qua tham số `recipientGuestProfileId` nhưng là **khóa RecipientKey** (dương = tài khoản, âm = khách chỉ có tên), nên có thể âm.
- Lễ tân vẫn chỉ đặt **buổi trả phí** (Q6, `M3-018` giữ nguyên), không nhập giá (ADR-M3-006).
- Kiểm tra phía server: người nhận không có trong danh sách người ở phòng thì `M3-014`; ngày ngoài `[check-in, lastSpaDay]` thì `M3-002`.

**File.** `ReceptionSpaServlet` (`recipientParam`), `ReceptionSpaService`, `ReceptionSpaServiceImpl`, `ReceptionStayPageResponse`, `StayChoiceDto` (mới), `reception-spa.jsp`, `spa.properties` / `spa_en.properties` (khóa `rec.membersTitle`, `rec.membersHint`, `rec.stayPick`, `rec.companion`, `rec.colGuestName`, `rec.colGuestType`), `ReceptionSpaServiceImplTest`. Không đổi DB.

### 15.2. Danh sách người ở phòng dùng chung (`RoomPeople`)

Quy tắc ở mục 14.11 nay nằm trong `service/impl/RoomPeople.java` và được **cả hai phía** dùng: khách (`SpaSessionServiceImpl.recipientOf`, `listMembers`) và lễ tân (`ReceptionSpaServiceImpl`). Hai bên luôn thấy cùng một danh sách.

- Nguồn chính là bản khai lưu trú (`residence_declaration`). Tài khoản trùng tên với một người đã khai (so khớp bằng `PersonNames`) thì dùng tài khoản đó.
- Thành viên đã gắn phòng (`room_booking_member`) luôn có mặt. Người đặt phòng chỉ có mặt khi có tên trong bản khai. Phòng chưa có bản khai nào thì dùng các tài khoản của phòng.
- Khóa người nhận là `RecipientKey` (dương = `guest_profile_id`, âm = `-declaration_id`); `RoomPeople.contains(people, key)` là điểm kiểm tra duy nhất.

### 15.3. Therapist: xem đầy đủ mọi buổi được phân công

- **Bỏ giới hạn "chỉ xem chi tiết đúng ngày".** Trước đây buổi của ngày khác hiện dòng "xem chi tiết vào đúng ngày" và `getSessionDetail` từ chối. Nay `therapist-schedule.jsp` luôn có nút "Chi tiết", và `TherapistSessionServiceImpl.getSessionDetail` chỉ còn kiểm tra buổi thuộc đúng therapist (`findByIdAndTherapist`, không thì `M3-003`). Điều này khác với BR-03 tầng 2 trong spec 002 và TC-UNIT-018.
- **Điều kiện đọc hồ sơ sức khỏe (không đổi).** Chỉ bản ghi `PHYSICAL_CONDITION`, `consent_given = 1`, `is_deleted = 0` của đúng người nhận buổi, lọc trong SQL. Bản ghi chưa chia sẻ chỉ đếm để hiện trạng thái `NOT_CONSENTED` (therapist biết có tồn tại, không thấy nội dung). Mỗi lần xem ghi một dòng `audit_log` `READ` (`TherapistHealthDataAccessed`), không ghi tên bệnh.
- **Cờ chia sẻ do M1 quản lý.** Từ 1/11 trang hồ sơ sức khỏe của M1 có ô "chia sẻ với spa" cho từng người trong phòng; ô này ghi vào chính cột `health_profile.consent_given` mà M3 đọc. M3 không đổi cách đọc.
- **Khách chỉ có tên.** `HealthProfileDaoImpl` (bản của M3 trong `spa/support/dao`) đếm hồ sơ chia sẻ cho cả khách chỉ có tên qua `declaration_id` (`countSharedPhysical`), để cảnh báo "chưa có hồ sơ" ở bước chọn người đúng cho cả hai loại người.

### 15.4. Admin dùng workspace Therapist (commit `028465a5`, Tuyết, 31/10)

Ghi lại đúng hiện trạng; chưa có tài liệu nào khác mô tả và nó **khác spec 002 §16** (ghi Admin bị `403` ở khu therapist).

- **Cách vào.** Chỉ khi URL có `?embed=admin` và tài khoản là Admin (`SpaCurrentUser.isManager()`). `SpaAccessFilter` cho tập quyền `THERAPIST_ADMIN_OVERSIGHT` (Therapist + Admin) với đường `/spa/therapist` khi có `embed=admin`, đồng thời đặt `X-Frame-Options: SAMEORIGIN` và `frame-ancestors 'self'` (trang được nhúng iframe trong màn Admin). Không có `embed=admin` thì Admin vẫn bị `M3-004`.
- **Hàm riêng trong `TherapistSessionService`.** `getDailyScheduleForAdmin(date)`: lịch của mọi therapist trong ngày, query `Q_DAILY_ADMIN` **không chọn `ss.notes`**. `getSessionDetailForAdmin(adminId, sessionId)`: chi tiết buổi, **có** hồ sơ `PHYSICAL_CONDITION` đã chia sẻ (cùng điều kiện ở mục 15.3) và ghi chú của khách (đã giải mã), ghi `audit_log` `READ` với chi tiết `AdminSpaSessionAccessed` (entity `spa_session#<id>`). `markSessionStatusForAdmin`: chuyển `Scheduled` sang `Completed` hoặc `No-Show`, chỉ từ giờ bắt đầu (`M3-009` nếu chưa tới giờ hoặc đã chuyển), ghi audit.
- **Điểm cần nhóm xác nhận.** (1) Admin đọc được dữ liệu sức khỏe, trong khi BR-03 và bảng ma trận truy cập của spec 002 ghi Manager không được. Nếu giữ thì cần sửa spec; nếu không muốn thì bỏ phần hồ sơ và ghi chú khỏi `getSessionDetailForAdmin`. (2) Admin được đánh dấu hoàn thành hoặc No-Show buổi của therapist; spec 002 §16 chỉ cho therapist.

### 15.5. Cập nhật các mục cũ

- Mục 14.9 (giới hạn đã biết): lễ tân nay đặt được cho khách chỉ có tên (mục 15.1).
- Mục 14.11: hàm `roomPeople` đã chuyển sang `RoomPeople` (mục 15.2).
- Mục 14.8/14.9/10.1: không còn file migration riêng; nhãn khối `resort.sql` có trùng (xem 10.1).
- Mục 14.10: `spa-members.jsp` vẫn còn trong repo; `/spa/members` vẫn là đường chuyển tiếp của `SpaMemberSelectServlet`.
- Mã lỗi **M3-019** ("Cần chọn phòng", mục 13) có trong `spa.properties` và code nhưng chưa có trong bảng mã lỗi của spec 002 §10 (dừng ở M3-018).
- Hai URL mới `/spa/stays` (mục 13) và `/spa/members` (mục 14, nay chỉ chuyển tiếp) chưa có trong spec 002 §9.

### 15.6. Số liệu kiểm thử

Tại commit `2bd0764` (1/11) có **131** phương thức `@Test` / `@ParameterizedTest` trong 23 file test của M3 (gồm `SpaSessionServiceImplTest`, `ReceptionSpaServiceImplTest`, `TherapistSessionServiceImplTest`, `PackageCreditsTest`, `PackageSpaSeedTest`, `ActiveStayTest`, `PersonNamesTest`, `SpaCatalogServletTest`, `SpaStaySelectServletTest`, `SpaMemberSelectServletTest`, `SpaAccessFilterTest`, `SpaSlotFinder*Test`, `SlotSearchResponseTest`, `SpaI18nTest`, các test chính sách và mã hóa). Con số 99/99 ở mục 10.3 là số tại thời điểm đó, không còn là số hiện tại.
