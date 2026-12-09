/**
 * i18n.js \u2014 The Grand Haven Universal Internationalization Engine v3.0
 * H\u1ED7 tr\u1EE3 chuy\u1EC3n \u0111\u1ED5i song ng\u1EEF to\u00E0n di\u1EC7n: English (EN) <-> Ti\u1EBFng Vi\u1EC7t (VIE)
 * 
 * Ho\u1EA1t \u0111\u1ED9ng t\u1EF1 \u0111\u1ED9ng tr\u00EAn:
 * 1. M\u1ECDi trang hi\u1EC7n t\u1EA1i (Dashboard, Account Settings, Login, Register, Health Profile,
 *    Villas, Dining, Spa, Booking, Reception, Housekeeping, Chef/B\u1EBFp, Checkout & Doanh thu, v.v.)
 * 2. T\u1EF1 \u0111\u1ED9ng nh\u1EADn di\u1EC7n m\u1ECDi n\u00FAt b\u1EA5m EN/VIE, .lang-switch, .lang-switcher, .pt-lang, [data-lang-toggle], a[href*="/lang"].
 * 3. H\u1ED7 tr\u1EE3 2 chi\u1EC1u ho\u00E0n h\u1EA3o cho c\u1EA3 trang g\u1ED1c Ti\u1EBFng Anh v\u00E0 trang g\u1ED1c Ti\u1EBFng Vi\u1EC7t (kh\u00F4ng b\u1ECB n\u1EEDa Anh n\u1EEDa Vi\u1EC7t).
 * 4. \u0110\u1ED3ng b\u1ED9 t\u1EE9c th\u00EC v\u1EDBi Cookie, LocalStorage v\u00E0 Session c\u1EE7a Server (/lang & /language).
 */

(function () {
  'use strict';

  // Tr\u00E1nh kh\u1EDFi t\u1EA1o l\u1EB7p l\u1EA1i
  if (window.__gh_i18n_engine_loaded) return;
  window.__gh_i18n_engine_loaded = true;

  // =====================================================================
  // B\u1EA2NG T\u1EEA \u0110I\u1EC2N SONG NG\u1EEE TO\u00C0N DI\u1EC6N (EN <-> VI)
  // Bao ph\u1EE7 to\u00E0n b\u1ED9 c\u00E1c m\u00E0n: Kh\u00E1ch, Nh\u00E2n vi\u00EAn L\u1EC5 t\u00E2n, Bu\u1ED3ng ph\u00F2ng, Spa, B\u1EBFp/FnB, Admin, Checkout
  // =====================================================================
  const phraseMapEnToVi = {
    // ── Public Browsing & Home Page (Merged) ─────────────────────────
    "Arrival": "Ngày đến",
    "Departure": "Ngày đi",
    "Apply": "Áp dụng",
    "Guests": "Khách",
    "Rooms": "Phòng",
    "Room": "Phòng",
    "Search availability →": "Tìm phòng trống →",
    "13 years old and over": "Từ 13 tuổi trở lên",
    "2 - 12 years": "Từ 2 đến 12 tuổi",
    "Add room +": "Thêm phòng +",
    "Adults": "Người lớn",
    "Children": "Trẻ em",
    "Choose your dates": "Chọn ngày của bạn",
    "Previous month": "Tháng trước",
    "Next month": "Tháng sau",
    "Fewer adults": "Bớt người lớn",
    "More adults": "Thêm người lớn",
    "Fewer children": "Bớt trẻ em",
    "More children": "Thêm trẻ em",
    "Previous villas": "Biệt thự trước",
    "Next villas": "Biệt thự sau",
    "Previous photo": "Ảnh trước",
    "Next photo": "Ảnh sau",
    "The haven": "Chốn nghỉ dưỡng",
    "Space to return to yourself.": "Khoảng lặng để trở về với chính mình.",
    "The Grand Haven is an intimate refuge where privacy is instinctive and every day remains beautifully unhurried. Your host quietly connects villa, table and treatment into one seamless stay.": "The Grand Haven là chốn nghỉ dưỡng riêng tư, nơi sự kín đáo là điều tự nhiên và mỗi ngày trôi qua thật thong thả. Người chủ nhà lặng lẽ kết nối biệt thự, bàn ăn và liệu trình trị liệu thành một kỳ nghỉ liền mạch.",
    "\"Luxury here is measured in time, stillness and the freedom to disappear.\"": "\"Sự sang trọng ở đây được đo bằng thời gian, sự tĩnh lặng và tự do được biến mất khỏi thế giới.\"",
    "Private residences": "Biệt thự riêng tư",
    "Villas made for disappearing.": "Những biệt thự sinh ra để bạn lánh xa mọi ồn ào.",
    "Choose the horizon that feels most like your own.": "Hãy chọn đường chân trời giống bạn nhất.",
    "From": "Từ",
    "/ night": "/ đêm",
    "Discover more →": "Khám phá thêm →",
    "View all villas →": "Xem tất cả biệt thự →",
    "Restorative retreats": "Kỳ nghỉ phục hồi",
    "Arrive with an intention. Leave with a rhythm.": "Đến với một ý niệm. Ra về với một nhịp sống mới.",
    "Three- and five-night journeys bring accommodation, mindful movement, nourishing meals and selected therapies into a considered whole. Every package can be gently personalized before arrival.": "Những hành trình ba và năm đêm kết hợp chỗ nghỉ, vận động chánh niệm, bữa ăn bổ dưỡng và các liệu pháp chọn lọc thành một tổng thể chu đáo. Mỗi gói đều có thể được điều chỉnh nhẹ nhàng theo ý bạn trước khi đến.",
    "Explore retreat packages": "Khám phá các gói nghỉ dưỡng",
    "Island table": "Bàn ăn trên đảo",
    "Food that follows the day.": "Ẩm thực thuận theo nhịp ngày.",
    "Breakfast under the palms, a barefoot lunch by the water and a candlelit tasting menu after dusk. Share dietary needs and allergies with us; our kitchen will shape each meal with care.": "Bữa sáng dưới tán dừa, bữa trưa chân trần bên mặt nước và thực đơn thưởng thức dưới ánh nến khi hoàng hôn buông. Hãy cho chúng tôi biết nhu cầu ăn uống và dị ứng của bạn; nhà bếp sẽ chuẩn bị từng bữa ăn thật chu đáo.",
    "Discover dining": "Khám phá ẩm thực",
    "Treatments, timed to your tide.": "Liệu trình, theo nhịp thủy triều của riêng bạn.",
    "Select the therapy that meets you where you are-from grounding massage to cooling botanical rituals-then reserve a private treatment time that fits your stay.": "Chọn liệu pháp phù hợp với trạng thái của bạn — từ massage cân bằng đến nghi thức thảo mộc dịu mát — rồi đặt một khung giờ trị liệu riêng tư vừa với kỳ nghỉ.",
    "View spa treatments": "Xem các liệu trình spa",
    "A day at Grand Haven": "Một ngày tại Grand Haven",
    "Nothing scheduled. Everything possible.": "Không lịch trình nào ép buộc. Mọi điều đều có thể.",
    "Your personal itinerary keeps each chosen moment together, while leaving generous room for the unexpected.": "Lịch trình cá nhân giữ lại từng khoảnh khắc bạn đã chọn, đồng thời chừa nhiều khoảng trống cho những điều bất ngờ.",
    "Dawn breathwork": "Hít thở lúc bình minh",
    "Meet the day in the garden pavilion.": "Đón ngày mới trong gian đình giữa khu vườn.",
    "Slow breakfast": "Bữa sáng thong thả",
    "Seasonal fruit, warm bread and your usual tea.": "Trái cây theo mùa, bánh mì nóng và tách trà quen thuộc của bạn.",
    "Botanical therapy": "Liệu pháp thảo mộc",
    "A private treatment reserved in your stay.": "Một liệu trình riêng tư được dành sẵn trong kỳ nghỉ của bạn.",
    "Dinner at Ember": "Bữa tối tại Ember",
    "A menu guided by reef, garden and flame.": "Thực đơn lấy cảm hứng từ rạn san hô, khu vườn và ngọn lửa.",
    "\"Every detail felt considered, yet nothing felt arranged. We found our own pace almost immediately.\"": "\"Từng chi tiết đều được chăm chút, nhưng chẳng có gì gượng ép. Chúng tôi tìm được nhịp sống của riêng mình gần như ngay lập tức.\"",
    "Elena & Marc": "Elena & Marc",
    "Five nights · Tide Pavilion": "Năm đêm · Tide Pavilion",
    "Stay": "Lưu trú",
    "A secluded tropical shore · Arrival details": "Bờ biển nhiệt đới biệt lập · Thông tin đến",
    "shared with confirmed guests": "được gửi riêng cho khách đã xác nhận",
    "Accommodation": "Lưu trú",
    "A private tropical sanctuary of timeless luxury": "Thánh địa nhiệt đới riêng tư với sự sang trọng vượt thời gian",
    "Discover a world of refined comfort at The Grand Haven, where six distinctive villa collections bring together tropical beauty, classical elegance, and exceptional privacy. From intimate garden hideaways and private pool wellness villas to spacious oceanfront residences and our exclusive Presidential Royal Villa, each retreat is thoughtfully designed to create a memorable stay for couples, families, and distinguished guests.": "Khám phá thế giới tiện nghi tinh tế tại The Grand Haven, nơi sáu bộ sưu tập biệt thự riêng biệt hội tụ vẻ đẹp nhiệt đới, nét thanh lịch cổ điển và sự riêng tư tuyệt đối. Từ những góc vườn kín đáo và biệt thự chăm sóc sức khỏe có hồ bơi riêng đến các dinh thự rộng rãi bên bờ biển và Presidential Royal Villa độc quyền, mỗi nơi nghỉ đều được thiết kế chu đáo để mang lại kỳ lưu trú đáng nhớ cho các cặp đôi, gia đình và quý khách.",
    "Surrounded by lush tropical gardens or overlooking breathtaking ocean views, our villas feature elegant bedrooms, private swimming pools, inviting indoor and outdoor living spaces, and carefully curated amenities. Whether you seek a peaceful wellness escape, a luxurious family retreat, or an extraordinary private estate with personalized butler and concierge services, The Grand Haven offers an accommodation experience tailored to your style of travel.": "Bao quanh bởi những khu vườn nhiệt đới tươi tốt hoặc nhìn ra khung cảnh đại dương ngoạn mục, các biệt thự của chúng tôi có phòng ngủ thanh lịch, hồ bơi riêng, không gian sống trong nhà và ngoài trời ấm cúng cùng tiện nghi được tuyển chọn kỹ lưỡng. Dù bạn tìm một nơi nghỉ dưỡng yên bình, một kỳ nghỉ sang trọng cho gia đình hay một dinh thự riêng đặc biệt với dịch vụ quản gia và lễ tân cá nhân hóa, The Grand Haven đều mang đến trải nghiệm lưu trú phù hợp với phong cách du lịch của bạn.",
    "Unwind beside your private pool, enjoy the serenity of your own garden, or take in the ocean breeze from a sunlit terrace. With signature dining, spa and wellness experiences, and personalized services available throughout the resort, every stay invites you to slow down, reconnect, and experience tropical luxury at its finest.": "Thư giãn bên hồ bơi riêng, tận hưởng sự thanh bình của khu vườn của bạn hoặc đón làn gió biển trên sân hiên ngập nắng. Với ẩm thực đặc trưng, trải nghiệm spa và chăm sóc sức khỏe cùng các dịch vụ cá nhân hóa trên khắp khu nghỉ dưỡng, mỗi kỳ lưu trú đều mời gọi bạn sống chậm lại, kết nối lại và cảm nhận sự sang trọng nhiệt đới ở mức tinh túy nhất.",
    "incl. taxes & fees": "đã gồm thuế & phí",
    "Discover a peaceful tropical hideaway where classical resort elegance meets the natural beauty of lush gardens. Garden Serenity Villa is made for couples who want privacy and calm: a private plunge pool, a secluded garden, and warm natural materials that feel refined yet welcoming. Wake up surrounded by greenery, linger over a quiet morning on your terrace, or sink into the freestanding bathtub after a day at the resort. Every detail invites you to slow down.": "Khám phá chốn ẩn mình nhiệt đới yên bình, nơi nét thanh lịch cổ điển của khu nghỉ dưỡng gặp vẻ đẹp tự nhiên của những khu vườn xanh mướt. Garden Serenity Villa dành cho các cặp đôi muốn sự riêng tư và tĩnh lặng: hồ bơi nhỏ riêng, khu vườn kín đáo và chất liệu tự nhiên ấm áp, tinh tế mà vẫn thân thiện. Thức dậy giữa màu xanh cây cỏ, nán lại một buổi sáng yên tĩnh trên sân hiên hoặc ngâm mình trong bồn tắm đứng độc lập sau một ngày ở khu nghỉ dưỡng. Mọi chi tiết đều mời gọi bạn sống chậm lại.",
    "Reconnect with yourself in a villa designed around privacy, relaxation, and well-being. Surrounded by tropical greenery, the Private Pool Wellness Villa pairs natural finishes with a private swimming pool, an inviting outdoor lounge, and a calm atmosphere inspired by Bali's wellness traditions. Begin the day with a swim, take herbal tea on the terrace, or spend a quiet afternoon in your own sanctuary. It is a balance of tropical comfort and understated luxury for couples seeking a restorative escape.": "Kết nối lại với chính mình trong một biệt thự được thiết kế xoay quanh sự riêng tư, thư giãn và sức khỏe. Giữa không gian xanh nhiệt đới, Private Pool Wellness Villa kết hợp hoàn thiện tự nhiên với hồ bơi riêng, khu thư giãn ngoài trời ấm cúng và bầu không khí tĩnh lặng lấy cảm hứng từ truyền thống chăm sóc sức khỏe của Bali. Bắt đầu ngày mới bằng một vòng bơi, nhâm nhi trà thảo mộc trên sân hiên hoặc dành một buổi chiều yên tĩnh trong thánh địa của riêng bạn. Đó là sự cân bằng giữa tiện nghi nhiệt đới và sang trọng kín đáo dành cho các cặp đôi tìm kiếm một chuyến nghỉ dưỡng phục hồi.",
    "Panoramic sea views meet spacious interiors and refined tropical design. With two bedrooms, a private infinity swimming pool and an ocean-facing terrace, the Oceanfront Wellness Villa gives families and small groups comfort and privacy in equal measure. Watch the ocean from your terrace, gather in the living and dining area, or float in your infinity pool as the sea breeze drifts through. Every space brings the calm of the coast into your stay.": "Tầm nhìn toàn cảnh ra biển hòa cùng nội thất rộng rãi và thiết kế nhiệt đới tinh tế. Với hai phòng ngủ, hồ bơi vô cực riêng và sân hiên hướng biển, Oceanfront Wellness Villa mang đến cho gia đình và nhóm nhỏ sự thoải mái và riêng tư ngang nhau. Ngắm đại dương từ sân hiên, quây quần trong khu phòng khách và phòng ăn, hoặc thả mình trong hồ bơi vô cực khi gió biển lùa qua. Mỗi không gian đều mang sự bình yên của bờ biển vào kỳ nghỉ của bạn.",
    "Classical architectural details, natural stone, and warm teakwood give Heritage Garden Residence an atmosphere of understated grandeur. Set in a private tropical garden, this three-bedroom residence is a welcoming retreat for families and groups who want privacy and time together. Swim in your private pool, share leisurely meals in the dining area, or unwind in the outdoor lounge among lush greenery. It brings the comfort of a private home together with the hospitality of a luxury resort.": "Chi tiết kiến trúc cổ điển, đá tự nhiên và gỗ tếch ấm áp tạo cho Heritage Garden Residence bầu không khí trang nhã, kín đáo. Tọa lạc trong khu vườn nhiệt đới riêng, dinh thự ba phòng ngủ này là nơi nghỉ ngơi thân mật cho gia đình và nhóm bạn muốn có sự riêng tư và thời gian bên nhau. Bơi trong hồ bơi riêng, cùng nhau thưởng thức bữa ăn thong thả tại khu ăn uống hoặc thư giãn ở khu ngoài trời giữa màu xanh tươi mát. Nơi đây kết hợp sự ấm cúng của một ngôi nhà riêng với lòng hiếu khách của một khu nghỉ dưỡng sang trọng.",
    "Exceptional space and privacy define The Grand Haven Estate, a signature residence of classical tropical architecture, elegant interiors, and expansive private grounds. Four bedrooms, a large swimming pool, and generous living spaces make it the resort's most exclusive home for families and groups. Gather in the grand living room, share long meals in the private dining area, or spend an afternoon among the tropical gardens. For a special occasion or simply time together, it offers the freedom of a private residence with personalised resort hospitality.": "Không gian rộng lớn và sự riêng tư tuyệt đối làm nên The Grand Haven Estate, dinh thự đặc trưng với kiến trúc nhiệt đới cổ điển, nội thất thanh lịch và khuôn viên riêng rộng mênh mông. Bốn phòng ngủ, hồ bơi lớn và các không gian sống phóng khoáng biến đây thành ngôi nhà độc quyền nhất của khu nghỉ dưỡng dành cho gia đình và nhóm bạn. Quây quần trong phòng khách lớn, cùng thưởng thức những bữa ăn dài trong khu ăn uống riêng hoặc dành một buổi chiều giữa những khu vườn nhiệt đới. Cho một dịp đặc biệt hay đơn giản là thời gian bên nhau, nơi đây mang lại sự tự do của một dinh thự riêng cùng lòng hiếu khách cá nhân hóa của khu nghỉ dưỡng.",
    "The highest expression of exclusivity at The Grand Haven: an oceanfront residence where timeless royal elegance meets refined tropical architecture. Expansive living areas, five bedrooms, and sweeping ocean views are made for distinguished guests who value privacy, prestige, and personal service. Spend the day by the private infinity pool, host an elegant dinner in the formal dining room, or retreat to the entertainment room and the dedicated wellness suite. With a butler, a personal concierge, and VIP privileges, every detail is arranged for families, VIP travellers, and life's most memorable occasions.": "Đỉnh cao của sự độc quyền tại The Grand Haven: một dinh thự bên bờ biển, nơi nét thanh lịch hoàng gia vượt thời gian gặp kiến trúc nhiệt đới tinh tế. Không gian sống rộng lớn, năm phòng ngủ và tầm nhìn bao quát ra đại dương dành cho những vị khách quý trọng sự riêng tư, đẳng cấp và dịch vụ cá nhân. Dành cả ngày bên hồ bơi vô cực riêng, tổ chức bữa tối thanh lịch trong phòng ăn trang trọng hoặc nghỉ ngơi trong phòng giải trí và phòng chăm sóc sức khỏe riêng. Với quản gia, lễ tân cá nhân và đặc quyền VIP, mọi chi tiết đều được sắp đặt cho gia đình, khách VIP và những dịp đáng nhớ nhất của cuộc đời.",
    "The Grand Haven — A Tropical Sanctuary": "The Grand Haven — Thánh địa nhiệt đới",
    "Discover a peaceful tropical hideaway where classical resort elegance meets the natural beauty of lush gardens. Garden Serenity Villa is made for couples who want privacy and calm: a private plunge pool, a secluded garden, and warm natural materials that feel refined yet welcoming.": "Khám phá chốn ẩn mình nhiệt đới yên bình, nơi nét thanh lịch cổ điển của khu nghỉ dưỡng gặp vẻ đẹp tự nhiên của những khu vườn xanh mướt. Garden Serenity Villa dành cho các cặp đôi muốn sự riêng tư và tĩnh lặng: hồ bơi nhỏ riêng, khu vườn kín đáo và chất liệu tự nhiên ấm áp, tinh tế mà vẫn thân thiện.",
    "Wake up surrounded by greenery, linger over a quiet morning on your terrace, or sink into the freestanding bathtub after a day at the resort. Every detail invites you to slow down.": "Thức dậy giữa màu xanh cây cỏ, nán lại một buổi sáng yên tĩnh trên sân hiên hoặc ngâm mình trong bồn tắm đứng độc lập sau một ngày ở khu nghỉ dưỡng. Mọi chi tiết đều mời gọi bạn sống chậm lại.",
    "PRIVATE GARDEN VIEW": "HƯỚNG VƯỜN RIÊNG",
    "TROPICAL GARDEN VIEW": "HƯỚNG VƯỜN NHIỆT ĐỚI",
    "PANORAMIC OCEAN VIEW": "HƯỚNG BIỂN TOÀN CẢNH",
    "PRIVATE TROPICAL GARDEN": "VƯỜN NHIỆT ĐỚI RIÊNG",
    "Private Garden View": "Hướng vườn riêng",
    "Tropical Garden View": "Hướng vườn nhiệt đới",
    "Panoramic Ocean View": "Hướng biển toàn cảnh",
    "Private Tropical Garden": "Vườn nhiệt đới riêng",
    "Room Features": "Tiện nghi phòng",
    "Perks & Benefits": "Đặc quyền & Lợi ích",
    "Private plunge pool and tropical garden": "Hồ bơi nhỏ riêng và vườn nhiệt đới",
    "Outdoor terrace": "Sân hiên ngoài trời",
    "Freestanding bathtub and rain shower": "Bồn tắm đứng độc lập và vòi sen mưa",
    "Natural stone bathroom": "Phòng tắm ốp đá tự nhiên",
    "King-size bed": "Giường cỡ King",
    "Air conditioning": "Điều hòa không khí",
    "Flat-screen TV": "TV màn hình phẳng",
    "Minibar": "Minibar",
    "Tea and coffee facilities": "Tiện nghi pha trà và cà phê",
    "Wardrobe and personal safe": "Tủ quần áo và két an toàn cá nhân",
    "A welcome drink, seasonal fresh fruits, and herbal tea await on arrival.": "Thức uống chào đón, trái cây tươi theo mùa và trà thảo mộc đã sẵn sàng khi bạn đến.",
    "Relax in the privacy of your own plunge pool and tropical garden.": "Thư giãn trong sự riêng tư của hồ bơi nhỏ và khu vườn nhiệt đới của bạn.",
    "Enjoy the shared swimming pool, gardens, and scheduled group wellness activities of the resort.": "Tận hưởng hồ bơi chung, các khu vườn và những hoạt động chăm sóc sức khỏe theo nhóm theo lịch của khu nghỉ dưỡng.",
    "Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.": "Bữa sáng, liệu trình spa và ẩm thực đặc biệt chỉ được bao gồm trong gói bạn chọn. Bed & Breakfast là gói mặc định; các liệu trình và trải nghiệm khác có thể bổ sung với chi phí thêm.",
    "Other villas": "Các biệt thự khác",
    "See all villas": "Xem tất cả biệt thự",
    "Villa": "Biệt thự",
    "Bathtub and rain shower": "Bồn tắm và vòi sen mưa",
    "Reconnect with yourself in a villa designed around privacy, relaxation, and well-being. Surrounded by tropical greenery, the Private Pool Wellness Villa pairs natural finishes with a private swimming pool, an inviting outdoor lounge, and a calm atmosphere inspired by Bali's wellness traditions.": "Kết nối lại với chính mình trong một biệt thự được thiết kế xoay quanh sự riêng tư, thư giãn và sức khỏe. Giữa không gian xanh nhiệt đới, Private Pool Wellness Villa kết hợp hoàn thiện tự nhiên với hồ bơi riêng, khu thư giãn ngoài trời ấm cúng và bầu không khí tĩnh lặng lấy cảm hứng từ truyền thống chăm sóc sức khỏe của Bali.",
    "Panoramic sea views meet spacious interiors and refined tropical design. With two bedrooms, a private infinity swimming pool and an ocean-facing terrace, the Oceanfront Wellness Villa gives families and small groups comfort and privacy in equal measure.": "Tầm nhìn toàn cảnh ra biển hòa cùng nội thất rộng rãi và thiết kế nhiệt đới tinh tế. Với hai phòng ngủ, hồ bơi vô cực riêng và sân hiên hướng biển, Oceanfront Wellness Villa mang đến cho gia đình và nhóm nhỏ sự thoải mái và riêng tư ngang nhau.",
    "Classical architectural details, natural stone, and warm teakwood give Heritage Garden Residence an atmosphere of understated grandeur. Set in a private tropical garden, this three-bedroom residence is a welcoming retreat for families and groups who want privacy and time together.": "Chi tiết kiến trúc cổ điển, đá tự nhiên và gỗ tếch ấm áp tạo cho Heritage Garden Residence bầu không khí trang nhã, kín đáo. Tọa lạc trong khu vườn nhiệt đới riêng, dinh thự ba phòng ngủ này là nơi nghỉ ngơi thân mật cho gia đình và nhóm bạn muốn có sự riêng tư và thời gian bên nhau.",
    "Exceptional space and privacy define The Grand Haven Estate, a signature residence of classical tropical architecture, elegant interiors, and expansive private grounds. Four bedrooms, a large swimming pool, and generous living spaces make it the resort's most exclusive home for families and groups.": "Không gian rộng lớn và sự riêng tư tuyệt đối làm nên The Grand Haven Estate, dinh thự đặc trưng với kiến trúc nhiệt đới cổ điển, nội thất thanh lịch và khuôn viên riêng rộng mênh mông. Bốn phòng ngủ, hồ bơi lớn và các không gian sống phóng khoáng biến đây thành ngôi nhà độc quyền nhất của khu nghỉ dưỡng dành cho gia đình và nhóm bạn.",
    "The highest expression of exclusivity at The Grand Haven: an oceanfront residence where timeless royal elegance meets refined tropical architecture. Expansive living areas, five bedrooms, and sweeping ocean views are made for distinguished guests who value privacy, prestige, and personal service.": "Đỉnh cao của sự độc quyền tại The Grand Haven: một dinh thự bên bờ biển, nơi nét thanh lịch hoàng gia vượt thời gian gặp kiến trúc nhiệt đới tinh tế. Không gian sống rộng lớn, năm phòng ngủ và tầm nhìn bao quát ra đại dương dành cho những vị khách quý trọng sự riêng tư, đẳng cấp và dịch vụ cá nhân.",
    "Read more": "Xem thêm",
    "Key facts": "Thông tin chính",
    "The Grand Haven — Your Private Sanctuary for Rest and Renewal": "The Grand Haven — Thánh địa riêng tư để nghỉ ngơi và hồi sinh",
    "Begin the day with a swim, take herbal tea on the terrace, or spend a quiet afternoon in your own sanctuary. It is a balance of tropical comfort and understated luxury for couples seeking a restorative escape.": "Bắt đầu ngày mới bằng một vòng bơi, nhâm nhi trà thảo mộc trên sân hiên hoặc dành một buổi chiều yên tĩnh trong thánh địa của riêng bạn. Đó là sự cân bằng giữa tiện nghi nhiệt đới và sang trọng kín đáo dành cho các cặp đôi tìm kiếm một chuyến nghỉ dưỡng phục hồi.",
    "Private swimming pool": "Hồ bơi riêng",
    "Private terrace and outdoor lounge": "Sân hiên riêng và khu thư giãn ngoài trời",
    "Freestanding soaking bathtub and rain shower": "Bồn ngâm đứng độc lập và vòi sen mưa",
    "Wellness tea corner": "Góc trà thảo mộc",
    "Enjoy your own swimming pool and outdoor relaxation area.": "Tận hưởng hồ bơi riêng và khu thư giãn ngoài trời của bạn.",
    "Join the scheduled group yoga and mindfulness sessions held at the resort.": "Tham gia các buổi yoga và thiền chánh niệm theo nhóm được tổ chức tại khu nghỉ dưỡng theo lịch.",
    "The Grand Haven — Where the Ocean Becomes Your Sanctuary": "The Grand Haven — Nơi đại dương trở thành thánh địa của bạn",
    "Watch the ocean from your terrace, gather in the living and dining area, or float in your infinity pool as the sea breeze drifts through. Every space brings the calm of the coast into your stay.": "Ngắm đại dương từ sân hiên, quây quần trong khu phòng khách và phòng ăn, hoặc thả mình trong hồ bơi vô cực khi gió biển lùa qua. Mỗi không gian đều mang sự bình yên của bờ biển vào kỳ nghỉ của bạn.",
    "Two bedrooms, master with king-size bed": "Hai phòng ngủ, phòng chính có giường cỡ King",
    "Private infinity swimming pool": "Hồ bơi vô cực riêng",
    "Ocean-facing terrace": "Sân hiên hướng biển",
    "Living room and private dining area": "Phòng khách và khu ăn uống riêng",
    "Two private bathrooms": "Hai phòng tắm riêng",
    "Flat-screen TVs": "TV màn hình phẳng",
    "Wardrobes and personal safes": "Tủ quần áo và két an toàn cá nhân",
    "Relax in your private infinity pool with the ocean before you.": "Thư giãn trong hồ bơi vô cực riêng với đại dương trải dài trước mắt.",
    "The Grand Haven — Timeless Grandeur, Surrounded by Nature": "The Grand Haven — Vẻ tráng lệ vượt thời gian giữa thiên nhiên",
    "Swim in your private pool, share leisurely meals in the dining area, or unwind in the outdoor lounge among lush greenery. It brings the comfort of a private home together with the hospitality of a luxury resort.": "Bơi trong hồ bơi riêng, cùng nhau thưởng thức bữa ăn thong thả tại khu ăn uống hoặc thư giãn ở khu ngoài trời giữa màu xanh tươi mát. Nơi đây kết hợp sự ấm cúng của một ngôi nhà riêng với lòng hiếu khách của một khu nghỉ dưỡng sang trọng.",
    "Three bedrooms, master with king-size bed": "Ba phòng ngủ, phòng chính có giường cỡ King",
    "Private swimming pool and tropical garden": "Hồ bơi riêng và vườn nhiệt đới",
    "Living room, private dining area, and outdoor lounge": "Phòng khách, khu ăn uống riêng và khu thư giãn ngoài trời",
    "Private terrace": "Sân hiên riêng",
    "Three private bathrooms": "Ba phòng tắm riêng",
    "Bathtub in selected bathrooms and rain showers": "Bồn tắm ở một số phòng tắm và vòi sen mưa",
    "Make the most of your private pool, garden, and outdoor gathering spaces.": "Tận dụng tối đa hồ bơi riêng, khu vườn và các không gian sum họp ngoài trời.",
    "Enjoy the shared resort facilities and scheduled group wellness activities.": "Tận hưởng các tiện ích chung của khu nghỉ dưỡng và hoạt động chăm sóc sức khỏe theo nhóm theo lịch.",
    "Concierge assistance is available for restaurant and wellness reservations.": "Lễ tân hỗ trợ đặt nhà hàng và dịch vụ chăm sóc sức khỏe.",
    "The Grand Haven — An Exceptional Retreat, Entirely Your Own": "The Grand Haven — Chốn nghỉ dưỡng đặc biệt, hoàn toàn của riêng bạn",
    "Gather in the grand living room, share long meals in the private dining area, or spend an afternoon among the tropical gardens. For a special occasion or simply time together, it offers the freedom of a private residence with personalised resort hospitality.": "Quây quần trong phòng khách lớn, cùng thưởng thức những bữa ăn dài trong khu ăn uống riêng hoặc dành một buổi chiều giữa những khu vườn nhiệt đới. Cho một dịp đặc biệt hay đơn giản là thời gian bên nhau, nơi đây mang lại sự tự do của một dinh thự riêng cùng lòng hiếu khách cá nhân hóa của khu nghỉ dưỡng.",
    "Four bedrooms, master with king-size bed": "Bốn phòng ngủ, phòng chính có giường cỡ King",
    "Large private swimming pool": "Hồ bơi riêng cỡ lớn",
    "Expansive tropical gardens": "Những khu vườn nhiệt đới rộng lớn",
    "Grand living room and spacious dining area": "Phòng khách lớn và khu ăn uống rộng rãi",
    "Outdoor lounge areas and private terraces": "Khu thư giãn ngoài trời và các sân hiên riêng",
    "Four private bathrooms": "Bốn phòng tắm riêng",
    "Premium minibar": "Minibar cao cấp",
    "A signature welcome drink, seasonal fresh fruits, and herbal tea await on arrival.": "Thức uống chào đón đặc trưng, trái cây tươi theo mùa và trà thảo mộc đã sẵn sàng khi bạn đến.",
    "Enjoy exclusive use of the estate's swimming pool, gardens, and terraces.": "Độc quyền sử dụng hồ bơi, khu vườn và các sân hiên của dinh thự.",
    "Concierge assistance is available for dining, spa, and resort arrangements.": "Lễ tân hỗ trợ đặt bàn ăn, spa và các sắp xếp trong khu nghỉ dưỡng.",
    "The Grand Haven — The Ultimate Expression of Royal Luxury": "The Grand Haven — Đỉnh cao của sự sang trọng hoàng gia",
    "Spend the day by the private infinity pool, host an elegant dinner in the formal dining room, or retreat to the entertainment room and the dedicated wellness suite. With a butler, a personal concierge, and VIP privileges, every detail is arranged for families, VIP travellers, and life's most memorable occasions.": "Dành cả ngày bên hồ bơi vô cực riêng, tổ chức bữa tối thanh lịch trong phòng ăn trang trọng hoặc nghỉ ngơi trong phòng giải trí và phòng chăm sóc sức khỏe riêng. Với quản gia, lễ tân cá nhân và đặc quyền VIP, mọi chi tiết đều được sắp đặt cho gia đình, khách VIP và những dịp đáng nhớ nhất của cuộc đời.",
    "Five bedrooms, each with a private bathroom": "Năm phòng ngủ, mỗi phòng có phòng tắm riêng",
    "Grand living room and formal dining area": "Phòng khách lớn và khu ăn uống trang trọng",
    "Private entertainment room": "Phòng giải trí riêng",
    "Dedicated wellness suite": "Phòng chăm sóc sức khỏe riêng biệt",
    "Marble bathrooms with soaking bathtubs": "Phòng tắm ốp đá cẩm thạch với bồn ngâm",
    "Ocean-facing terraces and expansive tropical gardens": "Sân hiên hướng biển và những khu vườn nhiệt đới rộng lớn",
    "Personal wardrobes and safes": "Tủ quần áo và két an toàn riêng",
    "A signature welcome experience with seasonal fresh fruits and premium amenities.": "Trải nghiệm chào đón đặc trưng cùng trái cây tươi theo mùa và tiện nghi cao cấp.",
    "Exclusive VIP lounge access during your stay.": "Sử dụng phòng chờ VIP độc quyền trong suốt kỳ lưu trú.",
    "Private airport transfers, subject to advance arrangement.": "Đưa đón sân bay riêng, cần sắp xếp trước.",
    "One signature spa treatment per guest per stay, for up to ten guests, subject to reservation and availability.": "Một liệu trình spa đặc trưng cho mỗi khách trong mỗi kỳ lưu trú, tối đa mười khách, tùy theo đặt chỗ và tình trạng sẵn có.",
    "Dedicated butler service and personalised concierge assistance throughout your stay.": "Dịch vụ quản gia riêng và hỗ trợ lễ tân cá nhân hóa trong suốt kỳ lưu trú.",
    "Private use of the infinity pool, tropical gardens, and ocean-facing terraces.": "Sử dụng riêng hồ bơi vô cực, khu vườn nhiệt đới và các sân hiên hướng biển.",
    "Search availability &rarr;": "Tìm phòng trống →",
    "Search availability": "Tìm phòng trống",
    "SEARCH AVAILABILITY": "TÌM PHÒNG TRỐNG",
    "Discover more &rarr;": "Khám phá thêm →",
    "Discover more": "Khám phá thêm",
    "View all villas &rarr;": "Xem tất cả biệt thự →",
    "View all villas": "Xem tất cả biệt thự",
    "Spa & therapy": "Spa & Trị liệu",
    "Spa &amp; therapy": "Spa & Trị liệu",
    "Spa & Therapy": "Spa & Trị liệu",
    "Spa &amp; Therapy": "Spa & Trị liệu",
    "Villas & Suites": "Biệt thự & Phòng Suite",
    "Villas &amp; Suites": "Biệt thự & Phòng Suite",
    "From ": "Từ ",
    " / night": " / đêm",
    "Select date": "Chọn ngày",
    "Our villas are being prepared. Please check back shortly.": "Các biệt thự của chúng tôi đang được chuẩn bị. Vui lòng quay lại sau.",
    "Garden Serenity Villa": "Biệt thự Garden Serenity",
    "Private Pool Wellness Villa": "Biệt thự Private Pool Wellness",
    "Oceanfront Wellness Villa": "Biệt thự Oceanfront Wellness",
    "Heritage Garden Residence": "Dinh thự Heritage Garden",
    "The Grand Haven Estate": "Dinh thự The Grand Haven Estate",
    "Presidential Royal Villa": "Biệt thự Tổng thống Presidential Royal",
    "Elena &amp; Marc": "Elena & Marc",
    "Five nights &middot; Tide Pavilion": "Năm đêm · Tide Pavilion",
    "Check-in: 3:00 PM": "Nhận phòng: 15:00",
    "Check-out: 12:00 PM": "Trả phòng: 12:00",
    "© 2026 The Grand Haven. All rights reserved.": "© 2026 The Grand Haven. Bảo lưu mọi quyền.",
    "&copy; 2026 The Grand Haven. All rights reserved.": "© 2026 The Grand Haven. Bảo lưu mọi quyền.",
    "FAQs": "Câu hỏi thường gặp",
    "Privacy Policy": "Chính sách bảo mật",
    "Terms of Stay": "Điều khoản lưu trú",
    "Cookie Preferences": "Tùy chọn Cookie",
    "Accessibility": "Hỗ trợ tiếp cận",
    // ── Navigation, Brand & Core Header ─────────────────────────────
    'The Grand Haven': 'The Grand Haven',
    'THE GRAND HAVEN': 'THE GRAND HAVEN',
    'PRIVATE ISLAND RETREAT': 'KHU NGH\u1EC8 D\u01AF\u1EE0NG \u0110\u1EA2O RI\u00CANG T\u01AF',
    'Private island retreat': 'Khu ngh\u1EC9 d\u01B0\u1EE1ng \u0111\u1EA3o ri\u00EAng t\u01B0',
    'A private tropical retreat': 'Khu ngh\u1EC9 d\u01B0\u1EE1ng nhi\u1EC7t \u0111\u1EDBi ri\u00EAng t\u01B0',
    'A Secluded Tropical Retreat': 'Khu ngh\u1EC9 d\u01B0\u1EE1ng nhi\u1EC7t \u0111\u1EDBi ri\u00EAng t\u01B0',
    'A secluded tropical retreat': 'Khu ngh\u1EC9 d\u01B0\u1EE1ng nhi\u1EC7t \u0111\u1EDBi ri\u00EAng t\u01B0',
    'Luxury Wellness Resort & Spa': 'Khu ngh\u1EC9 d\u01B0\u1EE1ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe & Spa cao c\u1EA5p',
    'Wellness Resort & Holistic Healing': 'Khu ngh\u1EC9 d\u01B0\u1EE1ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe & Tr\u1ECB li\u1EC7u to\u00E0n di\u1EC7n',
    'A quieter world, held just for you.': 'M\u1ED9t th\u1EBF gi\u1EDBi t\u0129nh l\u1EB7ng h\u01A1n, d\u00E0nh ri\u00EAng cho b\u1EA1n.',
    'Secluded beachfront pavilions, botanical spa therapies and private dining tailored entirely to the unhurried rhythm of your island stay.': 'Nh\u1EEFng gian bi\u1EC7t th\u1EF1 ven bi\u1EC3n bi\u1EC7t l\u1EADp, li\u1EC7u ph\u00E1p spa th\u1EA3o m\u1ED9c v\u00E0 \u1EA9m th\u1EF1c ri\u00EAng t\u01B0 \u0111\u01B0\u1EE3c thi\u1EBFt k\u1EBF h\u00F2a quy\u1EC7n v\u1EDBi nh\u1ECBp s\u1ED1ng thong th\u1EA3 tr\u00EAn \u0111\u1EA3o.',
    'Secluded villas, restorative rituals and island dining shaped around the natural rhythm of your stay.': 'Nh\u1EEFng bi\u1EC7t th\u1EF1 bi\u1EC7t l\u1EADp, nghi th\u1EE9c ph\u1EE5c h\u1ED3i v\u00E0 \u1EA9m th\u1EF1c \u0111\u1EA3o h\u00F2a v\u00E0o nh\u1ECBp s\u1ED1ng t\u1EF1 nhi\u00EAn c\u1EE7a b\u1EA1n.',
    'Begin your retreat': 'B\u1EAFt \u0111\u1EA7u k\u1EF3 ngh\u1EC9 d\u01B0\u1EE1ng',
    'Your information is secure': 'Th\u00F4ng tin c\u1EE7a b\u1EA1n \u0111\u01B0\u1EE3c b\u1EA3o m\u1EADt tuy\u1EC7t \u0111\u1ED1i',
    'Home': 'Trang ch\u1EE7',
    'Villas': 'Bi\u1EC7t th\u1EF1',
    'Villas & Suites': 'Bi\u1EC7t th\u1EF1 & Ph\u00F2ng Suite',
    'Retreat Packages': 'G\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng',
    'Dining': '\u1EA8m th\u1EF1c',
    'Spa': 'Spa',
    'Spa & Therapy': 'Spa & Tr\u1ECB li\u1EC7u',
    'Spa &amp; Therapy': 'Spa & Tr\u1ECB li\u1EC7u',
    'Experiences': 'Tr\u1EA3i nghi\u1EC7m',
    'Check availability': 'Ki\u1EC3m tra ph\u00F2ng tr\u1ED1ng',
    'CHECK AVAILABILITY': 'KI\u1EC2M TRA PH\u00D2NG TR\u1ED0NG',
    'BOOK NOW': '\u0110\u1EB6T NGAY',
    'Book Now': '\u0110\u1EB7t ngay',
    'Book now': '\u0110\u1EB7t ngay',
    'Sign in / Join us now': '\u0110\u0103ng nh\u1EADp / \u0110\u0103ng k\u00FD',
    'Sign in': '\u0110\u0103ng nh\u1EADp',
    'Sign In': '\u0110\u0103ng nh\u1EADp'
  };

  // C\u00E1c c\u1EE5m t\u1EEB \u0111\u01B0\u1EE3c t\u00E1ch nh\u00F3m \u0111\u1EC3 d\u1EC5 qu\u1EA3n l\u00FD v\u00E0 n\u1EA1p \u0111\u1EA7y \u0111\u1EE7
  const extraEnToVi = {
    // \u2500\u2500 Auth & Member \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Join us now': '\u0110\u0103ng k\u00FD ngay',
    'Log In': '\u0110\u0103ng nh\u1EADp',
    'Log in': '\u0110\u0103ng nh\u1EADp',
    'Sign Out': '\u0110\u0103ng xu\u1EA5t',
    'Sign out': '\u0110\u0103ng xu\u1EA5t',
    'Log Out': '\u0110\u0103ng xu\u1EA5t',
    'Log out': '\u0110\u0103ng xu\u1EA5t',
    'Logout': '\u0110\u0103ng xu\u1EA5t',
    'Dashboard': 'B\u1EA3ng \u0111i\u1EC1u khi\u1EC3n',
    'Overview': 'T\u1ED5ng quan',
    'Profile': 'H\u1ED3 s\u01A1',
    'My Bookings': '\u0110\u1EB7t ph\u00F2ng c\u1EE7a t\u00F4i',
    'Itinerary': 'L\u1ECBch tr\u00ECnh',
    'Folio': 'H\u00F3a \u0111\u01A1n & Chi ph\u00ED',
    'Guest portal': 'C\u1ED5ng kh\u00E1ch h\u00E0ng',
    'My account': 'T\u00E0i kho\u1EA3n c\u1EE7a t\u00F4i',
    'My Account': 'T\u00E0i kho\u1EA3n c\u1EE7a t\u00F4i',
    'Account settings': 'C\u00E0i \u0111\u1EB7t t\u00E0i kho\u1EA3n',
    'Account Settings': 'C\u00E0i \u0111\u1EB7t t\u00E0i kho\u1EA3n',
    'Guest portal \u00B7 My account': 'C\u1ED5ng kh\u00E1ch h\u00E0ng \u00B7 T\u00E0i kho\u1EA3n c\u1EE7a t\u00F4i',
    'A little care for your peace of mind.': 'M\u1ED9t ch\u00FAt ch\u0103m s\u00F3c cho s\u1EF1 an t\u00E2m c\u1EE7a b\u1EA1n.',
    'Illustrative account & security settings': 'C\u00E0i \u0111\u1EB7t t\u00E0i kho\u1EA3n & b\u1EA3o m\u1EADt',
    'Manage your contact details, communication preferences and sign-in security.': 'Qu\u1EA3n l\u00FD th\u00F4ng tin li\u00EAn h\u1EC7, t\u00F9y ch\u1ECDn th\u00F4ng b\u00E1o v\u00E0 b\u1EA3o m\u1EADt \u0111\u0103ng nh\u1EADp.',
    'Account & contact details': 'Th\u00F4ng tin t\u00E0i kho\u1EA3n & li\u00EAn h\u1EC7',
    'Account & Contact Details': 'Th\u00F4ng tin t\u00E0i kho\u1EA3n & li\u00EAn h\u1EC7',
    'Keep your details up to date so our guest team can reach you.': 'C\u1EADp nh\u1EADt th\u00F4ng tin \u0111\u1EC3 \u0111\u1ED9i ng\u0169 h\u1ED7 tr\u1EE3 li\u00EAn h\u1EC7 v\u1EDBi b\u1EA1n chu \u0111\u00E1o nh\u1EA5t.',
    'SAVED \u00B7 ACTIVE': '\u0110\u00C3 L\u01AFU \u00B7 HO\u1EA0T \u0110\u1ED8NG',
    'Full name': 'H\u1ECD v\u00E0 t\u00EAn',
    'First Name': 'T\u00EAn',
    'First name': 'T\u00EAn',
    'Last Name': 'H\u1ECD',
    'Last name': 'H\u1ECD',
    'Email': 'Email',
    'EMAIL': 'EMAIL',
    'Email Address': '\u0110\u1ECBa ch\u1EC9 email',
    'Email address': '\u0110\u1ECBa ch\u1EC9 email',
    'Email Or Member ID': 'Email ho\u1EB7c M\u00E3 h\u1ED9i vi\u00EAn',
    'Email or Member ID': 'Email ho\u1EB7c M\u00E3 h\u1ED9i vi\u00EAn',
    'Phone': 'S\u1ED1 \u0111i\u1EC7n tho\u1EA1i',
    'Phone Number': 'S\u1ED1 \u0111i\u1EC7n tho\u1EA1i',
    'Phone number': 'S\u1ED1 \u0111i\u1EC7n tho\u1EA1i',
    'Primary email': 'Email ch\u00EDnh',
    'Mobile number': 'S\u1ED1 di \u0111\u1ED9ng',
    'Country / Region': 'Qu\u1ED1c gia / Khu v\u1EF1c',
    'Password': 'M\u1EADt kh\u1EA9u',
    'Current password': 'M\u1EADt kh\u1EA9u hi\u1EC7n t\u1EA1i',
    'New password': 'M\u1EADt kh\u1EA9u m\u1EDBi',
    'Confirm password': 'X\u00E1c nh\u1EADn m\u1EADt kh\u1EA9u',
    'Confirm Password': 'X\u00E1c nh\u1EADn m\u1EADt kh\u1EA9u',
    'Confirm new password': 'X\u00E1c nh\u1EADn m\u1EADt kh\u1EA9u m\u1EDBi',
    'Repeat chosen password': 'Nh\u1EADp l\u1EA1i m\u1EADt kh\u1EA9u \u0111\u00E3 ch\u1ECDn',
    'Enter your password': 'Nh\u1EADp m\u1EADt kh\u1EA9u c\u1EE7a b\u1EA1n',
    'Choose a new password to update your sign-in.': 'Ch\u1ECDn m\u1EADt kh\u1EA9u m\u1EDBi \u0111\u1EC3 c\u1EADp nh\u1EADt th\u00F4ng tin \u0111\u0103ng nh\u1EADp c\u1EE7a b\u1EA1n.',
    'Update password': 'C\u1EADp nh\u1EADt m\u1EADt kh\u1EA9u',
    'Forgot your password?': 'Qu\u00EAn m\u1EADt kh\u1EA9u?',
    'Forgot password?': 'Qu\u00EAn m\u1EADt kh\u1EA9u?',
    'Remember me': 'Ghi nh\u1EDB \u0111\u0103ng nh\u1EADp',
    'Remember this device': 'Ghi nh\u1EDB thi\u1EBFt b\u1ECB n\u00E0y',
    'Show': 'Hi\u1EC7n',
    'Hide': '\u1EA8n',
    "Don't have an account?": 'Ch\u01B0a c\u00F3 t\u00E0i kho\u1EA3n?',
    "Don't have an account? Join us now": 'Ch\u01B0a c\u00F3 t\u00E0i kho\u1EA3n? \u0110\u0103ng k\u00FD ngay',
    'Already a Grand Haven member?': '\u0110\u00E3 l\u00E0 h\u1ED9i vi\u00EAn Grand Haven?',
    'Already have an account?': '\u0110\u00E3 c\u00F3 t\u00E0i kho\u1EA3n?',
    'Join Free': '\u0110\u0103ng k\u00FD mi\u1EC5n ph\u00ED',
    'Create account': 'T\u1EA1o t\u00E0i kho\u1EA3n',
    'Create your account': 'T\u1EA1o t\u00E0i kho\u1EA3n m\u1EDBi',
    'Join our retreat membership': 'Tr\u1EDF th\u00E0nh h\u1ED9i vi\u00EAn khu ngh\u1EC9 d\u01B0\u1EE1ng',
    'I agree to the Terms of Service and Privacy Policy': 'T\u00F4i \u0111\u1ED3ng \u00FD v\u1EDBi \u0110i\u1EC1u kho\u1EA3n d\u1ECBch v\u1EE5 v\u00E0 Ch\u00EDnh s\u00E1ch b\u1EA3o m\u1EADt',
    'Or continue with': 'Ho\u1EB7c ti\u1EBFp t\u1EE5c v\u1EDBi',
    'Continue with Google': 'Ti\u1EBFp t\u1EE5c v\u1EDBi Google',
    'Continue with Facebook': 'Ti\u1EBFp t\u1EE5c v\u1EDBi Facebook',
    'Try demo accounts': 'D\u00F9ng th\u1EED t\u00E0i kho\u1EA3n demo',
    'All fields are required.': 'T\u1EA5t c\u1EA3 c\u00E1c tr\u01B0\u1EDDng l\u00E0 b\u1EAFt bu\u1ED9c.',
    'All fields are required': 'T\u1EA5t c\u1EA3 c\u00E1c tr\u01B0\u1EDDng l\u00E0 b\u1EAFt bu\u1ED9c',
    'Join The Grand Haven Club \u2014 All fields are required unless marked optional.': 'Gia nh\u1EADp The Grand Haven Club \u2014 T\u1EA5t c\u1EA3 c\u00E1c tr\u01B0\u1EDDng l\u00E0 b\u1EAFt bu\u1ED9c tr\u1EEB khi \u0111\u00E1nh d\u1EA5u t\u00F9y ch\u1ECDn.',
    'Email, Member ID ho\u1EB7c Role (e.g. Admin).': 'Email, M\u00E3 h\u1ED9i vi\u00EAn ho\u1EB7c Vai tr\u00F2 (vd: Admin).',
    'B\u1EA5m v\u00E0o vai tr\u00F2 \u0111\u1EC3 t\u1EF1 \u0111\u1ED9ng \u0111i\u1EC1n t\u00E0i kho\u1EA3n & m\u1EADt kh\u1EA9u, sau \u0111\u00F3 b\u1EA5m Log In \u0111\u1EC3 \u0111\u0103ng nh\u1EADp': 'B\u1EA5m v\u00E0o vai tr\u00F2 \u0111\u1EC3 t\u1EF1 \u0111\u1ED9ng \u0111i\u1EC1n t\u00E0i kho\u1EA3n & m\u1EADt kh\u1EA9u, sau \u0111\u00F3 b\u1EA5m \u0110\u0103ng nh\u1EADp',
    'By selecting "Join Free", you agree to The Grand Haven Club Terms and Conditions and acknowledge our Privacy Statement. Members enjoy exclusive rates, digital resort keys, and reward nights.': 'B\u1EB1ng vi\u1EC7c ch\u1ECDn "\u0110\u0103ng k\u00FD mi\u1EC5n ph\u00ED", b\u1EA1n \u0111\u1ED3ng \u00FD v\u1EDBi \u0110i\u1EC1u kho\u1EA3n c\u1EE7a The Grand Haven Club v\u00E0 Ch\u00EDnh s\u00E1ch b\u1EA3o m\u1EADt. H\u1ED9i vi\u00EAn \u0111\u01B0\u1EE3c h\u01B0\u1EDFng m\u1EE9c gi\u00E1 \u01B0u \u0111\u00E3i v\u00E0 quy\u1EC1n l\u1EE3i ph\u00F2ng ngh\u1EC9.',
    'One uppercase letter': 'M\u1ED9t ch\u1EEF c\u00E1i vi\u1EBFt hoa',
    'One lowercase letter': 'M\u1ED9t ch\u1EEF c\u00E1i vi\u1EBFt th\u01B0\u1EDDng',
    'One number & special char': 'M\u1ED9t ch\u1EEF s\u1ED1 & k\u00FD t\u1EF1 \u0111\u1EB7c bi\u1EC7t',
    'At least 8 characters': 'T\u1ED1i thi\u1EC3u 8 k\u00FD t\u1EF1',
    'Use 8 to 32 characters': 'T\u1EEB 8 \u0111\u1EBFn 32 k\u00FD t\u1EF1',
    'Enter your registered email and we\'ll send you a link to reset your password.': 'Nh\u1EADp email \u0111\u00E3 \u0111\u0103ng k\u00FD c\u1EE7a b\u1EA1n \u0111\u1EC3 nh\u1EADn li\u00EAn k\u1EBFt \u0111\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u.',
    'SEND RESET LINK': 'G\u1EECI LI\u00CAN K\u1EBET \u0110\u1EB6T L\u1EA0I',
    'Send reset link': 'G\u1EEDi li\u00EAn k\u1EBFt \u0111\u1EB7t l\u1EA1i',
    'Remembered it?': '\u0110\u00E3 nh\u1EDB l\u1EA1i m\u1EADt kh\u1EA9u?',
    'Remembered it? Back to log in': '\u0110\u00E3 nh\u1EDB l\u1EA1i m\u1EADt kh\u1EA9u? Quay l\u1EA1i \u0111\u0103ng nh\u1EADp',
    'Back to log in': 'Quay l\u1EA1i \u0111\u0103ng nh\u1EADp',
    'Check your email': 'Ki\u1EC3m tra email c\u1EE7a b\u1EA1n',
    'If the email exists in our system, you will receive a password reset link within a few minutes.': 'N\u1EBFu email t\u1ED3n t\u1EA1i trong h\u1EC7 th\u1ED1ng, b\u1EA1n s\u1EBD nh\u1EADn \u0111\u01B0\u1EE3c li\u00EAn k\u1EBFt \u0111\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u trong v\u00E0i ph\u00FAt.',
    'Please also check your Spam folder.': 'Vui l\u00F2ng ki\u1EC3m tra th\u00EAm c\u1EA3 th\u01B0 m\u1EE5c Th\u01B0 r\u00E1c (Spam).',
    'Verify Email': 'X\u00E1c th\u1EF1c Email',
    '6-Digit Code': 'M\u00E3 x\u00E1c th\u1EF1c 6 ch\u1EEF s\u1ED1',
    'Verify Account': 'X\u00E1c th\u1EF1c t\u00E0i kho\u1EA3n',
    'Didn\'t receive the code?': 'Ch\u01B0a nh\u1EADn \u0111\u01B0\u1EE3c m\u00E3?',
    'Resend Code': 'G\u1EEDi l\u1EA1i m\u00E3',
    'Security requirements': 'Y\u00EAu c\u1EA7u b\u1EA3o m\u1EADt',
    'At least 8 characters \u00B7 Use letters and numbers for safety': 'T\u1ED1i thi\u1EC3u 8 k\u00FD t\u1EF1 \u00B7 K\u1EBFt h\u1EE3p ch\u1EEF c\u00E1i v\u00E0 s\u1ED1 \u0111\u1EC3 t\u0103ng b\u1EA3o m\u1EADt',
    'Two-factor authentication': 'X\u00E1c th\u1EF1c hai y\u1EBFu t\u1ED1 (2FA)',
    'Add an authenticator app as an extra sign-in step. Setup and confirmation are required.': 'Th\u00EAm \u1EE9ng d\u1EE5ng x\u00E1c th\u1EF1c nh\u01B0 b\u01B0\u1EDBc \u0111\u0103ng nh\u1EADp b\u1EA3o m\u1EADt b\u1ED5 sung.',
    'Set up two-factor': 'Thi\u1EBFt l\u1EADp x\u00E1c th\u1EF1c 2 b\u01B0\u1EDBc',
    'Communication preferences': 'T\u00F9y ch\u1ECDn nh\u1EADn th\u00F4ng b\u00E1o',
    'Email notifications': 'Th\u00F4ng b\u00E1o qua Email',
    'SMS notifications': 'Th\u00F4ng b\u00E1o qua SMS',
    'Marketing & special offers': '\u01AFu \u0111\u00E3i & Khuy\u1EBFn m\u00E3i \u0111\u1EB7c bi\u1EC7t',
    'Guest service updates': 'C\u1EADp nh\u1EADt d\u1ECBch v\u1EE5 ph\u00F2ng',
    'Stay updates and booking confirmations': 'C\u1EADp nh\u1EADt k\u1EF3 ngh\u1EC9 v\u00E0 x\u00E1c nh\u1EADn \u0111\u1EB7t ph\u00F2ng',
    'Urgent reservation reminders only': 'Ch\u1EC9 nh\u1EADn th\u00F4ng b\u00E1o kh\u1EA9n v\u1EC1 \u0111\u1EB7t ch\u1ED7',
    'Exclusive retreat invitations and seasonal offers': 'L\u1EDDi m\u1EDDi \u0111\u1ED9c quy\u1EC1n v\u00E0 \u01B0u \u0111\u00E3i theo m\u00F9a',
    'Language change is not applied yet. All other preferences show saved sample values.': 'C\u00E0i \u0111\u1EB7t ng\u00F4n ng\u1EEF \u0111\u01B0\u1EE3c \u0111\u1ED3ng b\u1ED9 t\u1EF1 \u0111\u1ED9ng to\u00E0n h\u1EC7 th\u1ED1ng.',
    'Devices & sessions': 'Thi\u1EBFt b\u1ECB & Phi\u00EAn \u0111\u0103ng nh\u1EADp',
    'Devices & Sessions': 'Thi\u1EBFt b\u1ECB & Phi\u00EAn \u0111\u0103ng nh\u1EADp',
    'Manage browsers and devices currently signed in to your account.': 'Qu\u1EA3n l\u00FD c\u00E1c tr\u00ECnh duy\u1EC7t v\u00E0 thi\u1EBFt b\u1ECB \u0111ang \u0111\u0103ng nh\u1EADp v\u00E0o t\u00E0i kho\u1EA3n c\u1EE7a b\u1EA1n.',
    'Active sessions': 'Phi\u00EAn \u0111ang ho\u1EA1t \u0111\u1ED9ng',
    'Current session': 'Phi\u00EAn hi\u1EC7n t\u1EA1i',
    'Sign out all other sessions': '\u0110\u0103ng xu\u1EA5t t\u1EA5t c\u1EA3 phi\u00EAn kh\u00E1c',
    'Sign out all devices': '\u0110\u0103ng xu\u1EA5t t\u1EA5t c\u1EA3 thi\u1EBFt b\u1ECB',
    'Save preferences': 'L\u01B0u t\u00F9y ch\u1ECDn',
    'Save preferences & details': 'L\u01B0u t\u00F9y ch\u1ECDn & th\u00F4ng tin',
    'Save changes': 'L\u01B0u thay \u0111\u1ED5i',
    'Cancel changes': 'H\u1EE7y thay \u0111\u1ED5i',

    // \u2500\u2500 Roles & Badges \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Guest': 'Kh\u00E1ch h\u00E0ng',
    'Spa Therapist': 'K\u1EF9 thu\u1EADt vi\u00EAn Spa',
    'Receptionist': 'L\u1EC5 t\u00E2n',
    'Chef': 'B\u1EBFp tr\u01B0\u1EDFng',
    'Housekeeper': 'Nh\u00E2n vi\u00EAn bu\u1ED3ng ph\u00F2ng',
    'Admin': 'Qu\u1EA3n tr\u1ECB vi\u00EAn',
    'Staff': 'Nh\u00E2n vi\u00EAn',
    'Staff operations': 'V\u1EADn h\u00E0nh nh\u00E2n vi\u00EAn',
    'Staff Operations': 'V\u1EADn h\u00E0nh nh\u00E2n vi\u00EAn',

    // \u2500\u2500 Common Actions & Form Controls \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Save': 'L\u01B0u',
    'Cancel': 'H\u1EE7y',
    'Edit': 'Ch\u1EC9nh s\u1EEDa',
    'Delete': 'X\u00F3a',
    'Update': 'C\u1EADp nh\u1EADt',
    'Submit': 'G\u1EEDi \u0111i',
    'Search': 'T\u00ECm ki\u1EBFm',
    'Filter': 'B\u1ED9 l\u1ECDc',
    'Status': 'Tr\u1EA1ng th\u00E1i',
    'Date': 'Ng\u00E0y',
    'Time': 'Th\u1EDDi gian',
    'Actions': 'Thao t\u00E1c',
    'Action': 'Thao t\u00E1c',
    'Active': 'Ho\u1EA1t \u0111\u1ED9ng',
    'Inactive': 'T\u1EA1m d\u1EEBng',
    'Pending': '\u0110ang ch\u1EDD',
    'Confirmed': '\u0110\u00E3 x\u00E1c nh\u1EADn',
    'Cancelled': '\u0110\u00E3 h\u1EE7y',
    'Completed': 'Ho\u00E0n th\u00E0nh',
    'View details': 'Xem chi ti\u1EBFt',
    'per night': 'm\u1ED7i \u0111\u00EAm',
    'per person': 'm\u1ED7i ng\u01B0\u1EDDi',
    'No results found': 'Kh\u00F4ng t\u00ECm th\u1EA5y k\u1EBFt qu\u1EA3',
    'Loading...': '\u0110ang t\u1EA3i...',
    'Error': 'L\u1ED7i',
    'Close': '\u0110\u00F3ng',
    'Confirm': 'X\u00E1c nh\u1EADn',
    'Back': 'Quay l\u1EA1i',
    'Next': 'Ti\u1EBFp theo',
    'Previous': 'Tr\u01B0\u1EDBc \u0111\u00F3',
    'Export': 'Xu\u1EA5t d\u1EEF li\u1EC7u',
    'Print': 'In',

    // \u2500\u2500 Booking Chrome & Steps \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    '1  Your stay': '1  K\u1EF3 ngh\u1EC9 c\u1EE7a b\u1EA1n',
    '2  Details and payment': '2  Th\u00F4ng tin & Thanh to\u00E1n',
    '3  Confirmation': '3  X\u00E1c nh\u1EADn',
    'Need help? +1 (888) 472-6836': 'C\u1EA7n h\u1ED7 tr\u1EE3? +1 (888) 472-6836',
    'Villa catalog': 'Danh m\u1EE5c bi\u1EC7t th\u1EF1',
    'Package detail': 'Chi ti\u1EBFt g\u00F3i d\u1ECBch v\u1EE5',
    'Retreat packages': 'G\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng',
    'Your booking': '\u0110\u1EB7t ph\u00F2ng c\u1EE7a b\u1EA1n',
    'Adults': 'Ng\u01B0\u1EDDi l\u1EDBn',
    'Children': 'Tr\u1EBB em',
    'Check-in date': 'Ng\u00E0y nh\u1EADn ph\u00F2ng',
    'Check-out date': 'Ng\u00E0y tr\u1EA3 ph\u00F2ng',
    'Total stay': 'T\u1ED5ng th\u1EDDi gian l\u01B0u tr\u00FA',
    'Confirm booking': 'X\u00E1c nh\u1EADn \u0111\u1EB7t ph\u00F2ng',
    'Proceed to payment': 'Ti\u1EBFn h\u00E0nh thanh to\u00E1n',
    'Payment': 'Thanh to\u00E1n',

    // \u2500\u2500 Reception / Front Desk \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Reception workspace': 'Kh\u00F4ng gian L\u1EC5 t\u00E2n',
    'Reception dashboard': 'B\u1EA3ng \u0111i\u1EC1u khi\u1EC3n l\u1EC5 t\u00E2n',
    'Front desk overview': 'T\u1ED5ng quan qu\u1EA7y l\u1EC5 t\u00E2n',
    'Grand Haven / Reception': 'Grand Haven / L\u1EC5 t\u00E2n',
    'Arrivals & check-in': 'Kh\u00E1ch \u0111\u1EBFn & Nh\u1EADn ph\u00F2ng',
    'Arrivals & Check-in': 'Kh\u00E1ch \u0111\u1EBFn & Nh\u1EADn ph\u00F2ng',
    'Bookings': '\u0110\u1EB7t ph\u00F2ng',
    'Villa status': 'Tr\u1EA1ng th\u00E1i bi\u1EC7t th\u1EF1',
    'Checkout & invoice': 'Tr\u1EA3 ph\u00F2ng & H\u00F3a \u0111\u01A1n',
    'On shift': '\u0110ang ca l\u00E0m',
    'Property': 'C\u01A1 s\u1EDF',
    'Daily arrivals, departures and villa operations': 'Kh\u00E1ch \u0111\u1EBFn, \u0111i v\u00E0 v\u1EADn h\u00E0nh bi\u1EC7t th\u1EF1 h\u00E0ng ng\u00E0y',
    '+ Create booking': '+ T\u1EA1o \u0111\u1EB7t ph\u00F2ng',
    'Refresh': 'L\u00E0m m\u1EDBi',
    'Check-in': 'Nh\u1EADn ph\u00F2ng',
    'Check-out': 'Tr\u1EA3 ph\u00F2ng',
    'Check In': 'Nh\u1EADn ph\u00F2ng',
    'Check Out': 'Tr\u1EA3 ph\u00F2ng',
    'Walk-in': 'Kh\u00E1ch v\u00E3ng lai',
    'Arrivals today': 'Kh\u00E1ch \u0111\u1EBFn h\u00F4m nay',
    'Departures today': 'Kh\u00E1ch \u0111i h\u00F4m nay',
    'In-house': '\u0110ang l\u01B0u tr\u00FA',
    'Available': 'Tr\u1ED1ng',
    'Occupied': '\u0110ang c\u00F3 kh\u00E1ch',
    'Out of order': 'H\u1ECFng / B\u1EA3o tr\u00EC',
    'Villa number': 'S\u1ED1 bi\u1EC7t th\u1EF1',
    'Villa type': 'Lo\u1EA1i bi\u1EC7t th\u1EF1',
    'Guest name': 'T\u00EAn kh\u00E1ch',
    'Nights': 'S\u1ED1 \u0111\u00EAm',
    'No. of guests': 'S\u1ED1 kh\u00E1ch',
    'Booking reference': 'M\u00E3 \u0111\u1EB7t ph\u00F2ng',
    'Booking status': 'Tr\u1EA1ng th\u00E1i \u0111\u1EB7t ph\u00F2ng',
    'Room rate': 'Gi\u00E1 ph\u00F2ng',
    'Total amount': 'T\u1ED5ng ti\u1EC1n',
    'Balance due': 'C\u00F2n l\u1EA1i ph\u1EA3i tr\u1EA3',
    'Invoice': 'H\u00F3a \u0111\u01A1n',
    'Night audit': 'Ki\u1EC3m to\u00E1n cu\u1ED1i ng\u00E0y',
    'Front desk': 'Qu\u1EA7y l\u1EC5 t\u00E2n',

    // \u2500\u2500 Housekeeping & Maintenance \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Housekeeping': 'Bu\u1ED3ng ph\u00F2ng',
    'T\u1ED5 bu\u1ED3ng ph\u00F2ng': 'T\u1ED5 bu\u1ED3ng ph\u00F2ng',
    'Housekeeping workspace': 'Kh\u00F4ng gian Bu\u1ED3ng ph\u00F2ng',
    'Task board': 'B\u1EA3ng c\u00F4ng vi\u1EC7c',
    'Cleaning tasks': 'C\u00F4ng vi\u1EC7c v\u1EC7 sinh',
    'Minibar / amenities': 'Minibar / ti\u1EC7n nghi',
    'Laundry service': 'D\u1ECBch v\u1EE5 gi\u1EB7t l\u00E0',
    'Maintenance report': 'B\u00E1o c\u00E1o b\u1EA3o tr\u00EC',
    'Cleaning task': 'C\u00F4ng vi\u1EC7c v\u1EC7 sinh',
    'Cleaning': 'V\u1EC7 sinh',
    'Laundry': 'Gi\u1EB7t l\u00E0',
    'Maintenance': 'B\u1EA3o tr\u00EC',
    'Minibar': 'Minibar',
    'Priority': '\u0110\u1ED9 \u01B0u ti\u00EAn',
    'High': 'Cao',
    'Medium': 'Trung b\u00ECnh',
    'Low': 'Th\u1EA5p',
    'Assigned to': 'Ph\u00E2n c\u00F4ng cho',
    'Due': 'H\u1EA1n ho\u00E0n th\u00E0nh',
    'Notes': 'Ghi ch\u00FA',
    'Checklist': 'Danh s\u00E1ch ki\u1EC3m tra',
    'Mark complete': '\u0110\u00E1nh d\u1EA5u ho\u00E0n th\u00E0nh',
    'Start task': 'B\u1EAFt \u0111\u1EA7u',
    'In progress': '\u0110ang th\u1EF1c hi\u1EC7n',
    'Not started': 'Ch\u01B0a b\u1EAFt \u0111\u1EA7u',
    'Create ticket': 'T\u1EA1o phi\u1EBFu',
    'Laundry ticket': 'Phi\u1EBFu gi\u1EB7t l\u00E0',
    'Quantity': 'S\u1ED1 l\u01B0\u1EE3ng',
    'Minibar record': 'Ghi ch\u00E9p minibar',
    'Consumed': '\u0110\u00E3 d\u00F9ng',
    'Restocked': '\u0110\u00E3 b\u1ED5 sung',
    'Maintenance Staff': 'Nh\u00E2n vi\u00EAn b\u1EA3o tr\u00EC',

    // \u2500\u2500 Spa Staff & Guest \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Spa reception': 'L\u1EC5 t\u00E2n Spa',
    'Spa booking': '\u0110\u1EB7t l\u1ECBch Spa',
    'Spa services': 'D\u1ECBch v\u1EE5 Spa',
    'Treatment': 'Li\u1EC7u tr\u00ECnh',
    'Therapist': 'K\u1EF9 thu\u1EADt vi\u00EAn',
    'Therapist schedule': 'L\u1ECBch k\u1EF9 thu\u1EADt vi\u00EAn',
    'Time slot': 'Khung gi\u1EDD',
    'Session': 'Phi\u00EAn tr\u1ECB li\u1EC7u',
    'Session detail': 'Chi ti\u1EBFt phi\u00EAn',
    'Booking confirmation': 'X\u00E1c nh\u1EADn \u0111\u1EB7t l\u1ECBch',
    'Service': 'D\u1ECBch v\u1EE5',
    'Duration': 'Th\u1EDDi l\u01B0\u1EE3ng',
    'Price': 'Gi\u00E1',
    'Select time': 'Ch\u1ECDn gi\u1EDD',
    'Select date': 'Ch\u1ECDn ng\u00E0y',
    'Available slots': 'Khung gi\u1EDD tr\u1ED1ng',
    'No available slots': 'Kh\u00F4ng c\u00F3 khung gi\u1EDD tr\u1ED1ng',
    'Therapist assigned': '\u0110\u00E3 ph\u00E2n c\u00F4ng k\u1EF9 thu\u1EADt vi\u00EAn',
    'Book treatment': '\u0110\u1EB7t l\u1ECBch tr\u1ECB li\u1EC7u',
    'Health Profile': 'H\u1ED3 s\u01A1 s\u1EE9c kh\u1ECFe',
    'Health & Wellness Profile': 'H\u1ED3 s\u01A1 s\u1EE9c kh\u1ECFe & Tr\u1ECB li\u1EC7u',
    'Medical Conditions': 'T\u00ECnh tr\u1EA1ng s\u1EE9c kh\u1ECFe',
    'Allergies': 'D\u1ECB \u1EE9ng',
    'Emergency Contact': 'Li\u00EAn h\u1EC7 kh\u1EA9n c\u1EA5p',
    'Edit Profile': 'Ch\u1EC9nh s\u1EEDa h\u1ED3 s\u01A1',
    'Delete Profile': 'X\u00F3a h\u1ED3 s\u01A1',
    'Save Health Profile': 'L\u01B0u h\u1ED3 s\u01A1 s\u1EE9c kh\u1ECFe',

    // \u2500\u2500 FnB / Chef \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Chef dashboard': 'B\u1EA3ng \u0111i\u1EC1u khi\u1EC3n b\u1EBFp',
    'Meal selection': 'Ch\u1ECDn b\u1EEFa \u0103n',
    'A la carte': 'G\u1ECDi m\u00F3n',
    'Order confirmation': 'X\u00E1c nh\u1EADn \u0111\u1EB7t m\u00F3n',
    'Order detail': 'Chi ti\u1EBFt \u0111\u01A1n h\u00E0ng',
    'Menu': 'Th\u1EF1c \u0111\u01A1n',
    'Breakfast': 'B\u1EEFa s\u00E1ng',
    'Lunch': 'B\u1EEFa tr\u01B0a',
    'Dinner': 'B\u1EEFa t\u1ED1i',
    'Snack': 'B\u1EEFa ph\u1EE5',
    'Starter': 'Khai v\u1ECB',
    'Main course': 'M\u00F3n ch\u00EDnh',
    'Dessert': 'Tr\u00E1ng mi\u1EC7ng',
    'Beverage': '\u0110\u1ED3 u\u1ED1ng',
    'Special request': 'Y\u00EAu c\u1EA7u \u0111\u1EB7c bi\u1EC7t',
    'Dietary restriction': 'H\u1EA1n ch\u1EBF \u0103n u\u1ED1ng',
    'Vegetarian': 'Chay',
    'Vegan': 'Thu\u1EA7n chay',
    'Gluten-free': 'Kh\u00F4ng ch\u1EE9a gluten',
    'Preparing': '\u0110ang ch\u1EBF bi\u1EBFn',
    'Ready': 'S\u1EB5n s\u00E0ng ph\u1EE5c v\u1EE5',
    'Delivered': '\u0110\u00E3 giao',
    'F&B Staff': 'Nh\u00E2n vi\u00EAn \u1EA8m th\u1EF1c',
    'Serving': 'Su\u1EA5t',
    'Servings': 'Su\u1EA5t',
    'Reserve a table': '\u0110\u1EB7t b\u00E0n',

    // \u2500\u2500 Admin Workspace \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'Admin Dashboard': 'B\u1EA3ng \u0111i\u1EC1u khi\u1EC3n Admin',
    'Admin Operations': 'V\u1EADn h\u00E0nh Admin',
    'Staff Management': 'Qu\u1EA3n l\u00FD nh\u00E2n vi\u00EAn',
    'Staff management': 'Qu\u1EA3n l\u00FD nh\u00E2n vi\u00EAn',
    'Master Data': 'D\u1EEF li\u1EC7u chu\u1EA9n',
    'Master data': 'D\u1EEF li\u1EC7u chu\u1EA9n',
    'Reports': 'B\u00E1o c\u00E1o',
    'Settings': 'C\u00E0i \u0111\u1EB7t',
    'All Staff': 'To\u00E0n b\u1ED9 nh\u00E2n vi\u00EAn',
    'Add staff': 'Th\u00EAm nh\u00E2n vi\u00EAn',
    'Edit staff': 'S\u1EEDa nh\u00E2n vi\u00EAn',
    'Role': 'Vai tr\u00F2',
    'Department': 'B\u1ED9 ph\u1EADn',
    'Assigned villa': 'Bi\u1EC7t th\u1EF1 ph\u1EE5 tr\u00E1ch',
    'Work schedule': 'L\u1ECBch l\u00E0m vi\u1EC7c',
    'Admin workspace': 'Kh\u00F4ng gian Admin',
    'Admin Workspace': 'Kh\u00F4ng gian Admin',
    'Grand Haven / Admin': 'Grand Haven / Admin',
    'Staff accounts & roles': 'T\u00E0i kho\u1EA3n & vai tr\u00F2 nh\u00E2n vi\u00EAn',
    'System alerts': 'C\u1EA3nh b\u00E1o h\u1EC7 th\u1ED1ng',
    'Audit trail': 'Nh\u1EADt k\u00FD ki\u1EC3m to\u00E1n',
    'Access reviews': '\u0110\u00E1nh gi\u00E1 quy\u1EC1n truy c\u1EADp',
    'staff accounts': 't\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn',
    'access reviews': '\u0111\u00E1nh gi\u00E1 quy\u1EC1n',
    'active alerts': 'c\u1EA3nh b\u00E1o ho\u1EA1t \u0111\u1ED9ng',
    'Review items that need an administrator decision.': 'Xem x\u00E9t c\u00E1c m\u1EE5c c\u1EA7n quy\u1EBFt \u0111\u1ECBnh c\u1EE7a qu\u1EA3n tr\u1ECB vi\u00EAn.',
    'Read-only record of recent administrative activity.': 'B\u1EA3n ghi ch\u1EC9 \u0111\u1ECDc v\u1EC1 c\u00E1c ho\u1EA1t \u0111\u1ED9ng qu\u1EA3n tr\u1ECB g\u1EA7n \u0111\u00E2y.',
    'Review staff-access changes that need administrator confirmation.': 'Xem x\u00E9t thay \u0111\u1ED5i quy\u1EC1n nh\u00E2n vi\u00EAn c\u1EA7n qu\u1EA3n tr\u1ECB vi\u00EAn x\u00E1c nh\u1EADn.',
    'System administration \u00B7 operational overview': 'Qu\u1EA3n tr\u1ECB h\u1EC7 th\u1ED1ng \u00B7 t\u1ED5ng quan v\u1EADn h\u00E0nh',
    'STAFF MANAGEMENT': 'QU\u1EA2N L\u00DD NH\u00C2N VI\u00CAN',
    'Spa Therapists': 'K\u1EF9 thu\u1EADt vi\u00EAn Spa',
    'Receptionists': 'L\u1EC5 t\u00E2n',
    'Chefs': '\u0110\u1EA7u b\u1EBFp',
    'Housekeepers': 'Nh\u00E2n vi\u00EAn bu\u1ED3ng ph\u00F2ng',
    'F&B Staff': 'Nh\u00E2n vi\u00EAn \u1EA8m th\u1EF1c',
    'Property': 'C\u01A1 s\u1EDF',
    'Island time': 'Gi\u1EDD \u0111\u1ECBa ph\u01B0\u01A1ng',
    'On shift \u00B7 07:00\u201315:00': '\u0110ang ca \u00B7 07:00\u201315:00',
    'Account and master-data health': 'T\u00ECnh tr\u1EA1ng t\u00E0i kho\u1EA3n v\u00E0 d\u1EEF li\u1EC7u chu\u1EA9n',
    'Recent immutable audit events': 'S\u1EF1 ki\u1EC7n nh\u1EADt k\u00FD g\u1EA7n \u0111\u00E2y',
    'Shortcuts': 'L\u1ED1i t\u1EAFt',
    'Create staff account': 'T\u1EA1o t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn',
    'Review system alerts': 'Xem c\u1EA3nh b\u00E1o h\u1EC7 th\u1ED1ng',
    'Open audit trail': 'M\u1EDF nh\u1EADt k\u00FD ki\u1EC3m to\u00E1n',
    'Manage master data': 'Qu\u1EA3n l\u00FD d\u1EEF li\u1EC7u chu\u1EA9n',
    'Alerts requiring review': 'C\u1EA3nh b\u00E1o c\u1EA7n xem x\u00E9t',
    'Access reviews awaiting confirmation': '\u0110\u00E1nh gi\u00E1 quy\u1EC1n \u0111ang ch\u1EDD x\u00E1c nh\u1EADn',
    'Open staff accounts': 'M\u1EDF t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn',
    'All Staff': 'To\u00E0n b\u1ED9 nh\u00E2n vi\u00EAn',
    'Add New Staff': 'Th\u00EAm nh\u00E2n vi\u00EAn',
    'Today': 'H\u00F4m nay',
    'This Month': 'Th\u00E1ng n\u00E0y',
    'Search by name, email or phone...': 'T\u00ECm theo t\u00EAn, email ho\u1EB7c s\u1ED1 \u0111i\u1EC7n tho\u1EA1i...',
    'All Roles': 'T\u1EA5t c\u1EA3 vai tr\u00F2',
    'All Statuses': 'T\u1EA5t c\u1EA3 tr\u1EA1ng th\u00E1i',
    'Master Data Management': 'Qu\u1EA3n l\u00FD d\u1EEF li\u1EC7u chu\u1EA9n',
    'Reference Catalogs': 'DANH M\u1EE4C THAM CHI\u1EBEU',
    'Villa Categories': 'H\u1EA1ng bi\u1EC7t th\u1EF1',
    'Retreat Packages': 'G\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng',
    'Spa Services': 'D\u1ECBch v\u1EE5 Spa',
    'Add New Item': 'Th\u00EAm m\u1EE5c m\u1EDBi',
    'Search': 'T\u00ECm ki\u1EBFm',
    'SEARCH': 'T\u00CCM KI\u1EBEM',
    'Sort': 'S\u1EAFp x\u1EBFp',
    'SORT': 'S\u1EAEP X\u1EBEP',
    'Showing': 'Hi\u1EC3n th\u1ECB',
    'of': 'tr\u00EAn',
    'categories': 'h\u1EA1ng bi\u1EC7t th\u1EF1',
    'villas': 'bi\u1EC7t th\u1EF1',
    'page': 'trang',
    'Name, feature...': 'T\u00EAn, ti\u1EC7n nghi...',
    'Villa number, notes...': 'S\u1ED1 bi\u1EC7t th\u1EF1, ghi ch\u00FA...',
    'All': 'T\u1EA5t c\u1EA3',
    'Any': 'B\u1EA5t k\u1EF3',
    'Display order': 'Th\u1EE9 t\u1EF1 hi\u1EC3n th\u1ECB',
    'Price: low to high': 'Gi\u00E1: th\u1EA5p \u0111\u1EBFn cao',
    'Price: high to low': 'Gi\u00E1: cao \u0111\u1EBFn th\u1EA5p',
    'Most guests': 'Nhi\u1EC1u kh\u00E1ch nh\u1EA5t',
    'Largest': 'Di\u1EC7n t\u00EDch l\u1EDBn nh\u1EA5t',
    'Category': 'H\u1EA1ng',
    'Size': 'Di\u1EC7n t\u00EDch',
    'Guests': 'Kh\u00E1ch',
    'Base Price / Night': 'Gi\u00E1 c\u01A1 b\u1EA3n / \u0111\u00EAm',
    '(excl. tax & service)': '(ch\u01B0a g\u1ED3m thu\u1EBF & ph\u00ED d\u1ECBch v\u1EE5)',
    'Features': 'Ti\u1EC7n nghi',
    'No category matches these filters.': 'Kh\u00F4ng c\u00F3 h\u1EA1ng bi\u1EC7t th\u1EF1 ph\u00F9 h\u1EE3p v\u1EDBi b\u1ED9 l\u1ECDc.',
    'No villa matches these filters.': 'Kh\u00F4ng c\u00F3 bi\u1EC7t th\u1EF1 ph\u00F9 h\u1EE3p v\u1EDBi b\u1ED9 l\u1ECDc.',
    'Villa': 'Bi\u1EC7t th\u1EF1',
    'Front desk': 'L\u1EC5 t\u00E2n',
    'Operation': 'V\u1EADn h\u00E0nh',
    'Operating': '\u0110ang ho\u1EA1t \u0111\u1ED9ng',
    'Retired': 'Ng\u1EEBng ho\u1EA1t \u0111\u1ED9ng',
    'Clean': 'S\u1EA1ch',
    'Dirty': 'C\u1EA7n d\u1ECDn',
    'Vacant': 'Tr\u1ED1ng',
    'Expected Arrival': 'S\u1EAFp \u0111\u1EBFn',
    'Departure': 'S\u1EAFp tr\u1EA3 ph\u00F2ng',
    'Out of Service': 'Ng\u1EEBng ph\u1EE5c v\u1EE5',
    'Out of Order': 'H\u1ECFng / ng\u1EEBng khai th\u00E1c',
    'Activate': 'K\u00EDch ho\u1EA1t',
    'Deactivate': 'Ng\u1EEBng ho\u1EA1t \u0111\u1ED9ng',
    'Page': 'Trang',
    'Service Name & Description': 'T\u00EAn d\u1ECBch v\u1EE5 & M\u00F4 t\u1EA3',
    'Treatment Category': 'Nh\u00F3m li\u1EC7u tr\u00ECnh',
    'Price (VND)': 'Gi\u00E1 (VND)',
    'Package Name & Focus': 'T\u00EAn g\u00F3i & M\u1EE5c ti\u00EAu',
    'Goal (GWI)': 'M\u1EE5c ti\u00EAu (GWI)',
    'Total Price': 'T\u1ED5ng gi\u00E1',
    'Sessions & Meals': 'Bu\u1ED5i tr\u1ECB li\u1EC7u & B\u1EEFa \u0103n',
    'spa sessions': 'bu\u1ED5i tr\u1ECB li\u1EC7u Spa',
    'Private pool': 'H\u1ED3 b\u01A1i ri\u00EAng',
    'Infinity pool': 'H\u1ED3 b\u01A1i v\u00F4 c\u1EF1c',
    'Bathtub': 'B\u1ED3n t\u1EAFm',
    'Rain shower': 'V\u00F2i sen m\u01B0a',
    'Marble bathroom': 'Ph\u00F2ng t\u1EAFm \u0111\u00E1 c\u1EA9m th\u1EA1ch',
    'Ocean view': 'H\u01B0\u1EDBng bi\u1EC3n',
    'Garden view': 'H\u01B0\u1EDBng v\u01B0\u1EDDn',
    'Private garden': 'V\u01B0\u1EDDn ri\u00EAng',
    'Terrace': 'S\u00E2n hi\u00EAn',
    'Outdoor lounge': 'Khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi',
    'King-size bed': 'Gi\u01B0\u1EDDng c\u1EE1 King',
    'Separate living room': 'Ph\u00F2ng kh\u00E1ch ri\u00EAng',
    'Dining area': 'Khu v\u1EF1c \u0103n u\u1ED1ng',
    'Entertainment room': 'Ph\u00F2ng gi\u1EA3i tr\u00ED',
    'Group wellness activities': 'Ho\u1EA1t \u0111\u1ED9ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe nh\u00F3m',
    'Wellness suite': 'Ph\u00F2ng suite ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe',
    'In-villa treatments': 'Li\u1EC7u tr\u00ECnh t\u1EA1i bi\u1EC7t th\u1EF1',
    'Daily breakfast': 'B\u1EEFa s\u00E1ng h\u1EB1ng ng\u00E0y',
    'Butler service': 'D\u1ECBch v\u1EE5 qu\u1EA3n gia',
    'Private chef': '\u0110\u1EA7u b\u1EBFp ri\u00EAng',
    'Concierge': 'D\u1ECBch v\u1EE5 h\u1ED7 tr\u1EE3 kh\u00E1ch',
    'VIP lounge access': 'Quy\u1EC1n v\u00E0o ph\u00F2ng ch\u1EDD VIP',
    'Airport transfer': '\u0110\u01B0a \u0111\u00F3n s\u00E2n bay',
    'Signature spa treatment': 'Li\u1EC7u tr\u00ECnh Spa \u0111\u1EB7c tr\u01B0ng',
    'Add Villa Category': 'Th\u00EAm h\u1EA1ng bi\u1EC7t th\u1EF1',
    'Add Villa': 'Th\u00EAm bi\u1EC7t th\u1EF1',
    'Add Spa Service': 'Th\u00EAm d\u1ECBch v\u1EE5 Spa',
    'Add Retreat Package': 'Th\u00EAm g\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng',
    'Category Name': 'T\u00EAn h\u1EA1ng',
    'Display Order': 'Th\u1EE9 t\u1EF1 hi\u1EC3n th\u1ECB',
    'Max Occupancy (Guests)': 'S\u1EE9c ch\u1EE9a t\u1ED1i \u0111a (kh\u00E1ch)',
    'Bedrooms': 'Ph\u00F2ng ng\u1EE7',
    'Area (m\u00B2)': 'Di\u1EC7n t\u00EDch (m\u00B2)',
    'Base Price Per Night (VND, Excl. Tax & Service Charge)': 'Gi\u00E1 c\u01A1 b\u1EA3n m\u1ED7i \u0111\u00EAm (VND, ch\u01B0a g\u1ED3m thu\u1EBF & ph\u00ED d\u1ECBch v\u1EE5)',
    'Tagline': 'Th\u00F4ng \u0111i\u1EC7p ng\u1EAFn',
    'Overview (One Paragraph Per Line)': 'T\u1ED5ng quan (m\u1ED7i \u0111o\u1EA1n m\u1ED9t d\u00F2ng)',
    'View': 'T\u1EA7m nh\u00ECn',
    'Bed / Bed Configuration': 'Gi\u01B0\u1EDDng / C\u1EA5u h\u00ECnh gi\u01B0\u1EDDng',
    'Bathrooms (Optional)': 'Ph\u00F2ng t\u1EAFm (kh\u00F4ng b\u1EAFt bu\u1ED9c)',
    'Image From Computer': '\u1EA2nh t\u1EEB m\u00E1y t\u00EDnh',
    'JPEG, PNG or GIF \u00B7 maximum 5 MB': 'JPEG, PNG ho\u1EB7c GIF \u00B7 t\u1ED1i \u0111a 5 MB',
    'Current image is shown below. Choose a file only to replace it \u00B7 JPEG, PNG or GIF \u00B7 maximum 5 MB': '\u1EA2nh hi\u1EC7n t\u1EA1i hi\u1EC3n th\u1ECB b\u00EAn d\u01B0\u1EDBi. Ch\u1EC9 ch\u1ECDn t\u1EC7p n\u1EBFu mu\u1ED1n thay th\u1EBF \u00B7 JPEG, PNG ho\u1EB7c GIF \u00B7 t\u1ED1i \u0111a 5 MB',
    'No image selected': 'Ch\u01B0a ch\u1ECDn \u1EA3nh',
    'Room Features (One Per Line)': 'Ti\u1EC7n nghi ph\u00F2ng (m\u1ED7i d\u00F2ng m\u1ED9t m\u1EE5c)',
    'Perks & Benefits (One Per Line)': '\u01AFu \u0111\u00E3i & quy\u1EC1n l\u1EE3i (m\u1ED7i d\u00F2ng m\u1ED9t m\u1EE5c)',
    'Key Facts Line (Shown Under The Villa Name)': 'D\u00F2ng th\u00F4ng tin ch\u00EDnh (hi\u1EC3n th\u1ECB d\u01B0\u1EDBi t\u00EAn bi\u1EC7t th\u1EF1)',
    'Filterable Features': 'Ti\u1EC7n nghi c\u00F3 th\u1EC3 l\u1ECDc',
    '(tick "opt." when offered on request / at extra cost)': '(t\u00EDch "t\u00F9y ch\u1ECDn" khi cung c\u1EA5p theo y\u00EAu c\u1EA7u / t\u00EDnh th\u00EAm ph\u00ED)',
    'Active for booking': 'M\u1EDF b\u00E1n \u0111\u1EC3 \u0111\u1EB7t ph\u00F2ng',
    'Save Category': 'L\u01B0u h\u1EA1ng bi\u1EC7t th\u1EF1',
    'Villa Number': 'S\u1ED1 bi\u1EC7t th\u1EF1',
    'Front desk and housekeeping status are managed by Reception / Housekeeping.': 'Tr\u1EA1ng th\u00E1i l\u1EC5 t\u00E2n v\u00E0 bu\u1ED3ng ph\u00F2ng \u0111\u01B0\u1EE3c qu\u1EA3n l\u00FD b\u1EDFi b\u1ED9 ph\u1EADn L\u1EC5 t\u00E2n / Bu\u1ED3ng ph\u00F2ng.',
    'Save Villa': 'L\u01B0u bi\u1EC7t th\u1EF1',
    'Service Name': 'T\u00EAn d\u1ECBch v\u1EE5',
    'Description': 'M\u00F4 t\u1EA3',
    'Massage': 'Massage',
    'Facial': 'Ch\u0103m s\u00F3c da m\u1EB7t',
    'Body Treatment': 'Ch\u0103m s\u00F3c c\u01A1 th\u1EC3',
    'Yoga': 'Yoga',
    'Hydrotherapy': 'Th\u1EE7y tr\u1ECB li\u1EC7u',
    'Duration (Minutes)': 'Th\u1EDDi l\u01B0\u1EE3ng (ph\u00FAt)',
    'Package Name': 'T\u00EAn g\u00F3i',
    'Duration (Days)': 'Th\u1EDDi l\u01B0\u1EE3ng (ng\u00E0y)',
    'Payment Policy': 'Ch\u00EDnh s\u00E1ch thanh to\u00E1n',
    'Full Board (All meals included)': 'Tr\u1ECDn g\u00F3i (bao g\u1ED3m t\u1EA5t c\u1EA3 b\u1EEFa \u0103n)',
    'Half Board (Breakfast & Dinner)': 'N\u1EEDa g\u00F3i (b\u1EEFa s\u00E1ng & b\u1EEFa t\u1ED1i)',
    'Bed & Breakfast': 'Ph\u00F2ng & b\u1EEFa s\u00E1ng',
    'Mindfulness': 'Ch\u00E1nh ni\u1EC7m',
    'Detox / Detoxification': 'Thanh l\u1ECDc c\u01A1 th\u1EC3',
    'Ayurveda': 'Ayurveda',
    'Yoga & Movement': 'Yoga & V\u1EADn \u0111\u1ED9ng',
    'Sleep & Recovery': 'Gi\u1EA5c ng\u1EE7 & Ph\u1EE5c h\u1ED3i',
    'Stress Relief': 'Gi\u1EA3m c\u0103ng th\u1EB3ng',
    'Weight Management': 'Qu\u1EA3n l\u00FD c\u00E2n n\u1EB7ng',
    'Healthy Aging': 'L\u00E3o h\u00F3a kh\u1ECFe m\u1EA1nh',
    'High': 'Cao',
    'Medium': 'Trung b\u00ECnh',
    'Info': 'Th\u00F4ng tin',
    'Review': 'Xem x\u00E9t',
    'Policy': 'Ch\u00EDnh s\u00E1ch',
    '3 password reset requests are pending administrator review.': 'C\u00F3 3 y\u00EAu c\u1EA7u \u0111\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u \u0111ang ch\u1EDD qu\u1EA3n tr\u1ECB vi\u00EAn xem x\u00E9t.',
    '2 staff-account deactivation requests need confirmation.': 'C\u00F3 2 y\u00EAu c\u1EA7u v\u00F4 hi\u1EC7u h\u00F3a t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn c\u1EA7n x\u00E1c nh\u1EADn.',
    '1 account is temporarily locked after repeated failed sign-in attempts.': 'C\u00F3 1 t\u00E0i kho\u1EA3n \u0111ang t\u1EA1m kh\u00F3a sau nhi\u1EC1u l\u1EA7n \u0111\u0103ng nh\u1EADp th\u1EA5t b\u1EA1i.',
    '2 staff-account deactivation requests require an administrator decision.': 'C\u00F3 2 y\u00EAu c\u1EA7u v\u00F4 hi\u1EC7u h\u00F3a t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn c\u1EA7n qu\u1EA3n tr\u1ECB vi\u00EAn quy\u1EBFt \u0111\u1ECBnh.',
    'Role and account-status changes are retained in the audit trail.': 'C\u00E1c thay \u0111\u1ED5i vai tr\u00F2 v\u00E0 tr\u1EA1ng th\u00E1i t\u00E0i kho\u1EA3n \u0111\u01B0\u1EE3c l\u01B0u trong nh\u1EADt k\u00FD ki\u1EC3m to\u00E1n.',
    'Role updated': '\u0110\u00E3 c\u1EADp nh\u1EADt vai tr\u00F2',
    'Package Restore & Renew activated': '\u0110\u00E3 k\u00EDch ho\u1EA1t g\u00F3i Kh\u00F4i ph\u1EE5c & T\u00E1i t\u1EA1o',
    'Login blocked after 5 attempts': '\u0110\u00E3 ch\u1EB7n \u0111\u0103ng nh\u1EADp sau 5 l\u1EA7n th\u1EED',
    'Staff-account access reviewed': '\u0110\u00E3 xem x\u00E9t quy\u1EC1n truy c\u1EADp t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn',
    'Reception Dashboard': 'B\u1EA3ng \u0111i\u1EC1u khi\u1EC3n l\u1EC5 t\u00E2n',
    'Villa Status Board': 'B\u1EA3ng tr\u1EA1ng th\u00E1i bi\u1EC7t th\u1EF1',
    'Checkout & Invoice': 'Tr\u1EA3 ph\u00F2ng & H\u00F3a \u0111\u01A1n',
    'Arrivals': 'Kh\u00E1ch \u0111\u1EBFn',
    'Checkout': 'Tr\u1EA3 ph\u00F2ng',
    'Housekeeping Dashboard': 'B\u1EA3ng \u0111i\u1EC1u khi\u1EC3n bu\u1ED3ng ph\u00F2ng',
    'Cleaning Tasks': 'C\u00F4ng vi\u1EC7c v\u1EC7 sinh',
    'Minibar & Amenity': 'Minibar & ti\u1EC7n nghi',
    'Laundry Service': 'D\u1ECBch v\u1EE5 gi\u1EB7t l\u00E0',
    'Maintenance Reports': 'B\u00E1o c\u00E1o b\u1EA3o tr\u00EC',
    'Meal operations': 'V\u1EADn h\u00E0nh b\u1EEFa \u0103n',
    'Preparation queue': 'H\u00E0ng \u0111\u1EE3i ch\u1EBF bi\u1EBFn',
    'Meal order details': 'Chi ti\u1EBFt \u0111\u01A1n \u0103n',
    'Healthy Staff Accounts': 'T\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn ho\u1EA1t \u0111\u1ED9ng t\u1ED1t',
    'Staff Accounts & Roles': 'T\u00E0i kho\u1EA3n & vai tr\u00F2 nh\u00E2n vi\u00EAn',
    'Staff Name': 'T\u00EAn nh\u00E2n vi\u00EAn',
    'Email Address': '\u0110\u1ECBa ch\u1EC9 email',
    'Assigned Role': 'Vai tr\u00F2 \u0111\u01B0\u1EE3c ph\u00E2n c\u00F4ng',
    'System Administrator': 'Qu\u1EA3n tr\u1ECB vi\u00EAn h\u1EC7 th\u1ED1ng',
    'Role: Spa Therapist': 'Vai tr\u00F2: K\u1EF9 thu\u1EADt vi\u00EAn Spa',
    'Admin (Manager)': 'Qu\u1EA3n tr\u1ECB vi\u00EAn (Qu\u1EA3n l\u00FD)',
    'Password resets pending': 'Y\u00EAu c\u1EA7u \u0111\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u \u0111ang ch\u1EDD',
    'Deactivation reviews': 'Y\u00EAu c\u1EA7u v\u00F4 hi\u1EC7u h\u00F3a c\u1EA7n xem x\u00E9t',
    'Treatment rooms': 'Ph\u00F2ng tr\u1ECB li\u1EC7u',
    'Dining venues': '\u0110\u1ECBa \u0111i\u1EC3m \u1EA9m th\u1EF1c',

    // \u2500\u2500 Footer & Legal \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    'DISCOVER': 'KH\u00C1M PH\u00C1',
    'CONTACT': 'LI\u00CAN H\u1EC6',
    'FOLLOW US': 'THEO D\u00D5I',
    'LEGAL': 'PH\u00C1P L\u00DD',
    'Privacy Policy': 'Ch\u00EDnh s\u00E1ch b\u1EA3o m\u1EADt',
    'Terms of Stay': '\u0110i\u1EC1u kho\u1EA3n l\u01B0u tr\u00FA',
    'Terms & Conditions': '\u0110i\u1EC1u kho\u1EA3n & \u0110i\u1EC1u ki\u1EC7n',
    'Cookie Preferences': 'T\u00F9y ch\u1ECDn Cookie',
    'Accessibility': 'Tr\u1EE3 n\u0103ng',
    'FAQs': 'C\u00E2u h\u1ECFi th\u01B0\u1EDDng g\u1EB7p',
    'Find Us': '\u0110\u1ECBa ch\u1EC9',
    'All rights reserved.': 'B\u1EA3o l\u01B0u m\u1ECDi quy\u1EC1n.',
    '\u00A9 2026 The Grand Haven. All rights reserved.': '\u00A9 2026 The Grand Haven. B\u1EA3o l\u01B0u m\u1ECDi quy\u1EC1n.',
    '\u00A9 2025 The Grand Haven. All rights reserved.': '\u00A9 2025 The Grand Haven. B\u1EA3o l\u01B0u m\u1ECDi quy\u1EC1n.',
    'A secluded tropical shore \u00B7 Arrival details shared with confirmed guests': 'B\u00E3i bi\u1EC3n nhi\u1EC7t \u0111\u1EDBi ri\u00EAng t\u01B0 \u00B7 Th\u00F4ng tin \u0111\u1EBFn n\u01A1i s\u1EBD g\u1EEDi cho kh\u00E1ch \u0111\u00E3 x\u00E1c nh\u1EADn',
    'Check-in: 3:00 PM': 'Nh\u1EADn ph\u00F2ng: 15:00',
    'Check-out: 12:00 PM': 'Tr\u1EA3 ph\u00F2ng: 12:00'
  };

  // N\u1EA1p to\u00E0n b\u1ED9 v\u00E0o phraseMapEnToVi
  Object.assign(phraseMapEnToVi, extraEnToVi);

  // \u2500\u2500 T\u1EEB \u0111i\u1EC3n b\u1ED5 sung cho c\u00E1c trang ban \u0111\u1EA7u vi\u1EBFt b\u1EB1ng Ti\u1EBFng Vi\u1EC7t (VI -> EN) \u2500\u2500
  const phraseMapViToEnExplicit = {
    // Admin messages originally authored in Vietnamese
    'C\u1EA3nh b\u00E1o \u1EA3nh h\u01B0\u1EDFng \u0111\u1EB7t ph\u00F2ng (EF04-1):': 'Booking impact warning (EF04-1):',
    'C\u00E1c booking \u0111ang ho\u1EA1t \u0111\u1ED9ng s\u1EBD gi\u1EEF nguy\u00EAn m\u1EE9c gi\u00E1 c\u0169; vi\u1EC7c thay \u0111\u1ED5i s\u1EBD \u00E1p d\u1EE5ng cho c\u00E1c \u0111\u1EB7t ch\u1ED7 m\u1EDBi.': 'Active bookings retain their existing price; changes apply to new reservations only.',
    '\u2713 D\u1EEF li\u1EC7u Master Data \u0111\u00E3 \u0111\u01B0\u1EE3c l\u01B0u th\u00E0nh c\u00F4ng v\u00E0 c\u1EADp nh\u1EADt tr\u00EAn to\u00E0n h\u1EC7 th\u1ED1ng.': '\u2713 Master data has been saved and updated throughout the system.',
    '\u2713 Tr\u1EA1ng th\u00E1i hi\u1EC3n th\u1ECB m\u1EE5c \u0111\u00E3 \u0111\u01B0\u1EE3c c\u1EADp nh\u1EADt th\u00E0nh c\u00F4ng.': '\u2713 Item display status has been updated successfully.',
    'T\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn m\u1EDBi \u0111\u00E3 \u0111\u01B0\u1EE3c t\u1EA1o th\u00E0nh c\u00F4ng v\u1EDBi vai tr\u00F2 ph\u00E2n quy\u1EC1n h\u1EC7 th\u1ED1ng.': 'The new staff account has been created successfully with its system role.',
    'Th\u00F4ng tin v\u00E0 ph\u00E2n quy\u1EC1n nh\u00E2n vi\u00EAn \u0111\u00E3 \u0111\u01B0\u1EE3c c\u1EADp nh\u1EADt th\u00E0nh c\u00F4ng.': 'Staff information and permissions have been updated successfully.',
    'Tr\u1EA1ng th\u00E1i t\u00E0i kho\u1EA3n \u0111\u00E3 \u0111\u01B0\u1EE3c c\u1EADp nh\u1EADt.': 'Account status has been updated.',
    'H\u1ECD v\u00E0 T\u00EAn': 'Full name',
    'S\u1ED1 \u0110i\u1EC7n Tho\u1EA1i': 'Phone number',
    'Vai Tr\u00F2 (ROLE \u2014 RBAC)': 'Role (RBAC)',
    'Quy\u1EC1n h\u1EA1n: Xem l\u1ECBch h\u1EB9n tr\u1ECB li\u1EC7u, ph\u00F2ng spa \u0111\u01B0\u1EE3c giao, v\u00E0 ghi ch\u00FA th\u1EC3 ch\u1EA5t/y t\u1EBF c\u1EE7a kh\u00E1ch h\u00E0ng (kh\u00F4ng c\u00F3 quy\u1EC1n xem d\u1ECB \u1EE9ng m\u00F3n \u0103n \u2014 BR-03).': 'Permissions: View therapy appointments, assigned spa rooms, and guest physical/medical notes (no access to food-allergy information \u2014 BR-03).',
    'H\u1EE7y': 'Cancel',
    'L\u01B0u t\u00E0i kho\u1EA3n': 'Save account',

    // Checkout & Doanh thu
    'B\u00E1o C\u00E1o Doanh Thu T\u1ED5ng H\u1EE3p': 'Consolidated Revenue Report',
    'B\u00E1o C\u00E1o C\u00F4ng Su\u1EA5t Villa & Hi\u1EC7u Su\u1EA5t Therapist': 'Villa Occupancy & Therapist Performance Report',
    'B\u00E1o C\u00E1o C\u00F4ng Su\u1EA5t & Hi\u1EC7u Su\u1EA5t': 'Occupancy & Performance Report',
    'H\u00F3a \u0110\u01A1n T\u1ED5ng H\u1EE3p Tr\u1EA3 Ph\u00F2ng': 'Consolidated Checkout Invoice',
    'H\u00D3A \u0110\u01A0N TR\u1EA2 PH\u00D2NG': 'CHECKOUT INVOICE',
    'H\u00F3a \u0111\u01A1n tr\u1EA3 ph\u00F2ng': 'Checkout invoice',
    '\u0110\u00E1nh Gi\u00E1 K\u1EF3 Ngh\u1EC9': 'Retreat Review & Feedback',
    '\u0110\u00E1nh gi\u00E1 k\u1EF3 ngh\u1EC9': 'Review stay',
    'X\u00E1c Nh\u1EADn Tr\u1EA3 Ph\u00F2ng Th\u00E0nh C\u00F4ng': 'Checkout Confirmed Successfully',
    'Tra c\u1EE9u h\u00F3a \u0111\u01A1n': 'Look up invoice',
    'B\u1EA3ng doanh thu': 'Revenue dashboard',
    'B\u00E1o c\u00E1o c\u00F4ng su\u1EA5t': 'Occupancy report',
    'Trang qu\u1EA3n tr\u1ECB': 'Admin dashboard',
    'Trang ch\u1EE7': 'Home',
    'T\u1ED5ng Doanh Thu Quy\u1EBFt To\u00E1n': 'Total Settled Revenue',
    'S\u1ED1 L\u01B0\u1EE3ng Check-out Ho\u00E0n T\u1EA5t': 'Completed Check-outs',
    'Doanh Thu Trung B\u00ECnh / L\u01B0\u1EE3t': 'Average Revenue / Stay',
    'T\u1EF7 L\u1EC7 Check-out \u0110\u00FAng H\u1EA1n': 'On-Time Checkout Rate',
    'M\u00F4 t\u1EA3': 'Description',
    'D\u1ECBch v\u1EE5': 'Service',
    '\u0110\u01A1n gi\u00E1': 'Unit Price',
    'S\u1ED1 l\u01B0\u1EE3ng': 'Quantity',
    'Th\u00E0nh ti\u1EC1n': 'Amount',
    'S\u1ED1 ti\u1EC1n c\u1EA7n thanh to\u00E1n:': 'Amount Due:',
    'Ph\u01B0\u01A1ng th\u1EE9c thanh to\u00E1n:': 'Payment Method:',
    'QR Code (chuy\u1EC3n kho\u1EA3n ng\u00E2n h\u00E0ng)': 'QR Code (Bank Transfer)',
    'X\u00E1c nh\u1EADn thu ti\u1EC1n / chuy\u1EC3n VNPay': 'Confirm Payment / VNPay',
    'X\u00E1c nh\u1EADn \u0111\u00E3 ho\u00E0n ti\u1EC1n th\u1EEBa': 'Confirm Refund Processed',
    'In h\u00F3a \u0111\u01A1n': 'Print invoice',
    'V\u1EC1 khu l\u1EC5 t\u00E2n': 'Back to reception',
    'Xu\u1EA5t file Excel / Excel (.xlsx)': 'Export to Excel (.xlsx)',
    'Th\u00E1ng:': 'Month:',
    'N\u0103m:': 'Year:',
    'L\u1ECDc d\u1EEF li\u1EC7u': 'Filter data',
    'Th\u00E0nh c\u00F4ng:': 'Success:',
    'L\u01B0u \u00FD:': 'Note:',
    'T\u1ED5ng c\u1ED9ng': 'Total',
    'Gi\u1EA3m gi\u00E1': 'Discount',
    'Ti\u1EC1n c\u1ECDc': 'Deposit',
    'C\u00F2n l\u1EA1i ph\u1EA3i thanh to\u00E1n': 'Balance due',
    '\u0110\u00E3 thanh to\u00E1n': 'Paid',
    'Ch\u01B0a thanh to\u00E1n': 'Unpaid',

    // Reset password & Auth Ti\u1EBFng Vi\u1EC7t
    '\u0110\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u': 'Reset Password',
    '\u0110\u1EB6T L\u1EA0I M\u1EACT KH\u1EA8U': 'RESET PASSWORD',
    'Nh\u1EADp m\u1EADt kh\u1EA9u m\u1EDBi cho t\u00E0i kho\u1EA3n c\u1EE7a b\u1EA1n.': 'Enter a new password for your account.',
    'M\u1EADt kh\u1EA9u m\u1EDBi': 'New password',
    'X\u00E1c nh\u1EADn m\u1EADt kh\u1EA9u m\u1EDBi': 'Confirm new password',
    'Nh\u1EADp l\u1EA1i m\u1EADt kh\u1EA9u m\u1EDBi': 'Repeat new password',
    'T\u1ED1i thi\u1EC3u 8 k\u00FD t\u1EF1': 'At least 8 characters',
    '\u2190 Quay l\u1EA1i \u0111\u0103ng nh\u1EADp': '\u2190 Back to log in',
    '\u2190 Y\u00EAu c\u1EA7u link m\u1EDBi': '\u2190 Request new link',
    'Hi\u1EC7n': 'Show',
    '\u1EA8n': 'Hide',
    'Y\u1EBFu': 'Weak',
    'Trung b\u00ECnh': 'Medium',
    'Kh\u00E1': 'Good',
    'M\u1EA1nh': 'Strong'
  };

  // T\u1EA1o t\u1EEB \u0111i\u1EC3n ng\u01B0\u1EE3c l\u1EA1i: Ti\u1EBFng Vi\u1EC7t -> Ti\u1EBFng Anh
  const phraseMapViToEn = Object.assign({}, phraseMapViToEnExplicit);
  for (const [en, vi] of Object.entries(phraseMapEnToVi)) {
    if (!phraseMapViToEn[vi]) {
      phraseMapViToEn[vi] = en;
    }
  }

  // Mẫu câu có chứa số/tên động (vd "3 waiting to check in"): [RegExp EN, mẫu VI với $1..$n]
  const patternsEnToVi = [
    [/^(\d+) guests? [·&middot;] (\d+) m[²&sup2;] [·&middot;] (\d+) ?bedrooms?$/i, '$1 khách · $2 m² · $3 phòng ngủ'],
    [/^(\d+) ?bedrooms?$/i, '$1 phòng ngủ'],
    [/^Max (\d+) ?guests?$/i, 'Tối đa $1 khách'],
    [/^(\d+) KING BEDS?$/i, '$1 GIƯỜNG KING'],
    [/^(\d+) King Beds?$/i, '$1 giường King'],
    [/^(\d+) GUESTS?$/i, '$1 KHÁCH'],
    [/^(\d+) BEDROOMS? [·&middot;] (\d+) PRIVATE BATHROOMS?$/i, '$1 PHÒNG NGỦ · $2 PHÒNG TẮM RIÊNG'],
    [/^(.+) photographs$/i, 'Ảnh $1'],
    [/^(\d+) adults?$/i, '$1 người lớn']
  ];

  // \u0110\u0103ng k\u00FD th\u00EAm t\u1EEB \u0111i\u1EC3n theo m\u00E0n h\u00ECnh: { phrases: {en: vi}, patterns: [[/regex/, 'vi $1']] }
  // T\u1EEB \u0111i\u1EC3n th\u00EAm v\u00E0o \u0111\u01B0\u1EE3c \u01B0u ti\u00EAn h\u01A1n t\u1EEB \u0111i\u1EC3n chung n\u1EBFu tr\u00F9ng kh\u00F3a.
  // C\u00E2u c\u00F3 s\u1ED1 (s\u1ED1 kh\u00E1ch, s\u1ED1 ph\u00FAt ...) ch\u1EC9 kh\u00E1c nhau \u1EDF con s\u1ED1: kh\u00F3a che s\u1ED1 th\u00E0nh '#', b\u1EA3n d\u1ECBch gi\u1EEF ch\u1ED7 {i}
  // (i = th\u1EE9 t\u1EF1 s\u1ED1 trong c\u00E2u ti\u1EBFng Anh). Nh\u1EDD v\u1EADy "for up to 2 guests" d\u00F9ng l\u1EA1i b\u1EA3n d\u1ECBch c\u1EE7a "for up to 4 guests".
  const maskedEnToVi = {};
  const templateRules = { en: [], vi: [] };
  const markupRules = { en: {}, vi: {} };
  const listRules = { en: {}, vi: {} };
  const listKey = value => value.toLowerCase().replace(/\s*[·,]\s*/g, '|').replace(/\s+/g, ' ').trim();
  Object.entries(phraseMapEnToVi).forEach(pair => { listRules.vi[listKey(pair[0])] = pair[1]; });
  Object.entries(phraseMapViToEn).forEach(pair => { listRules.en[listKey(pair[0])] = pair[1]; });

  // Resource-bundle messages can start in either language and contain names/counts.
  // Capture only placeholders; translate the surrounding UI without changing their values.
  function registerTemplate(from, to, lang) {
    const slots = [];
    const literal = from.replace(/\{\d+\}/g, '').replace(/[\s.,:;/-]/g, '');
    if ((from.match(/\{\d+\}/g) || []).length > 1 && literal.length < 8
        && !/sessions|nights|orders|guests|items|buổi|đêm|khách|mục|món|^Page |^Trang /i.test(from)) return;
    const escaped = from.replace(/[.*+?^$()|[\]\\]/g, '\\$&')
      .replace(/\{(\d+)\}/g, function (_, slot) { slots.push(slot); return '(.{1,180}?)'; });
    if (!slots.length) return;
    templateRules[lang].push({ regex: new RegExp('^' + escaped + '$'), to: to, slots: slots });
  }
  function registerMasked(en, vi) {
    const enNums = en.match(/\d+(?:[.,]\d+)*/g);
    if (!enNums) return;
    const used = [];
    let ok = true;
    const tpl = vi.replace(/\d+(?:[.,]\d+)*/g, function (num) {
      for (let i = 0; i < enNums.length; i++) {
        if (enNums[i] === num && used.indexOf(i) < 0) { used.push(i); return '{' + i + '}'; }
      }
      ok = false;
      return num;
    });
    if (ok && used.length === enNums.length) maskedEnToVi[en.replace(/\d+(?:[.,]\d+)*/g, '#')] = tpl;
  }

  const registeredPacks = new Set();
  const rawMemo = {};
  const MEMO_LIMIT = 6000;
  const lowerCaseDicts = new Map();
  function registerPack(pack) {
    if (!pack) return false;
    const signature = JSON.stringify(pack);
    if (registeredPacks.has(signature)) return false;
    registeredPacks.add(signature);
    Object.keys(rawMemo).forEach(function (lang) { rawMemo[lang].clear(); });
    lowerCaseDicts.clear();
    const phrases = pack.phrases || {};
    for (const [en, vi] of Object.entries(phrases)) {
      phraseMapEnToVi[en] = vi;
      phraseMapViToEn[vi] = en;
      listRules.vi[listKey(en)] = vi;
      listRules.en[listKey(vi)] = en;
      if (en.length > 12) registerMasked(en, vi);
    }
    (pack.patterns || []).forEach(function (p) { patternsEnToVi.push(p); });
    (pack.templates || []).forEach(function (pair) {
      registerTemplate(pair[0], pair[1], 'vi');
      registerTemplate(pair[1], pair[0], 'en');
    });
    Object.entries(pack.markup || {}).forEach(function (pair) {
      markupRules.vi[pair[0]] = pair[1];
      markupRules.en[pair[1]] = pair[0];
    });
    return true;
  }
  // G\u00F3i n\u1EA1p tr\u01B0\u1EDBc engine n\u1EB1m trong m\u1EA3ng; g\u00F3i n\u1EA1p SAU (vd footer chung \u0111\u00E3 n\u1EA1p i18n.js tr\u01B0\u1EDBc) \u0111\u1EA9y qua push() v\u00E0
  // \u0111\u01B0\u1EE3c \u0111\u0103ng k\u00FD ngay, r\u1ED3i \u00E1p d\u1EE5ng l\u1EA1i ng\u00F4n ng\u1EEF hi\u1EC7n t\u1EA1i n\u1EBFu trang \u0111\u00E3 kh\u1EDFi t\u1EA1o xong.
  let engineReady = false;
  // Câu chào chung (portal-header: "Hello, <tên>") và bước xác minh email: nạp sẵn trong engine để trang nào cũng dịch, không phụ thuộc gói nào.
  registerPack({
    phrases: {
      'Hello, Guest': 'Xin chào, Khách',
      'Welcome back, Guest': 'Chào mừng trở lại, Khách'
    },
    templates: [
      ['Hello, {0}', 'Xin chào, {0}'],
      ['Welcome back, {0}', 'Chào mừng trở lại, {0}']
    ],
    patterns: [
      [/^We(?:'|\u2019)ve sent a 6-digit verification code to your email \((.+)\)\. Please enter it below\.$/, 'Chúng tôi đã gửi mã xác minh gồm 6 chữ số đến email của bạn ($1). Vui lòng nhập mã bên dưới.']
    ]
  });
  (window.GH_I18N_EXTRA || []).forEach(registerPack);
  window.GH_I18N_EXTRA = {
    push: function (pack) {
      if (registerPack(pack) && engineReady) applyLanguage(detectCurrentLang());
    }
  };

  // =====================================================================
  // XÁC ĐỊNH NGÔN NGỮ HIỆN TẠI (URL > data-lang do máy chủ dựng > Cookie > localStorage)
  // =====================================================================
  function getCookie(name) {
    const v = document.cookie.match('(^|;) ?' + name + '=([^;]*)(;|$)');
    return v ? v[2] : null;
  }

  // Context path của ứng dụng: ưu tiên data-ctx trên nút/ body, nếu không có thì suy ra từ URL.
  // Dự phòng khi trang quên data-ctx: suy ra từ đường dẫn của chính file i18n.js (…/<ctx>/assets/js/i18n.js).
  const SCRIPT_CTX = (function () {
    try {
      const s = document.currentScript;
      const src = s && (s.getAttribute('src') || '');
      if (!src) return '';
      const path = new URL(src, window.location.href).pathname;
      const i = path.indexOf('/assets/js/');
      return i > 0 ? path.substring(0, i) : '';
    } catch (e) { return ''; }
  })();

  function resolveCtx(el) {
    const own = el && el.closest ? el.closest('[data-ctx]') : null;
    if (own) return own.getAttribute('data-ctx') || '';
    const anyCtx = document.querySelector('[data-ctx]');
    if (anyCtx) return anyCtx.getAttribute('data-ctx') || '';
    return SCRIPT_CTX;
  }

  function setCookie(name, val, days) {
    const d = new Date();
    d.setTime(d.getTime() + (days * 24 * 60 * 60 * 1000));
    const tail = ';expires=' + d.toUTCString() + ';SameSite=Lax';
    document.cookie = name + '=' + val + ';path=/' + tail;
    // LocaleFilter ghi cookie \u1EDF path = context path; cookie path h\u1EB9p h\u01A1n \u0111\u01B0\u1EE3c \u0111\u1ECDc tr\u01B0\u1EDBc n\u00EAn ph\u1EA3i ghi \u0111\u00E8 c\u1EA3 hai.
    const ctx = resolveCtx(null);
    if (ctx) document.cookie = name + '=' + val + ';path=' + ctx + tail;
    // Xoá cookie cũ cùng tên bị ghi ở path sâu hơn (vd /<ctx>/health) — nếu còn, nó được đọc trước và "kéo" trang
    // về ngôn ngữ cũ, khiến không đổi lại được.
    const expired = '=;expires=Thu, 01 Jan 1970 00:00:00 GMT;SameSite=Lax';
    const parts = window.location.pathname.split('/').filter(Boolean);
    let path = '';
    parts.forEach(function (seg) {
      path += '/' + seg;
      if (path !== ctx) {
        document.cookie = name + expired + ';path=' + path;
        document.cookie = name + expired + ';path=' + path + '/';
      }
    });
  }

  function detectCurrentLang() {
    // 1. URL param: ?lang=vi ho\u1EB7c ?lang=en
    const urlParams = new URLSearchParams(window.location.search);
    const urlLang = urlParams.get('lang') || urlParams.get('language');
    if (urlLang) {
      return urlLang.toLowerCase().startsWith('vi') ? 'vi' : 'en';
    }

    // 2. Body attribute: máy chủ dựng theo ngôn ngữ trong session (LocaleFilter) và applyLanguage cập nhật khi đổi,
    //    nên đây là nguồn đúng nhất. Đọc cookie trước dễ bị cookie cũ làm trang lệch ngôn ngữ với phần máy chủ dựng.
    const bodyLang = document.body ? document.body.getAttribute('data-lang') : null;
    if (bodyLang) {
      return bodyLang.toLowerCase().startsWith('vi') ? 'vi' : 'en';
    }

    // 3. Cookie
    const cookieLang = getCookie('lang') || getCookie('gh_lang');
    if (cookieLang) {
      return cookieLang.toLowerCase().startsWith('vi') ? 'vi' : 'en';
    }

    // 4. LocalStorage
    let local = null;
    try { local = localStorage.getItem('gh_lang'); } catch (ignore) { /* Private browsing may disable storage. */ }
    if (local) {
      return local.toLowerCase().startsWith('vi') ? 'vi' : 'en';
    }

    return 'en';
  }

  // =====================================================================
  // SMART TRANSLATION MATCHER (X\u1EED l\u00FD kho\u1EA3ng tr\u1EAFng, d\u1EA5u *, d\u1EA5u hai ch\u1EA5m :)
  // =====================================================================
  function normalizeCurrencyText(value) {
    return value.replace(/(-?)VND\s+([0-9][0-9.,]*)/g, '$1$2 VNĐ')
      .replace(/([0-9][0-9.,]*)\s+VND\b/g, '$1 VNĐ');
  }

  function lookupTranslation(str, targetLang) {
    if (!str || typeof str !== 'string') return null;
    // Existing translation templates use ISO-prefix notation; preserve those matches.
    const canonical = str.replace(/([0-9][0-9.,]*)\s+VNĐ/g, 'VND $1');
    const translated = lookupTranslationRaw(canonical, targetLang);
    if (translated) return normalizeCurrencyText(translated);
    const formatted = normalizeCurrencyText(str);
    return formatted !== str ? formatted : null;
  }

  // Lookup memo (see lookupTranslationRaw) and lower-cased dictionary index (see lookupIgnoreCase). Declared before
  // registerPack() because packs loaded ahead of the engine are registered while this file is still being evaluated.
  function lookupTranslationRaw(str, targetLang) {
    if (!str || typeof str !== 'string') return null;
    const memo = rawMemo[targetLang] || (rawMemo[targetLang] = new Map());
    if (memo.has(str)) return memo.get(str);
    const result = computeTranslation(str, targetLang);
    if (memo.size >= MEMO_LIMIT) memo.clear();
    memo.set(str, result);
    return result;
  }

  // Lower-cased copy of a dictionary (first entry wins, like a linear scan), built once instead of on every lookup.
  function lookupIgnoreCase(dict, lower) {
    let index = lowerCaseDicts.get(dict);
    if (!index) {
      index = new Map();
      for (const key of Object.keys(dict)) {
        const k = key.toLowerCase();
        if (!index.has(k)) index.set(k, dict[key]);
      }
      lowerCaseDicts.set(dict, index);
    }
    return index.has(lower) ? { value: index.get(lower) } : null;
  }

  function computeTranslation(str, targetLang) {
    // Chu\u1ED7i trong JSP th\u01B0\u1EDDng xu\u1ED1ng d\u00F2ng/th\u1EE5t l\u1EC1 gi\u1EEFa c\u00E2u \u2192 g\u1ED9p kho\u1EA3ng tr\u1EAFng tr\u01B0\u1EDBc khi tra.
    const trimmed = str.replace(/\s+/g, ' ').trim();
    if (!trimmed) return null;

    const dateText = localizeUiDate(trimmed, targetLang);
    if (dateText) return dateText;

    const dict = targetLang === 'vi' ? phraseMapEnToVi : phraseMapViToEn;

    // 1. Kh\u1EDBp ch\u00EDnh x\u00E1c
    if (dict[trimmed]) {
      return dict[trimmed];
    }
    if (/[·,]/.test(trimmed) && listRules[targetLang][listKey(trimmed)]) {
      return listRules[targetLang][listKey(trimmed)];
    }
    if (trimmed.length < 250 && /[,·]/.test(trimmed) && !/[.!?]/.test(trimmed)) {
      const parts = trimmed.split(/([,·]\s*)/);
      let changed = false, complete = true;
      const translatedParts = parts.map(function (part, i) {
        if (i % 2 || !part.trim()) return part;
        const translated = lookupTranslation(part.trim(), targetLang);
        if (translated) { changed = true; return part.replace(part.trim(), translated); }
        if (!/^\d+(?:[.,]\d+)?\s*(?:ml|g|kg|VND)$/i.test(part.trim())) complete = false;
        return part;
      });
      if (complete && changed) return translatedParts.join('');
    }
    const severityLabel = trimmed.match(/^(.+) ([([])(Mild|Moderate|Severe|Fatal|Nhẹ|Vừa|Nặng|Nguy hiểm|Đe dọa tính mạng)[)\]]$/i);
    if (severityLabel) {
      const name = dict[severityLabel[1]] || severityLabel[1];
      const severityKey = Object.keys(dict).find(key => key.toLowerCase() === severityLabel[3].toLowerCase());
      return name + ' ' + severityLabel[2] + (severityKey ? dict[severityKey] : severityLabel[3])
        + (severityLabel[2] === '[' ? ']' : ')');
    }

    for (const rule of templateRules[targetLang] || []) {
      const match = rule.regex.exec(trimmed);
      if (match) {
        const values = {};
        rule.slots.forEach(function (slot, i) { values[slot] = match[i + 1]; });
        return rule.to.replace(/\{(\d+)\}/g, function (_, slot) { return values[slot] || ''; });
      }
    }

    // Preserve sentence punctuation and labels around separately rendered counts.
    const decorated = trimmed.match(/^([←→‹›⬇✓·\s]*)(.*?)(\s*[→←›‹(]+)?$/);
    if (decorated && (decorated[1] || decorated[3]) && dict[decorated[2].trim()]) {
      return decorated[1] + dict[decorated[2].trim()] + (decorated[3] || '');
    }

    // N\u1ED9i dung t\u1ED5ng h\u1EE3p \u1EDF Dashboard v\u00E0 Master Data c\u00F3 s\u1ED1 li\u1EC7u thay \u0111\u1ED5i theo DB.
    // D\u1ECBch c\u1EA5u tr\u00FAc c\u00E2u, gi\u1EEF nguy\u00EAn s\u1ED1 li\u1EC7u v\u00E0 t\u00EAn d\u1EEF li\u1EC7u \u0111\u1EC3 kh\u00F4ng l\u00E0m sai d\u1EEF li\u1EC7u nghi\u1EC7p v\u1EE5.
    if (targetLang === 'vi') {
      let match = trimmed.match(/^(Villa Categories|Villas|Spa Services|Retreat Packages)\s*\($/i);
      if (match) {
        const tabLabels = {
          'villa categories': 'H\u1EA1ng bi\u1EC7t th\u1EF1',
          'villas': 'Bi\u1EC7t th\u1EF1',
          'spa services': 'D\u1ECBch v\u1EE5 Spa',
          'retreat packages': 'G\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng'
        };
        return tabLabels[match[1].toLowerCase()] + ' (';
      }

      match = trimmed.match(/^(\d+) password resets pending \u00B7 (\d+) deactivation reviews$/i);
      if (match) return match[1] + ' y\u00EAu c\u1EA7u \u0111\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u \u0111ang ch\u1EDD \u00B7 ' + match[2] + ' y\u00EAu c\u1EA7u v\u00F4 hi\u1EC7u h\u00F3a c\u1EA7n xem x\u00E9t';

      match = trimmed.match(/^(\d+) villa categories \u00B7 (\d+) active retreat packages \u00B7 (\d+) spa services$/i);
      if (match) return match[1] + ' h\u1EA1ng bi\u1EC7t th\u1EF1 \u00B7 ' + match[2] + ' g\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng \u0111ang ho\u1EA1t \u0111\u1ED9ng \u00B7 ' + match[3] + ' d\u1ECBch v\u1EE5 Spa';

      match = trimmed.match(/^(\d+) treatment rooms \u00B7 (\d+) dining venues$/i);
      if (match) return match[1] + ' ph\u00F2ng tr\u1ECB li\u1EC7u \u00B7 ' + match[2] + ' \u0111\u1ECBa \u0111i\u1EC3m \u1EA9m th\u1EF1c';

      match = trimmed.match(/^\u00B7\s*Role updated\s*\u00B7\s*user\s+(.+?)\s*\u00B7\s*by$/i);
      if (match) return '\u00B7 \u0110\u00E3 c\u1EADp nh\u1EADt vai tr\u00F2 \u00B7 ng\u01B0\u1EDDi d\u00F9ng ' + match[1] + ' \u00B7 b\u1EDFi';

      match = trimmed.match(/^\u00B7\s*Package Restore & Renew activated\s*\u00B7\s*by$/i);
      if (match) return '\u00B7 \u0110\u00E3 k\u00EDch ho\u1EA1t g\u00F3i Kh\u00F4i ph\u1EE5c & T\u00E1i t\u1EA1o \u00B7 b\u1EDFi';

      match = trimmed.match(/^\u00B7\s*Login blocked after (\d+) attempts\s*\u00B7\s*(.+)$/i);
      if (match) return '\u00B7 \u0110\u00E3 ch\u1EB7n \u0111\u0103ng nh\u1EADp sau ' + match[1] + ' l\u1EA7n th\u1EED \u00B7 ' + match[2];

      match = trimmed.match(/^\u00B7\s*Staff-account access reviewed\s*\u00B7\s*(.+)$/i);
      if (match) return '\u00B7 \u0110\u00E3 xem x\u00E9t quy\u1EC1n truy c\u1EADp t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn \u00B7 ' + match[1];

      match = trimmed.match(/^Showing (\d+) of (\d+) categories$/i);
      if (match) return 'Hi\u1EC3n th\u1ECB ' + match[1] + ' tr\u00EAn ' + match[2] + ' h\u1EA1ng bi\u1EC7t th\u1EF1';

      match = trimmed.match(/^(\d+) bedrooms?$/i);
      if (match) return match[1] + ' ph\u00F2ng ng\u1EE7';

      match = trimmed.match(/^(\d+) minutes$/i);
      if (match) return match[1] + ' ph\u00FAt';
    } else {
      let match = trimmed.match(/^(H\u1EA1ng bi\u1EC7t th\u1EF1|Bi\u1EC7t th\u1EF1|D\u1ECBch v\u1EE5 Spa|G\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng)\s*\($/i);
      if (match) {
        const tabLabels = {
          'h\u1EA1ng bi\u1EC7t th\u1EF1': 'Villa Categories',
          'bi\u1EC7t th\u1EF1': 'Villas',
          'd\u1ECBch v\u1EE5 spa': 'Spa Services',
          'g\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng': 'Retreat Packages'
        };
        return tabLabels[match[1].toLowerCase()] + ' (';
      }

      match = trimmed.match(/^(\d+) y\u00EAu c\u1EA7u \u0111\u1EB7t l\u1EA1i m\u1EADt kh\u1EA9u \u0111ang ch\u1EDD \u00B7 (\d+) y\u00EAu c\u1EA7u v\u00F4 hi\u1EC7u h\u00F3a c\u1EA7n xem x\u00E9t$/i);
      if (match) return match[1] + ' password resets pending \u00B7 ' + match[2] + ' deactivation reviews';

      match = trimmed.match(/^(\d+) h\u1EA1ng bi\u1EC7t th\u1EF1 \u00B7 (\d+) g\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng \u0111ang ho\u1EA1t \u0111\u1ED9ng \u00B7 (\d+) d\u1ECBch v\u1EE5 Spa$/i);
      if (match) return match[1] + ' villa categories \u00B7 ' + match[2] + ' active retreat packages \u00B7 ' + match[3] + ' spa services';

      match = trimmed.match(/^(\d+) ph\u00F2ng tr\u1ECB li\u1EC7u \u00B7 (\d+) \u0111\u1ECBa \u0111i\u1EC3m \u1EA9m th\u1EF1c$/i);
      if (match) return match[1] + ' treatment rooms \u00B7 ' + match[2] + ' dining venues';

      match = trimmed.match(/^\u00B7\s*\u0110\u00E3 c\u1EADp nh\u1EADt vai tr\u00F2\s*\u00B7\s*ng\u01B0\u1EDDi d\u00F9ng\s+(.+?)\s*\u00B7\s*b\u1EDFi$/i);
      if (match) return '\u00B7 Role updated \u00B7 user ' + match[1] + ' \u00B7 by';

      match = trimmed.match(/^\u00B7\s*\u0110\u00E3 k\u00EDch ho\u1EA1t g\u00F3i Kh\u00F4i ph\u1EE5c & T\u00E1i t\u1EA1o\s*\u00B7\s*b\u1EDFi$/i);
      if (match) return '\u00B7 Package Restore & Renew activated \u00B7 by';

      match = trimmed.match(/^\u00B7\s*\u0110\u00E3 ch\u1EB7n \u0111\u0103ng nh\u1EADp sau (\d+) l\u1EA7n th\u1EED\s*\u00B7\s*(.+)$/i);
      if (match) return '\u00B7 Login blocked after ' + match[1] + ' attempts \u00B7 ' + match[2];

      match = trimmed.match(/^\u00B7\s*\u0110\u00E3 xem x\u00E9t quy\u1EC1n truy c\u1EADp t\u00E0i kho\u1EA3n nh\u00E2n vi\u00EAn\s*\u00B7\s*(.+)$/i);
      if (match) return '\u00B7 Staff-account access reviewed \u00B7 ' + match[1];

      match = trimmed.match(/^Hi\u1EC3n th\u1ECB (\d+) tr\u00EAn (\d+) h\u1EA1ng bi\u1EC7t th\u1EF1$/i);
      if (match) return 'Showing ' + match[1] + ' of ' + match[2] + ' categories';

      match = trimmed.match(/^(\d+) ph\u00F2ng ng\u1EE7$/i);
      if (match) return match[1] + (match[1] === '1' ? ' bedroom' : ' bedrooms');

      match = trimmed.match(/^(\d+) ph\u00FAt$/i);
      if (match) return match[1] + ' minutes';
    }

    // 2. X\u1EED l\u00FD h\u1EADu t\u1ED1 d\u1EA5u sao (*) ho\u1EB7c hai ch\u1EA5m (:)
    const starMatch = trimmed.match(/^(.*?)\s*(\*|:)$/);
    if (starMatch) {
      const core = starMatch[1].trim();
      const suffix = starMatch[2];
      if (dict[core]) {
        return dict[core] + (suffix === '*' ? ' *' : ':');
      }
    }

    // 3. X\u1EED l\u00FD "Th\u00E1ng N" <-> "Month N"
    if (targetLang === 'en') {
      const monthViMatch = trimmed.match(/^Th\u00E1ng\s+(\d+)$/i);
      if (monthViMatch) return 'Month ' + monthViMatch[1];
    } else {
      const monthEnMatch = trimmed.match(/^Month\s+(\d+)$/i);
      if (monthEnMatch) return 'Th\u00E1ng ' + monthEnMatch[1];
    }

    // 4. Kh\u1EDBp kh\u00F4ng ph\u00E2n bi\u1EC7t hoa th\u01B0\u1EDDng
    const caseInsensitive = lookupIgnoreCase(dict, trimmed.toLowerCase());
    if (caseInsensitive) return caseInsensitive.value;

    // 5. M\u1EABu c\u00E2u c\u00F3 s\u1ED1/t\u00EAn \u0111\u1ED9ng (ch\u1EC9 chi\u1EC1u EN -> VI; chi\u1EC1u ng\u01B0\u1EE3c l\u1EA1i kh\u00F4i ph\u1EE5c t\u1EEB b\u1EA3n g\u1ED1c \u0111\u00E3 l\u01B0u)
    if (targetLang === 'vi' && /\d/.test(trimmed)) {
      const tpl = maskedEnToVi[trimmed.replace(/\d+(?:[.,]\d+)*/g, '#')];
      if (tpl) {
        const nums = trimmed.match(/\d+(?:[.,]\d+)*/g);
        return tpl.replace(/\{(\d+)\}/g, function (m, i) { return nums[i]; });
      }
    }
    if (targetLang === 'vi') {
      for (let i = 0; i < patternsEnToVi.length; i++) {
        const rule = patternsEnToVi[i];
        if (rule[0].test(trimmed)) {
          return trimmed.replace(rule[0], rule[1]);
        }
      }
    }

    return null;
  }

  function localizeUiDate(text, lang) {
    const months = ['jan','feb','mar','apr','may','jun','jul','aug','sep','oct','nov','dec'];
    let match = text.match(/^(?:(Monday|Tuesday|Wednesday|Thursday|Friday|Saturday|Sunday),?\s+)?(\d{1,2})\s+(January|February|March|April|May|June|July|August|September|October|November|December|Jan|Feb|Mar|Apr|Jun|Jul|Aug|Sep|Oct|Nov|Dec)\s+(\d{4})$/i);
    if (match) {
      const date = new Date(+match[4], months.indexOf(match[3].slice(0, 3).toLowerCase()), +match[2]);
      return date.toLocaleDateString(lang === 'vi' ? 'vi-VN' : 'en-GB', {
        weekday: match[1] ? 'long' : undefined, day: 'numeric', month: match[3].length > 3 ? 'long' : 'short', year: 'numeric'
      });
    }
    match = text.match(/^(?:(Thứ (?:Hai|Ba|Tư|Năm|Sáu|Bảy)|Chủ Nhật),?\s+)?(\d{1,2})\s+(?:thg|tháng)\s*(\d{1,2}),?\s+(\d{4})$/i);
    if (match) {
      return new Date(+match[4], +match[3] - 1, +match[2]).toLocaleDateString(lang === 'vi' ? 'vi-VN' : 'en-GB', {
        weekday: match[1] ? 'long' : undefined, day: 'numeric', month: 'long', year: 'numeric'
      });
    }
    // Java-built day labels ("d MMM", "d MMM yyyy, HH:mm", ranges and "(n nights)") to Vietnamese: "4 Nov -> 7 Nov (3 nights)".
    if (lang === 'vi') {
      const dm = '\\d{1,2} (?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)(?: \\d{4})?';
      const dayLabels = new RegExp('^' + dm + '(?:\\s*(?:\\u2192|\\u2013|-)\\s*' + dm + ')?(?:,? \\d{2}:\\d{2})?(?:\\s*\\(\\d+ nights?\\))?$');
      if (dayLabels.test(text)) {
        return text.replace(/(\d{1,2}) (Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)(?: (\d{4}))?/g, function (all, d, mon, y) {
          const date = new Date(+(y || 2000), months.indexOf(mon.toLowerCase()), +d);
          return date.toLocaleDateString('vi-VN', y ? { day: 'numeric', month: 'short', year: 'numeric' } : { day: 'numeric', month: 'short' });
        }).replace(/\((\d+) nights?\)/, '($1 đêm)');
      }
    }
    const weekdays = {Mon:'T2', Tue:'T3', Wed:'T4', Thu:'T5', Fri:'T6', Sat:'T7', Sun:'CN'};
    match = text.match(/^(Mon|Tue|Wed|Thu|Fri|Sat|Sun)\s+(\d{2}\/\d{2})$/);
    if (match) return (lang === 'vi' ? weekdays[match[1]] : match[1]) + ' ' + match[2];
    match = text.match(/^(T[2-7]|CN)\s+(\d{2}\/\d{2})$/);
    if (match) return (lang === 'en' ? Object.keys(weekdays).find(day => weekdays[day] === match[1]) : match[1]) + ' ' + match[2];
    return null;
  }

  // D\u1ECBch m\u1ED9t thu\u1ED9c t\u00EDnh hi\u1EC3n th\u1ECB (placeholder/title/aria-label/alt) v\u00E0 nh\u1EDB gi\u00E1 tr\u1ECB g\u1ED1c \u0111\u1EC3 \u0111\u1ED5i ng\u01B0\u1EE3c.
  const TRANSLATABLE_ATTRS = ['placeholder', 'title', 'aria-label', 'alt', 'data-confirm'];
  function translateAttributes(el, targetLang) {
    TRANSLATABLE_ATTRS.forEach(function (attr) {
      const cur = el.getAttribute(attr);
      if (!cur) return;
      const store = '__gh_attr_' + attr;
      const stored = el[store];
      if (stored && cur === stored.shown) {
        // \u0111ang gi\u1EEF b\u1EA3n do engine \u0111\u1EB7t \u2192 lu\u00F4n t\u00EDnh l\u1EA1i t\u1EEB b\u1EA3n g\u1ED1c
      } else {
        el[store] = { orig: cur, shown: cur };
      }
      const base = el[store].orig;
      const next = lookupTranslation(base, targetLang) || base;
      if (el.getAttribute(attr) !== next) el.setAttribute(attr, next);
      el[store].shown = next;
    });
  }

  function shouldSkipElement(el) {
    if (!el) return true;
    if (el.closest && el.closest('.i-en[lang="en"],.i-vi[lang="vi"]')) return true;
    if (el.closest && el.closest('[translate="no"], [data-i18n-skip], .hk-lang-toggle, .hk-lang-seg')) return true;
    if (el.closest && el.closest('.pt-lang,.lang-switch,.lang-switcher,[data-lang-toggle],[data-lang-switch]')) return true;
    const tag = el.tagName ? el.tagName.toUpperCase() : '';
    // TEXTAREA: kh\u00F4ng \u0111\u1EE5ng v\u00E0o n\u1ED9i dung ng\u01B0\u1EDDi d\u00F9ng nh\u1EADp, nh\u01B0ng placeholder v\u1EABn \u0111\u01B0\u1EE3c d\u1ECBch (xem translateNode)
    if (tag === 'SCRIPT' || tag === 'STYLE' || tag === 'CODE' || tag === 'PRE' || tag === 'TEXTAREA' || tag === 'SVG') {
      return true;
    }
    // Kh\u00F4ng d\u1ECBch n\u00FAt chuy\u1EC3n \u0111\u1ED5i ng\u00F4n ng\u1EEF
    if (
      el.classList.contains('lang-switch') ||
      el.classList.contains('lang-switcher') ||
      el.classList.contains('pt-lang') ||
      el.classList.contains('hk-lang-toggle') ||
      el.classList.contains('hk-lang-seg') ||
      el.hasAttribute('data-lang-toggle') ||
      el.hasAttribute('data-lang-switch')
    ) {
      return true;
    }
    return false;
  }

  // Danh s\u00E1ch qu\u1ED1c gia/qu\u1ED1c t\u1ECBch (option value = m\u00E3 ISO 2 k\u00FD t\u1EF1): d\u1ECBch b\u1EB1ng Intl.DisplayNames thay v\u00EC t\u1EEB \u0111i\u1EC3n ~250 d\u00F2ng.
  let regionNamesVi = null;
  function regionNameVi(option) {
    const code = option.value;
    if (!/^[A-Z]{2}$/.test(code)) return null;
    const select = option.closest('select');
    if (!select || !/country|nationality/i.test(select.name || select.id || '')) return null;
    try {
      if (!regionNamesVi) regionNamesVi = new Intl.DisplayNames(['vi'], { type: 'region' });
      const name = regionNamesVi.of(code);
      return name && name !== code ? name : null;
    } catch (e) {
      return null;
    }
  }

  function translateNode(node, targetLang) {
    if (node.nodeType === Node.TEXT_NODE) {
      if (shouldSkipElement(node.parentElement)) return;
      const raw = node.nodeValue;
      if (!raw || !raw.trim()) return;

      const trimmed = raw.trim();

      // N\u1EBFu n\u1ED9i dung v\u1EEBa do engine \u0111\u1EB7t th\u00EC t\u00EDnh l\u1EA1i t\u1EEB b\u1EA3n g\u1ED1c; n\u1EBFu trang t\u1EF1 \u0111\u1ED5i ch\u1EEF th\u00EC coi l\u00E0 b\u1EA3n g\u1ED1c m\u1EDBi.
      if (node.__gh_shown === undefined || node.__gh_shown !== raw) {
        node.__gh_orig = raw;
      }
      const orig = node.__gh_orig;
      const origTrimmed = orig.trim();

      let result = null;
      if (targetLang === 'vi') {
        const parent = node.parentNode;
        const region = parent && parent.tagName === 'OPTION' ? regionNameVi(parent) : null;
        const trans = region || lookupTranslation(origTrimmed, 'vi');
        if (trans) result = orig.replace(origTrimmed, trans);
      } else {
        // EN: b\u1EA3n g\u1ED1c ti\u1EBFng Anh \u2192 tr\u1EA3 nguy\u00EAn; b\u1EA3n g\u1ED1c ti\u1EBFng Vi\u1EC7t (server render) \u2192 tra t\u1EEB \u0111i\u1EC3n ng\u01B0\u1EE3c.
        const back = lookupTranslation(origTrimmed, 'en');
        result = back ? orig.replace(origTrimmed, back) : orig;
      }
      node.__gh_shown = result === null ? orig : result;
      if (node.nodeValue !== node.__gh_shown) node.nodeValue = node.__gh_shown;
      return;
    }

    if (node.nodeType === Node.ELEMENT_NODE) {
      if (shouldSkipElement(node)) {
        if (node.tagName === 'TEXTAREA') translateAttributes(node, targetLang);
        return;
      }

      // X\u1EED l\u00FD data-i18n
      if (node.hasAttribute('data-i18n')) {
        const key = node.getAttribute('data-i18n');
        if (key === 'nav.lang_toggle') {
          node.textContent = targetLang === 'vi' ? 'EN' : 'VIE';
          return;
        }
      }

      // X\u1EED l\u00FD placeholder / title / aria-label / alt
      translateAttributes(node, targetLang);

      // Translate a trusted resource-bundle heading as a whole, including its emphasis.
      // Splitting "Today's <em>sessions</em>" into words loses Vietnamese word order.
      if (node.children.length && !node.querySelector('input,button,select,textarea,iframe,[translate="no"]')) {
        const current = node.innerHTML;
        const original = node.__gh_markupShown === current ? node.__gh_markupOriginal : current;
        const key = original.replace(/&amp;/g, '&').replace(/\s+/g, ' ').trim();
        const translated = markupRules[targetLang][key];
        if (translated || node.__gh_markupOriginal) {
          node.__gh_markupOriginal = original;
          node.__gh_markupShown = translated || original;
          if (node.innerHTML !== node.__gh_markupShown) node.innerHTML = node.__gh_markupShown;
          return;
        }
      }

      // X\u1EED l\u00FD Values c\u1EE7a input
      if (node.tagName === 'INPUT') {
        if (node.type === 'button' || node.type === 'submit') {
          const val = node.value;
          if (val) {
            if (node.__gh_orig_val === undefined) node.__gh_orig_val = val;
            const valTrans = lookupTranslation(val, targetLang);
            if (valTrans) {
              node.value = valTrans;
            } else if (targetLang === 'en' && node.__gh_orig_val) {
              node.value = node.__gh_orig_val;
            }
          }
        }
      }

      // \u0110\u1EC7 quy d\u1ECBch c\u00E1c node con
      for (let child = node.firstChild; child; child = child.nextSibling) {
        translateNode(child, targetLang);
      }
    }
  }

  function applyLanguage(lang) {
    if (!document.body) return;
    lang = lang === 'vi' ? 'vi' : 'en';

    // A stale ?lang=en must not override a later click on VIE.
    const currentUrl = new URL(window.location.href);
    if (currentUrl.searchParams.has('lang') || currentUrl.searchParams.has('language')) {
      currentUrl.searchParams.delete('language');
      currentUrl.searchParams.set('lang', lang);
      window.history.replaceState(window.history.state, '', currentUrl.toString());
    }

    // C\u1EADp nh\u1EADt thu\u1ED9c t\u00EDnh tr\u00EAn body v\u00E0 html
    document.body.setAttribute('data-lang', lang);
    document.documentElement.setAttribute('lang', lang);
    document.querySelectorAll('a[href]').forEach(function (link) {
      if (link.matches('[data-lang-switch], [data-lang-toggle], .pt-lang')) return;
      try {
        const url = new URL(link.getAttribute('href'), window.location.href);
        if (url.origin === window.location.origin && (url.searchParams.has('lang') || url.searchParams.has('language'))) {
          url.searchParams.delete('language');
          url.searchParams.set('lang', lang);
          link.href = url.toString();
        }
      } catch (ignore) { /* Non-URL actions, e.g. javascript: links. */ }
    });

    // D\u1ECBch to\u00E0n b\u1ED9 c\u00E2y DOM
    translateNode(document.body, lang);

    // C\u1EADp nh\u1EADt title c\u1EE7a trang (nh\u1EDB b\u1EA3n g\u1ED1c \u0111\u1EC3 \u0111\u1ED5i ng\u01B0\u1EE3c; ph\u1EA7n "- The Grand Haven" gi\u1EEF nguy\u00EAn)
    if (document.__gh_title === undefined || document.title !== document.__gh_titleShown) {
      document.__gh_title = document.title;
    }
    if (document.__gh_title) {
      const m = document.__gh_title.match(/^(.*?)(\s+[-\u2014]\s+The Grand Haven)?$/);
      const head = m ? m[1] : document.__gh_title;
      const tail = m && m[2] ? m[2] : '';
      const transHead = lookupTranslation(head, lang);
      document.__gh_titleShown = (transHead || head) + tail;
      document.title = document.__gh_titleShown;
    }

    // C\u1EADp nh\u1EADt l\u1EA1i nh\u00E3n c\u1EE7a t\u1EA5t c\u1EA3 c\u00E1c n\u00FAt chuy\u1EC3n \u0111\u1ED5i ng\u00F4n ng\u1EEF
    updateAllSwitcherLabels(lang);

    // Cho ph\u00E9p script c\u1EE7a t\u1EEBng trang (vd \u0111\u1ECBnh d\u1EA1ng ng\u00E0y) c\u1EADp nh\u1EADt l\u1EA1i theo ng\u00F4n ng\u1EEF m\u1EDBi
    try {
      document.dispatchEvent(new CustomEvent('gh:langchange', { detail: { lang: lang } }));
    } catch (e) { /* tr\u00ECnh duy\u1EC7t c\u0169 */ }

    // L\u01B0u v\u00E0o Cookie v\u00E0 LocalStorage
    setCookie('lang', lang, 30);
    setCookie('gh_lang', lang, 30);
    try { localStorage.setItem('gh_lang', lang); } catch (ignore) { /* Cookie remains available. */ }

    // C\u00E1c kh\u00F4ng gian nghi\u1EC7p v\u1EE5 \u0111\u01B0\u1EE3c hi\u1EC3n th\u1ECB trong iframe \u1EDF trang Admin.
    // \u0110\u1ED3ng b\u1ED9 ngay l\u1EADp t\u1EE9c \u0111\u1EC3 ng\u01B0\u1EDDi d\u00F9ng kh\u00F4ng ph\u1EA3i t\u1EA3i l\u1EA1i t\u1EEBng m\u00E0n con.
    document.querySelectorAll('iframe').forEach(function (frame) {
      syncFrame(frame, lang);
    });
  }

  function syncFrame(frame, lang) {
    try {
      frame.contentWindow.postMessage({ type: 'gh-language-change', lang: lang }, window.location.origin);
      if (!frame.__ghLanguageBound) {
        frame.__ghLanguageBound = true;
        frame.addEventListener('load', function () { syncFrame(frame, detectCurrentLang()); });
      }
    } catch (ignore) { /* Only same-origin application frames participate. */ }
  }

  // C\u1EADp nh\u1EADt text c\u1EE7a m\u1ECDi n\u00FAt switch tr\u00EAn giao di\u1EC7n
  function updateAllSwitcherLabels(lang) {
    const switchElements = document.querySelectorAll(
      '.lang-switch, .lang-switcher, [data-lang-toggle], [data-lang-switch], a[href*="/lang"], a[href*="/language"], .text-482, .pt-lang'
    );

    switchElements.forEach(function (el) {
      if (el.closest && el.closest('.hk-lang-toggle, .hk-lang-seg')) return;
      if (el.classList.contains('hk-lang-toggle') || el.classList.contains('hk-lang-seg')) return;
      // Khi \u0111ang xem Ti\u1EBFng Vi\u1EC7t (VI), n\u00FAt hi\u1EC3n th\u1ECB 'EN' \u0111\u1EC3 b\u1EA5m chuy\u1EC3n sang Anh
      // Khi \u0111ang xem Ti\u1EBFng Anh (EN), n\u00FAt hi\u1EC3n th\u1ECB 'VIE' \u0111\u1EC3 b\u1EA5m chuy\u1EC3n sang Vi\u1EC7t
      const targetLabel = lang === 'vi' ? 'EN' : 'VIE';
      const nextLang = lang === 'vi' ? 'en' : 'vi';

      const span = el.querySelector('[data-i18n="nav.lang_toggle"]') || el.querySelector('span');
      if (span) {
        span.textContent = targetLabel;
      } else if (!el.querySelector('svg')) {
        el.textContent = targetLabel;
      }

      // C\u1EADp nh\u1EADt l\u1EA1i href n\u1EBFu l\u00E0 link
      if (el.tagName === 'A') {
        const href = el.getAttribute('href');
        if (href && (href.includes('/lang') || href.includes('/language'))) {
          const ctx = (document.body && document.body.getAttribute('data-ctx')) || resolveCtx(null);
          el.setAttribute('href', ctx + '/lang?lang=' + nextLang);
        }
      }
    });
  }

  // =====================================================================
  // G\u1EAEN B\u1EAET S\u1EF0 KI\u1EC6N CHO T\u1EA4T C\u1EA2 N\u00DAT EN/VIE TR\u00CAN M\u1ECCI TRANG
  // =====================================================================
  function bindUniversalSwitchers() {
    const candidates = document.querySelectorAll(
      '.lang-switch, .lang-switcher, [data-lang-toggle], [data-lang-switch], a[href*="/lang"], a[href*="/language"], .text-482, p.text-7920, .pt-lang, .rc-lang-btn, .hk-lang-btn, .fnb-lang-btn'
    );

    candidates.forEach(function (el) {
      if (el.__gh_switcher_bound) return;
      if ((el.closest && el.closest('.hk-lang-single-btn')) || el.classList.contains('hk-lang-single-btn')) return;

      const txt = (el.innerText || el.textContent || '').trim().toUpperCase();
      const isSwitcher =
        txt === 'EN' || txt === 'VIE' || txt === 'VI' || txt === 'EN/VIE' || txt === 'EN / VIE' ||
        el.classList.contains('lang-switch') || el.classList.contains('lang-switcher') ||
        el.classList.contains('pt-lang') ||
      el.classList.contains('hk-lang-toggle') ||
      el.classList.contains('hk-lang-seg') || el.hasAttribute('data-lang-toggle') || el.hasAttribute('data-lang-switch') ||
        (el.tagName === 'A' && el.getAttribute('href') && (el.getAttribute('href').includes('/lang') || el.getAttribute('href').includes('/language')));

      if (isSwitcher) {
        el.__gh_switcher_bound = true;
        el.style.cursor = 'pointer';
        el.style.userSelect = 'none';

        el.addEventListener('click', function (e) {
          e.preventDefault();
          e.stopPropagation();

          const current = detectCurrentLang();
          const next = current === 'vi' ? 'en' : 'vi';

          // \u0110\u1ED3ng b\u1ED9 session ph\u00EDa server (LocaleFilter \u0111\u1ECDc ?lang=). keepalive \u0111\u1EC3 request kh\u00F4ng b\u1ECB hu\u1EF7
          // n\u1EBFu ng\u01B0\u1EDDi d\u00F9ng b\u1EA5m sang trang kh\u00E1c ngay sau khi \u0111\u1ED5i ng\u00F4n ng\u1EEF.
          const ctx = resolveCtx(el) || (document.body && document.body.getAttribute('data-ctx')) || '';
          fetch(ctx + '/language?lang=' + next + '&ajax=1', { credentials: 'same-origin', keepalive: true })
            .catch(function () {});

          // Chuy\u1EC3n \u0111\u1ED5i ng\u00F4n ng\u1EEF t\u1EE9c th\u00EC tr\u00EAn giao di\u1EC7n
          applyLanguage(next);
        });
      }
    });
  }

  // =====================================================================
  // THEO D\u00D5I N\u1ED8I DUNG \u0110\u1ED8NG (MutationObserver)
  // =====================================================================
  function setupMutationObserver() {
    if (!window.MutationObserver) return;

    const observer = new MutationObserver(function (mutations) {
      const lang = detectCurrentLang();
      // MutationObserver runs before paint: translate new content without a visible English frame.
      observer.disconnect();
      try {
        mutations.forEach(function (m) {
          if (m.type === 'attributes') translateAttributes(m.target, lang);
          else if (m.type === 'characterData') translateNode(m.target, lang);
          else m.addedNodes.forEach(function (added) {
            if (added.nodeType === Node.ELEMENT_NODE || added.nodeType === Node.TEXT_NODE) translateNode(added, lang);
          });
        });
        bindUniversalSwitchers();
      } finally {
        observer.observe(document.body, { childList: true, subtree: true, characterData: true,
          attributes: true, attributeFilter: TRANSLATABLE_ATTRS });
      }
    });

    observer.observe(document.body, {
      childList: true,
      subtree: true,
      characterData: true,
      attributes: true,
      attributeFilter: TRANSLATABLE_ATTRS
    });
  }

  // Export API to\u00E0n c\u1EE5c \u0111\u1EC3 b\u1EA5t k\u1EF3 script n\u00E0o kh\u00E1c c\u0169ng c\u00F3 th\u1EC3 g\u1ECDi
  window.GH_I18N = {
    detect: detectCurrentLang,
    switchLanguage: applyLanguage,
    lookup: lookupTranslation,
    register: registerPack,
    text: function (value) { return lookupTranslation(value, detectCurrentLang()) || value; },
    // D\u1ECBch ngay m\u1ED9t c\u00E2y DOM v\u1EEBa \u0111\u01B0\u1EE3c ch\u00E8n (vd n\u1ED9i dung h\u1ED9p tho\u1EA1i) thay v\u00EC ch\u1EDD MutationObserver
    translate: function (el) { if (el) translateNode(el, detectCurrentLang()); }
  };

  // =====================================================================
  // KH\u1EDEI CH\u1EA0Y H\u1EC6 TH\u1ED0NG
  // =====================================================================
  function init() {
    if (engineReady || !document.body) return;
    engineReady = true;
    if (window.GH_SITE_MOTION && document.documentElement.dataset.ghInitialLang) {
      document.body.setAttribute('data-lang', document.documentElement.dataset.ghInitialLang);
    }
    const lang = detectCurrentLang();
    applyLanguage(lang);
    bindUniversalSwitchers();
    setupMutationObserver();
  }

  // Native page transitions capture the destination before DOMContentLoaded on some loads.
  // Translate synchronously at that boundary so the snapshot never starts in English.
  window.addEventListener('pagereveal', init);
  if (window.GH_SITE_MOTION && !document.body && window.MutationObserver) {
    const bodyReady = new MutationObserver(function () {
      if (!document.body) return;
      bodyReady.disconnect();
      init();
    });
    bodyReady.observe(document.documentElement, { childList: true });
  } else if (window.GH_SITE_MOTION && document.body) {
    init();
  }
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  } else {
    init();
  }

  // Ch\u1EC9 nh\u1EADn th\u00F4ng \u0111i\u1EC7p c\u00F9ng origin t\u1EEB trang Admin cha.
  window.addEventListener('message', function (event) {
    if (event.origin !== window.location.origin || !event.data || event.data.type !== 'gh-language-change') return;
    const lang = event.data.lang === 'vi' ? 'vi' : 'en';
    applyLanguage(lang);
  });

})();
