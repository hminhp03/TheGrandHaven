/**
 * i18n-health.js — Từ điển song ngữ EN <-> VI cho trang nhập hồ sơ sức khỏe (/health/profile/edit):
 * tiêu đề, khối Profile Identity, ba mục Physical / Dietary / Allergies, hai hộp thoại chọn chế độ ăn và dị ứng.
 *
 * Layer: View (static asset)
 * Module: 1 (Health profile)
 * UC: UC02, UC05, UC-01 (Language preference)
 * BR: Không có
 * @author TheGrandHaven Team
 *
 * Nạp từ health-profile-edit.jsp TRƯỚC i18n.js. Phần chữ do máy chủ dựng theo ngôn ngữ (ô chọn gói / khách, thông báo,
 * khối khách đi cùng) lấy từ bộ chuỗi spa*.properties (khoá hc.*), không nằm ở đây. Tên dị ứng / chế độ ăn chỉ dịch phần
 * hiển thị; giá trị lưu trong DB luôn là tên tiếng Anh.
 */
(function () {
  'use strict';

  var phrases = {
    'New Health Profile — The Grand Haven': 'Hồ sơ sức khỏe mới — The Grand Haven',
    'Hello,': 'Xin chào,',
    // --- Trang tổng quan hồ sơ sức khỏe (/health/profile) ---
    'Treatment-relevant information only.': 'Chỉ gồm thông tin liên quan đến điều trị.',
    'Health profile': 'Hồ sơ sức khỏe',
    'Your health profile and dietary preferences have been securely updated and encrypted.':
      'Hồ sơ sức khỏe và chế độ ăn của bạn đã được cập nhật và mã hóa an toàn.',
    'Recorded treatment conditions': 'Tình trạng điều trị đã ghi nhận',
    'Account holder': 'Chủ tài khoản',
    'No medical conditions or physical health information recorded.': 'Chưa có thông tin bệnh lý hoặc tình trạng thể chất nào được ghi nhận.',
    'Recorded': 'Đã ghi nhận',
    'Recorded dietary preferences': 'Chế độ ăn đã ghi nhận',
    'No dietary preferences recorded.': 'Chưa có tùy chọn chế độ ăn kiêng nào được ghi nhận.',
    'Recorded allergy entries': 'Dị ứng đã ghi nhận',
    'No food allergies recorded.': 'Chưa ghi nhận dị ứng thực phẩm nào.',
    'ADD/EDIT HEALTH PROFILE': 'THÊM/SỬA HỒ SƠ SỨC KHỎE',
    'This action will permanently delete all your health, medical condition, and food allergy data pursuant to Decree 356/2025/ND-CP. This operation cannot be undone.':
      'Thao tác này sẽ xoá vĩnh viễn toàn bộ dữ liệu sức khỏe, bệnh lý và dị ứng thực phẩm của bạn theo Nghị định 356/2025/NĐ-CP. Không thể hoàn tác.',
    'Enter your password to confirm:': 'Nhập mật khẩu để xác nhận:',
    'Confirm Permanent Deletion': 'Xác nhận xoá vĩnh viễn',
    'Enter account password': 'Nhập mật khẩu tài khoản',
    'Select whose health data to delete:': 'Chọn người cần xoá dữ liệu sức khỏe:',
    'Stay ended': 'Đã kết thúc kỳ lưu trú',
    'Not saved yet — tick the consent box and press Save Changes to keep it.': 'Chưa lưu — hãy tích ô đồng ý và bấm Lưu thay đổi để giữ lại.',
    'NOT SAVED': 'CHƯA LƯU',
    'Remove': 'Bỏ chọn',
    'Stay in progress — can be deleted after check-out': 'Đang lưu trú — xoá được sau khi trả phòng',
    'You cannot delete your own health data while your stay is in progress. You can do it after check-out.': 'Bạn đang trong kỳ lưu trú nên chưa thể xoá hồ sơ sức khỏe của chính mình. Bạn có thể xoá sau khi trả phòng.',
    'All health data declared for this guest was deleted.': 'Đã xoá toàn bộ dữ liệu sức khỏe đã khai cho khách này.',
    'The password is incorrect.': 'Mật khẩu không đúng.',
    'You can only delete data of a stay that has ended.': 'Bạn chỉ có thể xoá dữ liệu của kỳ lưu trú đã kết thúc.',
    'There is no health data left to delete for this guest.': 'Khách này không còn dữ liệu sức khỏe để xoá.',
    'You cannot delete health information for this guest.': 'Bạn không thể xoá thông tin sức khỏe của khách này.',
    'Create your health profile': 'Tạo hồ sơ sức khỏe của bạn',
    'New Health Profile': 'Hồ sơ sức khỏe mới',
    'Record removed successfully.': 'Đã xoá dòng hồ sơ.',
    'Health Profile Mode': 'Chế độ hồ sơ sức khỏe',
    'Choose how you want to work': 'Chọn cách bạn muốn làm việc',
    'Edit existing profile': 'Chỉnh sửa hồ sơ hiện có',
    'Review the current guest record, update existing entries, and add new health details without creating a duplicate profile.':
      'Xem hồ sơ khách hiện tại, cập nhật các mục đã có và thêm thông tin sức khỏe mới mà không tạo hồ sơ trùng.',
    'Add new profile': 'Thêm hồ sơ mới',
    'Start from a blank profile and capture the guest identity, physical health details, dietary preferences, and allergens in one flow.':
      'Bắt đầu từ hồ sơ trống và nhập thông tin khách, tình trạng thể chất, chế độ ăn và dị ứng trong một lần.',
    'Secure Wellness Portal': 'Cổng chăm sóc sức khỏe bảo mật',
    'Only your assigned Stillwater Spa therapists can view these notes. Your physical health details are protected.':
      'Chỉ chuyên viên Stillwater Spa được phân công cho bạn mới xem được các ghi chú này. Thông tin sức khỏe thể chất của bạn được bảo vệ.',
    'Profile Identity': 'Thông tin hồ sơ',
    'Editable when adding a new profile': 'Chỉnh sửa được khi thêm hồ sơ mới',
    'GUEST NAME': 'TÊN KHÁCH',
    'EMAIL ADDRESS': 'ĐỊA CHỈ EMAIL',
    'PREFERRED CONTACT': 'LIÊN HỆ ƯU TIÊN',
    'BOOKING REFERENCE': 'MÃ ĐẶT PHÒNG',
    'ARRIVAL DATE': 'NGÀY ĐẾN',
    'Physical Health Data': 'Tình trạng thể chất',
    'Existing': 'Đã có',
    'Existing records': 'Các mục đã ghi nhận',
    'Review and manage recorded conditions': 'Xem và quản lý các tình trạng đã ghi nhận',
    'ACTIVE': 'ĐANG DÙNG',
    'NOT SHARED WITH SPA': 'CHƯA CHIA SẺ CHO SPA',
    'DELETE': 'XOÁ',
    'No physical health conditions or injuries recorded yet.': 'Chưa ghi nhận tình trạng thể chất hay chấn thương nào.',
    'Add another record': 'Thêm một mục khác',
    'Use this for new conditions': 'Dùng cho tình trạng mới',
    'CONDITION OR INJURY NAME': 'TÊN TÌNH TRẠNG HOẶC CHẤN THƯƠNG',
    'SEVERITY': 'MỨC ĐỘ',
    'Select severity': 'Chọn mức độ',
    'Mild': 'Nhẹ',
    'Moderate': 'Vừa',
    'Severe': 'Nặng',
    'Fatal': 'Đe dọa tính mạng',
    'NOTES': 'GHI CHÚ',
    'Consent: Use this information to tailor my spa therapy treatments (Decree 356/2025).':
      'Đồng ý: dùng thông tin này để điều chỉnh liệu trình spa cho tôi (Nghị định 356/2025).',
    'Dietary Preferences': 'Chế độ ăn',
    'Existing preferences': 'Chế độ ăn đã ghi nhận',
    'Review and manage recorded preferences': 'Xem và quản lý các chế độ ăn đã ghi nhận',
    'PREFERENCE': 'CHẾ ĐỘ ĂN',
    'No dietary preferences recorded yet. Click the button below to select preferences.':
      'Chưa ghi nhận chế độ ăn nào. Bấm nút bên dưới để chọn.',
    'Add another preference': 'Thêm chế độ ăn khác',
    'Use this for new dietary notes': 'Dùng cho ghi chú chế độ ăn mới',
    'Select Dietary Preferences (34 Available)': 'Chọn chế độ ăn (có 34 lựa chọn)',
    'Existing allergies': 'Dị ứng đã ghi nhận',
    'Review and manage recorded allergies': 'Xem và quản lý các dị ứng đã ghi nhận',
    'FATAL': 'ĐE DỌA TÍNH MẠNG',
    'SEVERE': 'NẶNG',
    'MODERATE': 'VỪA',
    'MILD': 'NHẸ',
    'No food allergies recorded yet. Click the button below to select allergies if applicable.':
      'Chưa ghi nhận dị ứng thực phẩm nào. Nếu có, bấm nút bên dưới để chọn.',
    'Add another allergy': 'Thêm dị ứng khác',
    'Use this for new allergy entries': 'Dùng cho dị ứng mới',
    'Select Food Allergies & Severity (32 Available)': 'Chọn dị ứng thực phẩm & mức độ (có 32 lựa chọn)',
    'Allergies': 'Dị ứng',
    'Profile Completion': 'Mức hoàn thiện hồ sơ',
    '2 of 3 sections': '2 trên 3 mục',
    'Consent to Process Health Data (Decree 356/2025/ND-CP)': 'Đồng ý xử lý dữ liệu sức khỏe (Nghị định 356/2025/NĐ-CP)',
    'I voluntarily provide and consent to The Grand Haven storing and processing the above health and food allergy information to personalize safe spa and dining experiences. Data is securely encrypted with AES-256.':
      'Tôi tự nguyện cung cấp và đồng ý để The Grand Haven lưu trữ, xử lý thông tin sức khỏe và dị ứng thực phẩm ở trên nhằm cá nhân hóa trải nghiệm spa và ẩm thực an toàn. Dữ liệu được mã hóa AES-256.',
    'SAVE CHANGES': 'LƯU THAY ĐỔI',
    'DISCARD': 'HỦY BỎ',
    'Save updates the selected profile. Discard returns to the overview without saving changes.':
      'Lưu sẽ cập nhật hồ sơ đang chọn. Hủy bỏ quay về trang tổng quan mà không lưu thay đổi.',
    'Your Selections': 'Lựa chọn của bạn',
    'DIETARY PREFERENCES': 'CHẾ ĐỘ ĂN',
    'ALLERGIES': 'DỊ ỨNG',
    'How we use this information:': 'Chúng tôi dùng thông tin này như thế nào:',
    'Your food allergies and dietary preferences are shared exclusively with our culinary and service teams to personalize your experience. This data is encrypted and never shared with third parties.':
      'Dị ứng thực phẩm và chế độ ăn của bạn chỉ được chia sẻ với đội bếp và đội phục vụ để cá nhân hóa trải nghiệm. Dữ liệu được mã hóa và không bao giờ chia sẻ cho bên thứ ba.',
    'REQUEST PHYSICAL-HEALTH DATA DELETION': 'YÊU CẦU XOÁ DỮ LIỆU SỨC KHỎE THỂ CHẤT',
    'Please let us know your dietary preferences. Select all that apply (Decree 356/2025: no default checked boxes).':
      'Vui lòng cho chúng tôi biết chế độ ăn của bạn. Chọn tất cả mục phù hợp (Nghị định 356/2025: không tích sẵn ô nào).',
    'SELECTED:': 'ĐÃ CHỌN:',
    'Alkaline Diet (No Acidic Food)': 'Ăn kiềm (không đồ ăn có tính axit)',
    'Chicken-Free (no chicken stock)': 'Không gà (không nước dùng gà)',
    'Diabetic Diet (Low Sugar)': 'Ăn cho người tiểu đường (ít đường)',
    'Gluten Free Diet': 'Không gluten',
    'Jain Vegetarian (Indian)': 'Chay Jain (Ấn Độ)',
    'Lacto-Ovo Vegetarian (Only Dairy Food & Plant Food)': 'Chay lacto-ovo (chỉ sữa, trứng & thực vật)',
    'Low Calorie Diet': 'Ít calo',
    'Low Fat Diet': 'Ít chất béo',
    'Low Sodium Diet': 'Ít natri',
    'No Beef': 'Không thịt bò',
    'No Pork/Lard': 'Không thịt heo/mỡ heo',
    'Ovo-Vegetarian (Only Eggs & Plant Food)': 'Chay ovo (chỉ trứng & thực vật)',
    'Pescetarian': 'Ăn cá, không thịt',
    'Polyols (sugar-free)': 'Polyol (không đường)',
    'Salt-Free': 'Không muối',
    'Spicy-Free': 'Không cay',
    'Vegan (Only Plant Food and Products)': 'Thuần chay (chỉ thực vật)',
    'Yeast-Free': 'Không men',
    'Atkins': 'Atkins',
    'Dairy-Free': 'Không sữa',
    'Egg-Free': 'Không trứng',
    'Halal Diet': 'Halal',
    'Kosher Diet': 'Kosher',
    'Lacto-Vegetarian (Only Dairy Food & Plant Food, but no Eggs)': 'Chay lacto (sữa & thực vật, không trứng)',
    'Low Carbohydrate Diet': 'Ít tinh bột',
    'Low Protein Diet': 'Ít đạm',
    'Meat Free': 'Không thịt',
    'No Pigeon': 'Không thịt bồ câu',
    'No Uncooked Product': 'Không đồ sống',
    'Paleo': 'Paleo',
    'Pollotarian Diet': 'Chỉ ăn gia cầm',
    'Pure Organic / All Natural': 'Hữu cơ / hoàn toàn tự nhiên',
    'Soy-Free': 'Không đậu nành',
    'The Ketogenic Diet': 'Keto',
    'Very Low Calorie Diet (800 calories per day)': 'Rất ít calo (800 calo mỗi ngày)',
    '0 preferences selected': '0 chế độ ăn đã chọn',
    'Food Allergies': 'Dị ứng thực phẩm',
    'Please let us know if you have any food allergies. Select all that apply and assign severity.':
      'Vui lòng cho chúng tôi biết nếu bạn có dị ứng thực phẩm. Chọn tất cả mục phù hợp và gán mức độ.',
    'Severity legend:': 'Chú thích mức độ:',
    'ALLERGEN': 'CHẤT GÂY DỊ ỨNG',
    'ASSIGN SEVERITY': 'GÁN MỨC ĐỘ',
    'Fatal allergies are flagged to all culinary and service teams. Please verify accuracy before saving.':
      'Dị ứng đe dọa tính mạng được cảnh báo cho đội bếp và đội phục vụ. Vui lòng kiểm tra thông tin chính xác trước khi lưu.',
    '0 allergies selected': '0 dị ứng đã chọn',
    'Delete Health & Allergy Data': 'Xoá dữ liệu sức khỏe & dị ứng',
    'This action will permanently delete all your health data, allergies, and dietary preferences pursuant to Decree 356/2025/ND-CP. This action cannot be undone.':
      'Thao tác này sẽ xoá vĩnh viễn toàn bộ dữ liệu sức khỏe, dị ứng và chế độ ăn của bạn theo Nghị định 356/2025/NĐ-CP. Không thể hoàn tác.',
    'CONFIRM ACCOUNT PASSWORD': 'XÁC NHẬN MẬT KHẨU TÀI KHOẢN',
    'Delete Permanently': 'Xoá vĩnh viễn',
    'Mod': 'Vừa',
    'Sev': 'Nặng',
    'e.g. Chronic joint stiffness, recent ankle sprain': 'VD: cứng khớp mạn tính, bong gân cổ chân gần đây',
    'e.g. Please avoid heavy oil on legs, gentle manipulation only (Share only what your therapist needs)':
      'VD: tránh dùng nhiều dầu ở chân, chỉ xoa bóp nhẹ (chỉ chia sẻ điều chuyên viên cần biết)',
    'e.g. Prefer lighter sweet taste, oat milk, scrambled tofu for breakfast tropical fruit platters in the morning':
      'VD: thích vị ngọt nhẹ, sữa yến mạch, đậu phụ đánh tơi cho bữa sáng và đĩa trái cây nhiệt đới buổi sáng',
    'e.g. Avoid all shellfish, including prawns, lobster, crab, mussels, oysters, and scallops.':
      'VD: tránh mọi loại hải sản có vỏ, gồm tôm, tôm hùm, cua, vẹm, hàu và sò điệp.',

    // Physical-condition labels: display only; stored names remain unchanged.
    'Booked villa category': 'Loại villa đã đặt',
    'Assigned villa': 'Villa được gán',
    'Villa not assigned yet': 'Chưa được gán villa',
    'Lower Back Pain': 'Đau vùng thắt lưng',
    'Back Pain': 'Đau lưng',
    'Neck Pain': 'Đau cổ',
    'Shoulder Pain': 'Đau vai',
    'Knee Pain': 'Đau đầu gối',
    'Knee Injury': 'Chấn thương đầu gối',
    'Ankle Sprain': 'Bong gân cổ chân',
    'Chronic joint stiffness': 'Cứng khớp mạn tính',
    'Hypertension': 'Tăng huyết áp',
    'Diabetes': 'Đái tháo đường',
    'Asthma': 'Hen suyễn',
    'Arthritis': 'Viêm khớp',
    'Recorded entries': 'mục đã ghi nhận',

    // Danh mục dị ứng (chỉ phần hiển thị)
    'Alcohol': 'Rượu bia', 'Asparagus': 'Măng tây', 'Berries': 'Các loại quả mọng', 'Cheese': 'Phô mai', 'Eggs': 'Trứng',
    'Gluten': 'Gluten', 'Lupin': 'Hạt lupin', 'Molluscs (Mussel, Oyster)': 'Nhuyễn thể (vẹm, hàu)', 'Mustard': 'Mù tạt',
    'Peanuts': 'Đậu phộng', 'Seafood': 'Hải sản', 'Sesame': 'Mè', 'Soy Products': 'Sản phẩm từ đậu nành',
    'Strawberry': 'Dâu tây', 'Tomato': 'Cà chua', 'Wheat': 'Lúa mì', 'All Dairy Products': 'Mọi sản phẩm từ sữa',
    'Beans': 'Các loại đậu', 'Celery': 'Cần tây', 'Crustaceans': 'Giáp xác', 'Fish': 'Cá', 'Garlic': 'Tỏi',
    'Milk (Lactose Intolerant)': 'Sữa (không dung nạp lactose)', 'MSG': 'Bột ngọt (MSG)', 'Onion': 'Hành',
    'Poultry': 'Gia cầm', 'Seeds': 'Các loại hạt', 'Shellfish': 'Hải sản có vỏ', 'Starch (Rice)': 'Tinh bột (gạo)',
    'Sulphur Dioxide and Sulphites': 'Lưu huỳnh đioxit và sunfit', 'Tree Nuts (Walnuts, Pecans, Almonds)': 'Hạt cây (óc chó, hồ đào, hạnh nhân)',
    'Yeast': 'Men'
  };

  var patterns = [
    [/^(\d+) preferences? selected$/i, '$1 chế độ ăn đã chọn'],
    [/^(\d+) allergies selected · (\d+) Fatal, (\d+) Severe, (\d+) Moderate$/i, '$1 dị ứng đã chọn · $2 đe dọa tính mạng, $3 nặng, $4 vừa'],
    [/^(\d+) allerg(?:y|ies) selected(?: · .*)?$/i, '$1 dị ứng đã chọn'],
    [/^(\d+) Existing$/i, '$1 đã có']
  ];

  window.GH_I18N_EXTRA = window.GH_I18N_EXTRA || [];
  window.GH_I18N_EXTRA.push({ phrases: phrases, patterns: patterns });
})();
