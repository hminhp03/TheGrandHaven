# Hiệu ứng Module 4 (Dietary F&B)

## Trang đặt món của khách (/fnb/meals, /fnb/alacarte...)

| # | Hiệu ứng | Thấy gì trên màn hình |
|---|---|---|
| 1 | Dây thừng + kẹp gỗ + ảnh polaroid đung đưa | Hai sợi dây hai bên lề, ảnh kẹp gỗ, thả xuống rồi lắc nhẹ liên tục |
| 2 | Dây dài ra khi cuộn | Kéo màn hình xuống tới đâu, dây dài và ảnh hiện tới đó |
| 3 | Lá nhiệt đới đung đưa | Hình lá hai bên lề nghiêng qua lại (chỉ ở màn hình 1500–1647px) |
| 4 | Đốm nắng / sao lấp lánh nền | Các chấm sáng mờ nhấp nháy phía sau trang |
| 5 | Đổi ngày trượt | Bấm ô ngày khác thì nội dung mờ và trượt sang ngày mới, không tải lại trang |
| 6 | Đổi tuần trượt | Bấm Tuần trước/sau thì hàng 7 ô ngày trượt trái/phải |
| 7 | Ô ngày | Rê chuột thì nhấc lên, bấm thì đổi màu ngay |
| 8 | Hộp thoại "Rời đi mà chưa xác nhận?" | Nền tối dần, hộp hiện lên |
| 9 | Thông báo nhỏ góc phải dưới | Trượt vào rồi tự tắt sau vài giây |
| 10 | Nút "Thêm" | Bấm thì biến thành bộ +/− |
| 11 | Đổi ngôn ngữ EN/VI | Chữ mờ rồi hiện lại, không tải lại trang |
| 12 | Chuyển trang mượt | Trang cũ mờ, trang Ẩm thực hiện dần |
| 13 | Theo dõi đơn | Chấm nhấp nháy, bước đổi màu, ô nháy viền khi bếp đổi trạng thái |

## Màn bếp

| # | Hiệu ứng | Thấy gì |
|---|---|---|
| 14 | Thẻ đơn nháy viền | Thẻ vừa chuyển cột nháy viền vàng (cột "Sẵn sàng" nháy xanh) |
| 15 | Hộp thoại hỏi lại | Bấm nút đổi trạng thái thì hiện hộp Hủy / Xác nhận |

## Trang giới thiệu Ẩm thực công khai (/dining, file dining.jsp)

| # | Hiệu ứng | Thấy gì |
|---|---|---|
| 16 | Quyển thực đơn lật trang | Bấm "Hé lộ thực đơn", lật trang như sách (Trang 1/4, nút ‹ ›) |
| 17 | Đồng hồ đếm ngược | Hộp "Bữa ... bắt đầu sau 01:28:28" bên trái, đi theo khi cuộn |
| 18 | Dây + ảnh polaroid trang /dining | Dây hiện sẵn, ảnh đứng yên, không đung đưa |
| 19 | Đốm nắng / sao nền /dining | Chấm sáng nhấp nháy |
| 20 | Đổi ngôn ngữ mờ dần /dining | Trang cũ mờ, trang mới hiện dần |

Hai hiệu ứng thầy dễ hỏi nhất là #2 (dây dài ra khi cuộn) và #1 (ảnh đung đưa). Hai hiệu ứng này chỉ có ở trang đặt món, không có ở /dining (ở đó là #18).

Mục lục này cũng nằm ở đầu các file `fnb.js`, `fnb.css`, `dining.jsp` và `_guest-gallery.jspf`. Muốn tìm hiệu ứng nào thì bấm Ctrl+Shift+F và gõ `[HIỆU ỨNG #<số>]`, ví dụ `[HIỆU ỨNG #16]`.
