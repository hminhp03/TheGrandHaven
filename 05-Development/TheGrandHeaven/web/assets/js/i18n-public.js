/**
 * i18n-public.js \u2014 T\u1EEB \u0111i\u1EC3n song ng\u1EEF EN <-> VI cho c\u00E1c trang c\u00F4ng khai:
 * Trang ch\u1EE7, danh s\u00E1ch & chi ti\u1EBFt Villa (xem i18n-packages.js cho trang Package).
 *
 * Layer: View (static asset)
 * Module: 2 (Booking & Browse)
 * UC: UC-01 (Language preference)
 * BR: Kh\u00F4ng c\u00F3
 * @author TheGrandHaven Team
 *
 * N\u1EA1p TR\u01AF\u1EDAC i18n.js. N\u1ED9i dung m\u00F4 t\u1EA3 villa l\u00E0 d\u1EEF li\u1EC7u seed trong resort.sql: kh\u1EDBp nguy\u00EAn v\u0103n ti\u1EBFng Anh;
 * d\u1EEF li\u1EC7u m\u1EDBi th\u00EAm v\u00E0o DB ch\u01B0a c\u00F3 b\u1EA3n d\u1ECBch s\u1EBD hi\u1EC3n th\u1ECB ti\u1EBFng Anh (kh\u00F4ng l\u1ED7i).
 * T\u00EAn ri\u00EAng c\u1EE7a villa/g\u00F3i (Garden Serenity Villa, Bed & Breakfast ...) \u0111\u01B0\u1EE3c gi\u1EEF nguy\u00EAn.
 */
(window.GH_I18N_EXTRA = window.GH_I18N_EXTRA || []).push({
  phrases: {
    // \u2500\u2500 \u0110\u1EB7t ph\u00F2ng nhanh (thanh t\u00ECm ki\u1EBFm trang ch\u1EE7) \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    [`Arrival`]: `Ng\u00E0y \u0111\u1EBFn`,
    [`Departure`]: `Ng\u00E0y \u0111i`,
    [`Apply`]: `\u00C1p d\u1EE5ng`,
    [`Guests`]: `Kh\u00E1ch`,
    [`Rooms`]: `Ph\u00F2ng`,
    [`Room`]: `Ph\u00F2ng`,
    [`Search availability \u2192`]: `T\u00ECm ph\u00F2ng tr\u1ED1ng \u2192`,
    [`13 years old and over`]: `T\u1EEB 13 tu\u1ED5i tr\u1EDF l\u00EAn`,
    [`2 - 12 years`]: `T\u1EEB 2 \u0111\u1EBFn 12 tu\u1ED5i`,
    [`Add room +`]: `Th\u00EAm ph\u00F2ng +`,
    [`Adults`]: `Ng\u01B0\u1EDDi l\u1EDBn`,
    [`Children`]: `Tr\u1EBB em`,
    [`Choose your dates`]: `Ch\u1ECDn ng\u00E0y c\u1EE7a b\u1EA1n`,
    [`Previous month`]: `Th\u00E1ng tr\u01B0\u1EDBc`,
    [`Next month`]: `Th\u00E1ng sau`,
    [`Fewer adults`]: `B\u1EDBt ng\u01B0\u1EDDi l\u1EDBn`,
    [`More adults`]: `Th\u00EAm ng\u01B0\u1EDDi l\u1EDBn`,
    [`Fewer children`]: `B\u1EDBt tr\u1EBB em`,
    [`More children`]: `Th\u00EAm tr\u1EBB em`,
    [`Previous villas`]: `Bi\u1EC7t th\u1EF1 tr\u01B0\u1EDBc`,
    [`Next villas`]: `Bi\u1EC7t th\u1EF1 sau`,
    [`Previous photo`]: `\u1EA2nh tr\u01B0\u1EDBc`,
    [`Next photo`]: `\u1EA2nh sau`,

    // \u2500\u2500 Trang ch\u1EE7 \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    [`The haven`]: `Ch\u1ED1n ngh\u1EC9 d\u01B0\u1EE1ng`,
    [`Space to return to yourself.`]: `Kho\u1EA3ng l\u1EB7ng \u0111\u1EC3 tr\u1EDF v\u1EC1 v\u1EDBi ch\u00EDnh m\u00ECnh.`,
    [`The Grand Haven is an intimate refuge where privacy is instinctive and every day remains beautifully unhurried. Your host quietly connects villa, table and treatment into one seamless stay.`]:
      `The Grand Haven l\u00E0 ch\u1ED1n ngh\u1EC9 d\u01B0\u1EE1ng ri\u00EAng t\u01B0, n\u01A1i s\u1EF1 k\u00EDn \u0111\u00E1o l\u00E0 \u0111i\u1EC1u t\u1EF1 nhi\u00EAn v\u00E0 m\u1ED7i ng\u00E0y tr\u00F4i qua th\u1EADt thong th\u1EA3. Ng\u01B0\u1EDDi ch\u1EE7 nh\u00E0 l\u1EB7ng l\u1EBD k\u1EBFt n\u1ED1i bi\u1EC7t th\u1EF1, b\u00E0n \u0103n v\u00E0 li\u1EC7u tr\u00ECnh tr\u1ECB li\u1EC7u th\u00E0nh m\u1ED9t k\u1EF3 ngh\u1EC9 li\u1EC1n m\u1EA1ch.`,
    [`"Luxury here is measured in time, stillness and the freedom to disappear."`]:
      `"S\u1EF1 sang tr\u1ECDng \u1EDF \u0111\u00E2y \u0111\u01B0\u1EE3c \u0111o b\u1EB1ng th\u1EDDi gian, s\u1EF1 t\u0129nh l\u1EB7ng v\u00E0 t\u1EF1 do \u0111\u01B0\u1EE3c bi\u1EBFn m\u1EA5t kh\u1ECFi th\u1EBF gi\u1EDBi."`,
    [`Private residences`]: `Bi\u1EC7t th\u1EF1 ri\u00EAng t\u01B0`,
    [`Villas made for disappearing.`]: `Nh\u1EEFng bi\u1EC7t th\u1EF1 sinh ra \u0111\u1EC3 b\u1EA1n l\u00E1nh xa m\u1ECDi \u1ED3n \u00E0o.`,
    [`Choose the horizon that feels most like your own.`]: `H\u00E3y ch\u1ECDn \u0111\u01B0\u1EDDng ch\u00E2n tr\u1EDDi gi\u1ED1ng b\u1EA1n nh\u1EA5t.`,
    [`From`]: `T\u1EEB`,
    [`/ night`]: `/ \u0111\u00EAm`,
    [`Discover more \u2192`]: `Kh\u00E1m ph\u00E1 th\u00EAm \u2192`,
    [`View all villas \u2192`]: `Xem t\u1EA5t c\u1EA3 bi\u1EC7t th\u1EF1 \u2192`,
    [`Restorative retreats`]: `K\u1EF3 ngh\u1EC9 ph\u1EE5c h\u1ED3i`,
    [`Arrive with an intention. Leave with a rhythm.`]: `\u0110\u1EBFn v\u1EDBi m\u1ED9t \u00FD ni\u1EC7m. Ra v\u1EC1 v\u1EDBi m\u1ED9t nh\u1ECBp s\u1ED1ng m\u1EDBi.`,
    [`Three- and five-night journeys bring accommodation, mindful movement, nourishing meals and selected therapies into a considered whole. Every package can be gently personalized before arrival.`]:
      `Nh\u1EEFng h\u00E0nh tr\u00ECnh ba v\u00E0 n\u0103m \u0111\u00EAm k\u1EBFt h\u1EE3p ch\u1ED7 ngh\u1EC9, v\u1EADn \u0111\u1ED9ng ch\u00E1nh ni\u1EC7m, b\u1EEFa \u0103n b\u1ED5 d\u01B0\u1EE1ng v\u00E0 c\u00E1c li\u1EC7u ph\u00E1p ch\u1ECDn l\u1ECDc th\u00E0nh m\u1ED9t t\u1ED5ng th\u1EC3 chu \u0111\u00E1o. M\u1ED7i g\u00F3i \u0111\u1EC1u c\u00F3 th\u1EC3 \u0111\u01B0\u1EE3c \u0111i\u1EC1u ch\u1EC9nh nh\u1EB9 nh\u00E0ng theo \u00FD b\u1EA1n tr\u01B0\u1EDBc khi \u0111\u1EBFn.`,
    [`Explore retreat packages`]: `Kh\u00E1m ph\u00E1 c\u00E1c g\u00F3i ngh\u1EC9 d\u01B0\u1EE1ng`,
    [`Island table`]: `B\u00E0n \u0103n tr\u00EAn \u0111\u1EA3o`,
    [`Food that follows the day.`]: `\u1EA8m th\u1EF1c thu\u1EADn theo nh\u1ECBp ng\u00E0y.`,
    [`Breakfast under the palms, a barefoot lunch by the water and a candlelit tasting menu after dusk. Share dietary needs and allergies with us; our kitchen will shape each meal with care.`]:
      `B\u1EEFa s\u00E1ng d\u01B0\u1EDBi t\u00E1n d\u1EEBa, b\u1EEFa tr\u01B0a ch\u00E2n tr\u1EA7n b\u00EAn m\u1EB7t n\u01B0\u1EDBc v\u00E0 th\u1EF1c \u0111\u01A1n th\u01B0\u1EDFng th\u1EE9c d\u01B0\u1EDBi \u00E1nh n\u1EBFn khi ho\u00E0ng h\u00F4n bu\u00F4ng. H\u00E3y cho ch\u00FAng t\u00F4i bi\u1EBFt nhu c\u1EA7u \u0103n u\u1ED1ng v\u00E0 d\u1ECB \u1EE9ng c\u1EE7a b\u1EA1n; nh\u00E0 b\u1EBFp s\u1EBD chu\u1EA9n b\u1ECB t\u1EEBng b\u1EEFa \u0103n th\u1EADt chu \u0111\u00E1o.`,
    [`Discover dining`]: `Kh\u00E1m ph\u00E1 \u1EA9m th\u1EF1c`,
    [`Treatments, timed to your tide.`]: `Li\u1EC7u tr\u00ECnh, theo nh\u1ECBp th\u1EE7y tri\u1EC1u c\u1EE7a ri\u00EAng b\u1EA1n.`,
    [`Select the therapy that meets you where you are-from grounding massage to cooling botanical rituals-then reserve a private treatment time that fits your stay.`]:
      `Ch\u1ECDn li\u1EC7u ph\u00E1p ph\u00F9 h\u1EE3p v\u1EDBi tr\u1EA1ng th\u00E1i c\u1EE7a b\u1EA1n \u2014 t\u1EEB massage c\u00E2n b\u1EB1ng \u0111\u1EBFn nghi th\u1EE9c th\u1EA3o m\u1ED9c d\u1ECBu m\u00E1t \u2014 r\u1ED3i \u0111\u1EB7t m\u1ED9t khung gi\u1EDD tr\u1ECB li\u1EC7u ri\u00EAng t\u01B0 v\u1EEBa v\u1EDBi k\u1EF3 ngh\u1EC9.`,
    [`View spa treatments`]: `Xem c\u00E1c li\u1EC7u tr\u00ECnh spa`,
    [`A day at Grand Haven`]: `M\u1ED9t ng\u00E0y t\u1EA1i Grand Haven`,
    [`Nothing scheduled. Everything possible.`]: `Kh\u00F4ng l\u1ECBch tr\u00ECnh n\u00E0o \u00E9p bu\u1ED9c. M\u1ECDi \u0111i\u1EC1u \u0111\u1EC1u c\u00F3 th\u1EC3.`,
    [`Your personal itinerary keeps each chosen moment together, while leaving generous room for the unexpected.`]:
      `L\u1ECBch tr\u00ECnh c\u00E1 nh\u00E2n gi\u1EEF l\u1EA1i t\u1EEBng kho\u1EA3nh kh\u1EAFc b\u1EA1n \u0111\u00E3 ch\u1ECDn, \u0111\u1ED3ng th\u1EDDi ch\u1EEBa nhi\u1EC1u kho\u1EA3ng tr\u1ED1ng cho nh\u1EEFng \u0111i\u1EC1u b\u1EA5t ng\u1EDD.`,
    [`Dawn breathwork`]: `H\u00EDt th\u1EDF l\u00FAc b\u00ECnh minh`,
    [`Meet the day in the garden pavilion.`]: `\u0110\u00F3n ng\u00E0y m\u1EDBi trong gian \u0111\u00ECnh gi\u1EEFa khu v\u01B0\u1EDDn.`,
    [`Slow breakfast`]: `B\u1EEFa s\u00E1ng thong th\u1EA3`,
    [`Seasonal fruit, warm bread and your usual tea.`]: `Tr\u00E1i c\u00E2y theo m\u00F9a, b\u00E1nh m\u00EC n\u00F3ng v\u00E0 t\u00E1ch tr\u00E0 quen thu\u1ED9c c\u1EE7a b\u1EA1n.`,
    [`Botanical therapy`]: `Li\u1EC7u ph\u00E1p th\u1EA3o m\u1ED9c`,
    [`A private treatment reserved in your stay.`]: `M\u1ED9t li\u1EC7u tr\u00ECnh ri\u00EAng t\u01B0 \u0111\u01B0\u1EE3c d\u00E0nh s\u1EB5n trong k\u1EF3 ngh\u1EC9 c\u1EE7a b\u1EA1n.`,
    [`Dinner at Ember`]: `B\u1EEFa t\u1ED1i t\u1EA1i Ember`,
    [`A menu guided by reef, garden and flame.`]: `Th\u1EF1c \u0111\u01A1n l\u1EA5y c\u1EA3m h\u1EE9ng t\u1EEB r\u1EA1n san h\u00F4, khu v\u01B0\u1EDDn v\u00E0 ng\u1ECDn l\u1EEDa.`,
    [`"Every detail felt considered, yet nothing felt arranged. We found our own pace almost immediately."`]:
      `"T\u1EEBng chi ti\u1EBFt \u0111\u1EC1u \u0111\u01B0\u1EE3c ch\u0103m ch\u00FAt, nh\u01B0ng ch\u1EB3ng c\u00F3 g\u00EC g\u01B0\u1EE3ng \u00E9p. Ch\u00FAng t\u00F4i t\u00ECm \u0111\u01B0\u1EE3c nh\u1ECBp s\u1ED1ng c\u1EE7a ri\u00EAng m\u00ECnh g\u1EA7n nh\u01B0 ngay l\u1EADp t\u1EE9c."`,
    [`Elena & Marc`]: `Elena & Marc`,
    [`Five nights \u00B7 Tide Pavilion`]: `N\u0103m \u0111\u00EAm \u00B7 Tide Pavilion`,
    [`Stay`]: `L\u01B0u tr\u00FA`,
    [`A secluded tropical shore \u00B7 Arrival details`]: `B\u1EDD bi\u1EC3n nhi\u1EC7t \u0111\u1EDBi bi\u1EC7t l\u1EADp \u00B7 Th\u00F4ng tin \u0111\u1EBFn`,
    [`shared with confirmed guests`]: `\u0111\u01B0\u1EE3c g\u1EEDi ri\u00EAng cho kh\u00E1ch \u0111\u00E3 x\u00E1c nh\u1EADn`,

    // \u2500\u2500 Danh s\u00E1ch villa \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    [`Accommodation`]: `L\u01B0u tr\u00FA`,
    [`A private tropical sanctuary of timeless luxury`]: `Th\u00E1nh \u0111\u1ECBa nhi\u1EC7t \u0111\u1EDBi ri\u00EAng t\u01B0 v\u1EDBi s\u1EF1 sang tr\u1ECDng v\u01B0\u1EE3t th\u1EDDi gian`,
    [`Discover a world of refined comfort at The Grand Haven, where six distinctive villa collections bring together tropical beauty, classical elegance, and exceptional privacy. From intimate garden hideaways and private pool wellness villas to spacious oceanfront residences and our exclusive Presidential Royal Villa, each retreat is thoughtfully designed to create a memorable stay for couples, families, and distinguished guests.`]:
      `Kh\u00E1m ph\u00E1 th\u1EBF gi\u1EDBi ti\u1EC7n nghi tinh t\u1EBF t\u1EA1i The Grand Haven, n\u01A1i s\u00E1u b\u1ED9 s\u01B0u t\u1EADp bi\u1EC7t th\u1EF1 ri\u00EAng bi\u1EC7t h\u1ED9i t\u1EE5 v\u1EBB \u0111\u1EB9p nhi\u1EC7t \u0111\u1EDBi, n\u00E9t thanh l\u1ECBch c\u1ED5 \u0111i\u1EC3n v\u00E0 s\u1EF1 ri\u00EAng t\u01B0 tuy\u1EC7t \u0111\u1ED1i. T\u1EEB nh\u1EEFng g\u00F3c v\u01B0\u1EDDn k\u00EDn \u0111\u00E1o v\u00E0 bi\u1EC7t th\u1EF1 ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe c\u00F3 h\u1ED3 b\u01A1i ri\u00EAng \u0111\u1EBFn c\u00E1c dinh th\u1EF1 r\u1ED9ng r\u00E3i b\u00EAn b\u1EDD bi\u1EC3n v\u00E0 Presidential Royal Villa \u0111\u1ED9c quy\u1EC1n, m\u1ED7i n\u01A1i ngh\u1EC9 \u0111\u1EC1u \u0111\u01B0\u1EE3c thi\u1EBFt k\u1EBF chu \u0111\u00E1o \u0111\u1EC3 mang l\u1EA1i k\u1EF3 l\u01B0u tr\u00FA \u0111\u00E1ng nh\u1EDB cho c\u00E1c c\u1EB7p \u0111\u00F4i, gia \u0111\u00ECnh v\u00E0 qu\u00FD kh\u00E1ch.`,
    [`Surrounded by lush tropical gardens or overlooking breathtaking ocean views, our villas feature elegant bedrooms, private swimming pools, inviting indoor and outdoor living spaces, and carefully curated amenities. Whether you seek a peaceful wellness escape, a luxurious family retreat, or an extraordinary private estate with personalized butler and concierge services, The Grand Haven offers an accommodation experience tailored to your style of travel.`]:
      `Bao quanh b\u1EDFi nh\u1EEFng khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi t\u01B0\u01A1i t\u1ED1t ho\u1EB7c nh\u00ECn ra khung c\u1EA3nh \u0111\u1EA1i d\u01B0\u01A1ng ngo\u1EA1n m\u1EE5c, c\u00E1c bi\u1EC7t th\u1EF1 c\u1EE7a ch\u00FAng t\u00F4i c\u00F3 ph\u00F2ng ng\u1EE7 thanh l\u1ECBch, h\u1ED3 b\u01A1i ri\u00EAng, kh\u00F4ng gian s\u1ED1ng trong nh\u00E0 v\u00E0 ngo\u00E0i tr\u1EDDi \u1EA5m c\u00FAng c\u00F9ng ti\u1EC7n nghi \u0111\u01B0\u1EE3c tuy\u1EC3n ch\u1ECDn k\u1EF9 l\u01B0\u1EE1ng. D\u00F9 b\u1EA1n t\u00ECm m\u1ED9t n\u01A1i ngh\u1EC9 d\u01B0\u1EE1ng y\u00EAn b\u00ECnh, m\u1ED9t k\u1EF3 ngh\u1EC9 sang tr\u1ECDng cho gia \u0111\u00ECnh hay m\u1ED9t dinh th\u1EF1 ri\u00EAng \u0111\u1EB7c bi\u1EC7t v\u1EDBi d\u1ECBch v\u1EE5 qu\u1EA3n gia v\u00E0 l\u1EC5 t\u00E2n c\u00E1 nh\u00E2n h\u00F3a, The Grand Haven \u0111\u1EC1u mang \u0111\u1EBFn tr\u1EA3i nghi\u1EC7m l\u01B0u tr\u00FA ph\u00F9 h\u1EE3p v\u1EDBi phong c\u00E1ch du l\u1ECBch c\u1EE7a b\u1EA1n.`,
    [`Unwind beside your private pool, enjoy the serenity of your own garden, or take in the ocean breeze from a sunlit terrace. With signature dining, spa and wellness experiences, and personalized services available throughout the resort, every stay invites you to slow down, reconnect, and experience tropical luxury at its finest.`]:
      `Th\u01B0 gi\u00E3n b\u00EAn h\u1ED3 b\u01A1i ri\u00EAng, t\u1EADn h\u01B0\u1EDFng s\u1EF1 thanh b\u00ECnh c\u1EE7a khu v\u01B0\u1EDDn c\u1EE7a b\u1EA1n ho\u1EB7c \u0111\u00F3n l\u00E0n gi\u00F3 bi\u1EC3n tr\u00EAn s\u00E2n hi\u00EAn ng\u1EADp n\u1EAFng. V\u1EDBi \u1EA9m th\u1EF1c \u0111\u1EB7c tr\u01B0ng, tr\u1EA3i nghi\u1EC7m spa v\u00E0 ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe c\u00F9ng c\u00E1c d\u1ECBch v\u1EE5 c\u00E1 nh\u00E2n h\u00F3a tr\u00EAn kh\u1EAFp khu ngh\u1EC9 d\u01B0\u1EE1ng, m\u1ED7i k\u1EF3 l\u01B0u tr\u00FA \u0111\u1EC1u m\u1EDDi g\u1ECDi b\u1EA1n s\u1ED1ng ch\u1EADm l\u1EA1i, k\u1EBFt n\u1ED1i l\u1EA1i v\u00E0 c\u1EA3m nh\u1EADn s\u1EF1 sang tr\u1ECDng nhi\u1EC7t \u0111\u1EDBi \u1EDF m\u1EE9c tinh t\u00FAy nh\u1EA5t.`,
    [`incl. taxes & fees`]: `\u0111\u00E3 g\u1ED3m thu\u1EBF & ph\u00ED`,
    [`Discover a peaceful tropical hideaway where classical resort elegance meets the natural beauty of lush gardens. Garden Serenity Villa is made for couples who want privacy and calm: a private plunge pool, a secluded garden, and warm natural materials that feel refined yet welcoming. Wake up surrounded by greenery, linger over a quiet morning on your terrace, or sink into the freestanding bathtub after a day at the resort. Every detail invites you to slow down.`]:
      `Kh\u00E1m ph\u00E1 ch\u1ED1n \u1EA9n m\u00ECnh nhi\u1EC7t \u0111\u1EDBi y\u00EAn b\u00ECnh, n\u01A1i n\u00E9t thanh l\u1ECBch c\u1ED5 \u0111i\u1EC3n c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng g\u1EB7p v\u1EBB \u0111\u1EB9p t\u1EF1 nhi\u00EAn c\u1EE7a nh\u1EEFng khu v\u01B0\u1EDDn xanh m\u01B0\u1EDBt. Garden Serenity Villa d\u00E0nh cho c\u00E1c c\u1EB7p \u0111\u00F4i mu\u1ED1n s\u1EF1 ri\u00EAng t\u01B0 v\u00E0 t\u0129nh l\u1EB7ng: h\u1ED3 b\u01A1i nh\u1ECF ri\u00EAng, khu v\u01B0\u1EDDn k\u00EDn \u0111\u00E1o v\u00E0 ch\u1EA5t li\u1EC7u t\u1EF1 nhi\u00EAn \u1EA5m \u00E1p, tinh t\u1EBF m\u00E0 v\u1EABn th\u00E2n thi\u1EC7n. Th\u1EE9c d\u1EADy gi\u1EEFa m\u00E0u xanh c\u00E2y c\u1ECF, n\u00E1n l\u1EA1i m\u1ED9t bu\u1ED5i s\u00E1ng y\u00EAn t\u0129nh tr\u00EAn s\u00E2n hi\u00EAn ho\u1EB7c ng\u00E2m m\u00ECnh trong b\u1ED3n t\u1EAFm \u0111\u1EE9ng \u0111\u1ED9c l\u1EADp sau m\u1ED9t ng\u00E0y \u1EDF khu ngh\u1EC9 d\u01B0\u1EE1ng. M\u1ECDi chi ti\u1EBFt \u0111\u1EC1u m\u1EDDi g\u1ECDi b\u1EA1n s\u1ED1ng ch\u1EADm l\u1EA1i.`,
    [`Reconnect with yourself in a villa designed around privacy, relaxation, and well-being. Surrounded by tropical greenery, the Private Pool Wellness Villa pairs natural finishes with a private swimming pool, an inviting outdoor lounge, and a calm atmosphere inspired by Bali's wellness traditions. Begin the day with a swim, take herbal tea on the terrace, or spend a quiet afternoon in your own sanctuary. It is a balance of tropical comfort and understated luxury for couples seeking a restorative escape.`]:
      `K\u1EBFt n\u1ED1i l\u1EA1i v\u1EDBi ch\u00EDnh m\u00ECnh trong m\u1ED9t bi\u1EC7t th\u1EF1 \u0111\u01B0\u1EE3c thi\u1EBFt k\u1EBF xoay quanh s\u1EF1 ri\u00EAng t\u01B0, th\u01B0 gi\u00E3n v\u00E0 s\u1EE9c kh\u1ECFe. Gi\u1EEFa kh\u00F4ng gian xanh nhi\u1EC7t \u0111\u1EDBi, Private Pool Wellness Villa k\u1EBFt h\u1EE3p ho\u00E0n thi\u1EC7n t\u1EF1 nhi\u00EAn v\u1EDBi h\u1ED3 b\u01A1i ri\u00EAng, khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi \u1EA5m c\u00FAng v\u00E0 b\u1EA7u kh\u00F4ng kh\u00ED t\u0129nh l\u1EB7ng l\u1EA5y c\u1EA3m h\u1EE9ng t\u1EEB truy\u1EC1n th\u1ED1ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe c\u1EE7a Bali. B\u1EAFt \u0111\u1EA7u ng\u00E0y m\u1EDBi b\u1EB1ng m\u1ED9t v\u00F2ng b\u01A1i, nh\u00E2m nhi tr\u00E0 th\u1EA3o m\u1ED9c tr\u00EAn s\u00E2n hi\u00EAn ho\u1EB7c d\u00E0nh m\u1ED9t bu\u1ED5i chi\u1EC1u y\u00EAn t\u0129nh trong th\u00E1nh \u0111\u1ECBa c\u1EE7a ri\u00EAng b\u1EA1n. \u0110\u00F3 l\u00E0 s\u1EF1 c\u00E2n b\u1EB1ng gi\u1EEFa ti\u1EC7n nghi nhi\u1EC7t \u0111\u1EDBi v\u00E0 sang tr\u1ECDng k\u00EDn \u0111\u00E1o d\u00E0nh cho c\u00E1c c\u1EB7p \u0111\u00F4i t\u00ECm ki\u1EBFm m\u1ED9t chuy\u1EBFn ngh\u1EC9 d\u01B0\u1EE1ng ph\u1EE5c h\u1ED3i.`,
    [`Panoramic sea views meet spacious interiors and refined tropical design. With two bedrooms, a private infinity swimming pool and an ocean-facing terrace, the Oceanfront Wellness Villa gives families and small groups comfort and privacy in equal measure. Watch the ocean from your terrace, gather in the living and dining area, or float in your infinity pool as the sea breeze drifts through. Every space brings the calm of the coast into your stay.`]:
      `T\u1EA7m nh\u00ECn to\u00E0n c\u1EA3nh ra bi\u1EC3n h\u00F2a c\u00F9ng n\u1ED9i th\u1EA5t r\u1ED9ng r\u00E3i v\u00E0 thi\u1EBFt k\u1EBF nhi\u1EC7t \u0111\u1EDBi tinh t\u1EBF. V\u1EDBi hai ph\u00F2ng ng\u1EE7, h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c ri\u00EAng v\u00E0 s\u00E2n hi\u00EAn h\u01B0\u1EDBng bi\u1EC3n, Oceanfront Wellness Villa mang \u0111\u1EBFn cho gia \u0111\u00ECnh v\u00E0 nh\u00F3m nh\u1ECF s\u1EF1 tho\u1EA3i m\u00E1i v\u00E0 ri\u00EAng t\u01B0 ngang nhau. Ng\u1EAFm \u0111\u1EA1i d\u01B0\u01A1ng t\u1EEB s\u00E2n hi\u00EAn, qu\u00E2y qu\u1EA7n trong khu ph\u00F2ng kh\u00E1ch v\u00E0 ph\u00F2ng \u0103n, ho\u1EB7c th\u1EA3 m\u00ECnh trong h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c khi gi\u00F3 bi\u1EC3n l\u00F9a qua. M\u1ED7i kh\u00F4ng gian \u0111\u1EC1u mang s\u1EF1 b\u00ECnh y\u00EAn c\u1EE7a b\u1EDD bi\u1EC3n v\u00E0o k\u1EF3 ngh\u1EC9 c\u1EE7a b\u1EA1n.`,
    [`Classical architectural details, natural stone, and warm teakwood give Heritage Garden Residence an atmosphere of understated grandeur. Set in a private tropical garden, this three-bedroom residence is a welcoming retreat for families and groups who want privacy and time together. Swim in your private pool, share leisurely meals in the dining area, or unwind in the outdoor lounge among lush greenery. It brings the comfort of a private home together with the hospitality of a luxury resort.`]:
      `Chi ti\u1EBFt ki\u1EBFn tr\u00FAc c\u1ED5 \u0111i\u1EC3n, \u0111\u00E1 t\u1EF1 nhi\u00EAn v\u00E0 g\u1ED7 t\u1EBFch \u1EA5m \u00E1p t\u1EA1o cho Heritage Garden Residence b\u1EA7u kh\u00F4ng kh\u00ED trang nh\u00E3, k\u00EDn \u0111\u00E1o. T\u1ECDa l\u1EA1c trong khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi ri\u00EAng, dinh th\u1EF1 ba ph\u00F2ng ng\u1EE7 n\u00E0y l\u00E0 n\u01A1i ngh\u1EC9 ng\u01A1i th\u00E2n m\u1EADt cho gia \u0111\u00ECnh v\u00E0 nh\u00F3m b\u1EA1n mu\u1ED1n c\u00F3 s\u1EF1 ri\u00EAng t\u01B0 v\u00E0 th\u1EDDi gian b\u00EAn nhau. B\u01A1i trong h\u1ED3 b\u01A1i ri\u00EAng, c\u00F9ng nhau th\u01B0\u1EDFng th\u1EE9c b\u1EEFa \u0103n thong th\u1EA3 t\u1EA1i khu \u0103n u\u1ED1ng ho\u1EB7c th\u01B0 gi\u00E3n \u1EDF khu ngo\u00E0i tr\u1EDDi gi\u1EEFa m\u00E0u xanh t\u01B0\u01A1i m\u00E1t. N\u01A1i \u0111\u00E2y k\u1EBFt h\u1EE3p s\u1EF1 \u1EA5m c\u00FAng c\u1EE7a m\u1ED9t ng\u00F4i nh\u00E0 ri\u00EAng v\u1EDBi l\u00F2ng hi\u1EBFu kh\u00E1ch c\u1EE7a m\u1ED9t khu ngh\u1EC9 d\u01B0\u1EE1ng sang tr\u1ECDng.`,
    [`Exceptional space and privacy define The Grand Haven Estate, a signature residence of classical tropical architecture, elegant interiors, and expansive private grounds. Four bedrooms, a large swimming pool, and generous living spaces make it the resort's most exclusive home for families and groups. Gather in the grand living room, share long meals in the private dining area, or spend an afternoon among the tropical gardens. For a special occasion or simply time together, it offers the freedom of a private residence with personalised resort hospitality.`]:
      `Kh\u00F4ng gian r\u1ED9ng l\u1EDBn v\u00E0 s\u1EF1 ri\u00EAng t\u01B0 tuy\u1EC7t \u0111\u1ED1i l\u00E0m n\u00EAn The Grand Haven Estate, dinh th\u1EF1 \u0111\u1EB7c tr\u01B0ng v\u1EDBi ki\u1EBFn tr\u00FAc nhi\u1EC7t \u0111\u1EDBi c\u1ED5 \u0111i\u1EC3n, n\u1ED9i th\u1EA5t thanh l\u1ECBch v\u00E0 khu\u00F4n vi\u00EAn ri\u00EAng r\u1ED9ng m\u00EAnh m\u00F4ng. B\u1ED1n ph\u00F2ng ng\u1EE7, h\u1ED3 b\u01A1i l\u1EDBn v\u00E0 c\u00E1c kh\u00F4ng gian s\u1ED1ng ph\u00F3ng kho\u00E1ng bi\u1EBFn \u0111\u00E2y th\u00E0nh ng\u00F4i nh\u00E0 \u0111\u1ED9c quy\u1EC1n nh\u1EA5t c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng d\u00E0nh cho gia \u0111\u00ECnh v\u00E0 nh\u00F3m b\u1EA1n. Qu\u00E2y qu\u1EA7n trong ph\u00F2ng kh\u00E1ch l\u1EDBn, c\u00F9ng th\u01B0\u1EDFng th\u1EE9c nh\u1EEFng b\u1EEFa \u0103n d\u00E0i trong khu \u0103n u\u1ED1ng ri\u00EAng ho\u1EB7c d\u00E0nh m\u1ED9t bu\u1ED5i chi\u1EC1u gi\u1EEFa nh\u1EEFng khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi. Cho m\u1ED9t d\u1ECBp \u0111\u1EB7c bi\u1EC7t hay \u0111\u01A1n gi\u1EA3n l\u00E0 th\u1EDDi gian b\u00EAn nhau, n\u01A1i \u0111\u00E2y mang l\u1EA1i s\u1EF1 t\u1EF1 do c\u1EE7a m\u1ED9t dinh th\u1EF1 ri\u00EAng c\u00F9ng l\u00F2ng hi\u1EBFu kh\u00E1ch c\u00E1 nh\u00E2n h\u00F3a c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng.`,
    [`The highest expression of exclusivity at The Grand Haven: an oceanfront residence where timeless royal elegance meets refined tropical architecture. Expansive living areas, five bedrooms, and sweeping ocean views are made for distinguished guests who value privacy, prestige, and personal service. Spend the day by the private infinity pool, host an elegant dinner in the formal dining room, or retreat to the entertainment room and the dedicated wellness suite. With a butler, a personal concierge, and VIP privileges, every detail is arranged for families, VIP travellers, and life's most memorable occasions.`]:
      `\u0110\u1EC9nh cao c\u1EE7a s\u1EF1 \u0111\u1ED9c quy\u1EC1n t\u1EA1i The Grand Haven: m\u1ED9t dinh th\u1EF1 b\u00EAn b\u1EDD bi\u1EC3n, n\u01A1i n\u00E9t thanh l\u1ECBch ho\u00E0ng gia v\u01B0\u1EE3t th\u1EDDi gian g\u1EB7p ki\u1EBFn tr\u00FAc nhi\u1EC7t \u0111\u1EDBi tinh t\u1EBF. Kh\u00F4ng gian s\u1ED1ng r\u1ED9ng l\u1EDBn, n\u0103m ph\u00F2ng ng\u1EE7 v\u00E0 t\u1EA7m nh\u00ECn bao qu\u00E1t ra \u0111\u1EA1i d\u01B0\u01A1ng d\u00E0nh cho nh\u1EEFng v\u1ECB kh\u00E1ch qu\u00FD tr\u1ECDng s\u1EF1 ri\u00EAng t\u01B0, \u0111\u1EB3ng c\u1EA5p v\u00E0 d\u1ECBch v\u1EE5 c\u00E1 nh\u00E2n. D\u00E0nh c\u1EA3 ng\u00E0y b\u00EAn h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c ri\u00EAng, t\u1ED5 ch\u1EE9c b\u1EEFa t\u1ED1i thanh l\u1ECBch trong ph\u00F2ng \u0103n trang tr\u1ECDng ho\u1EB7c ngh\u1EC9 ng\u01A1i trong ph\u00F2ng gi\u1EA3i tr\u00ED v\u00E0 ph\u00F2ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe ri\u00EAng. V\u1EDBi qu\u1EA3n gia, l\u1EC5 t\u00E2n c\u00E1 nh\u00E2n v\u00E0 \u0111\u1EB7c quy\u1EC1n VIP, m\u1ECDi chi ti\u1EBFt \u0111\u1EC1u \u0111\u01B0\u1EE3c s\u1EAFp \u0111\u1EB7t cho gia \u0111\u00ECnh, kh\u00E1ch VIP v\u00E0 nh\u1EEFng d\u1ECBp \u0111\u00E1ng nh\u1EDB nh\u1EA5t c\u1EE7a cu\u1ED9c \u0111\u1EDDi.`,

    // \u2500\u2500 Chi ti\u1EBFt villa \u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500
    [`The Grand Haven \u2014 A Tropical Sanctuary`]: `The Grand Haven \u2014 Th\u00E1nh \u0111\u1ECBa nhi\u1EC7t \u0111\u1EDBi`,
    [`Discover a peaceful tropical hideaway where classical resort elegance meets the natural beauty of lush gardens. Garden Serenity Villa is made for couples who want privacy and calm: a private plunge pool, a secluded garden, and warm natural materials that feel refined yet welcoming.`]:
      `Kh\u00E1m ph\u00E1 ch\u1ED1n \u1EA9n m\u00ECnh nhi\u1EC7t \u0111\u1EDBi y\u00EAn b\u00ECnh, n\u01A1i n\u00E9t thanh l\u1ECBch c\u1ED5 \u0111i\u1EC3n c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng g\u1EB7p v\u1EBB \u0111\u1EB9p t\u1EF1 nhi\u00EAn c\u1EE7a nh\u1EEFng khu v\u01B0\u1EDDn xanh m\u01B0\u1EDBt. Garden Serenity Villa d\u00E0nh cho c\u00E1c c\u1EB7p \u0111\u00F4i mu\u1ED1n s\u1EF1 ri\u00EAng t\u01B0 v\u00E0 t\u0129nh l\u1EB7ng: h\u1ED3 b\u01A1i nh\u1ECF ri\u00EAng, khu v\u01B0\u1EDDn k\u00EDn \u0111\u00E1o v\u00E0 ch\u1EA5t li\u1EC7u t\u1EF1 nhi\u00EAn \u1EA5m \u00E1p, tinh t\u1EBF m\u00E0 v\u1EABn th\u00E2n thi\u1EC7n.`,
    [`Wake up surrounded by greenery, linger over a quiet morning on your terrace, or sink into the freestanding bathtub after a day at the resort. Every detail invites you to slow down.`]:
      `Th\u1EE9c d\u1EADy gi\u1EEFa m\u00E0u xanh c\u00E2y c\u1ECF, n\u00E1n l\u1EA1i m\u1ED9t bu\u1ED5i s\u00E1ng y\u00EAn t\u0129nh tr\u00EAn s\u00E2n hi\u00EAn ho\u1EB7c ng\u00E2m m\u00ECnh trong b\u1ED3n t\u1EAFm \u0111\u1EE9ng \u0111\u1ED9c l\u1EADp sau m\u1ED9t ng\u00E0y \u1EDF khu ngh\u1EC9 d\u01B0\u1EE1ng. M\u1ECDi chi ti\u1EBFt \u0111\u1EC1u m\u1EDDi g\u1ECDi b\u1EA1n s\u1ED1ng ch\u1EADm l\u1EA1i.`,
    [`PRIVATE GARDEN VIEW`]: `H\u01AF\u1EDANG V\u01AF\u1EDCN RI\u00CANG`,
    [`TROPICAL GARDEN VIEW`]: `H\u01AF\u1EDANG V\u01AF\u1EDCN NHI\u1EC6T \u0110\u1EDAI`,
    [`PANORAMIC OCEAN VIEW`]: `H\u01AF\u1EDANG BI\u1EC2N TO\u00C0N C\u1EA2NH`,
    [`PRIVATE TROPICAL GARDEN`]: `V\u01AF\u1EDCN NHI\u1EC6T \u0110\u1EDAI RI\u00CANG`,
    [`Private Garden View`]: `H\u01B0\u1EDBng v\u01B0\u1EDDn ri\u00EAng`,
    [`Tropical Garden View`]: `H\u01B0\u1EDBng v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi`,
    [`Panoramic Ocean View`]: `H\u01B0\u1EDBng bi\u1EC3n to\u00E0n c\u1EA3nh`,
    [`Private Tropical Garden`]: `V\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi ri\u00EAng`,
    [`Room Features`]: `Ti\u1EC7n nghi ph\u00F2ng`,
    [`Perks & Benefits`]: `\u0110\u1EB7c quy\u1EC1n & L\u1EE3i \u00EDch`,
    [`Private plunge pool and tropical garden`]: `H\u1ED3 b\u01A1i nh\u1ECF ri\u00EAng v\u00E0 v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi`,
    [`Outdoor terrace`]: `S\u00E2n hi\u00EAn ngo\u00E0i tr\u1EDDi`,
    [`Freestanding bathtub and rain shower`]: `B\u1ED3n t\u1EAFm \u0111\u1EE9ng \u0111\u1ED9c l\u1EADp v\u00E0 v\u00F2i sen m\u01B0a`,
    [`Natural stone bathroom`]: `Ph\u00F2ng t\u1EAFm \u1ED1p \u0111\u00E1 t\u1EF1 nhi\u00EAn`,
    [`King-size bed`]: `Gi\u01B0\u1EDDng c\u1EE1 King`,
    [`Air conditioning`]: `\u0110i\u1EC1u h\u00F2a kh\u00F4ng kh\u00ED`,
    [`Flat-screen TV`]: `TV m\u00E0n h\u00ECnh ph\u1EB3ng`,
    [`Minibar`]: `Minibar`,
    [`Tea and coffee facilities`]: `Ti\u1EC7n nghi pha tr\u00E0 v\u00E0 c\u00E0 ph\u00EA`,
    [`Wardrobe and personal safe`]: `T\u1EE7 qu\u1EA7n \u00E1o v\u00E0 k\u00E9t an to\u00E0n c\u00E1 nh\u00E2n`,
    [`A welcome drink, seasonal fresh fruits, and herbal tea await on arrival.`]: `Th\u1EE9c u\u1ED1ng ch\u00E0o \u0111\u00F3n, tr\u00E1i c\u00E2y t\u01B0\u01A1i theo m\u00F9a v\u00E0 tr\u00E0 th\u1EA3o m\u1ED9c \u0111\u00E3 s\u1EB5n s\u00E0ng khi b\u1EA1n \u0111\u1EBFn.`,
    [`Relax in the privacy of your own plunge pool and tropical garden.`]: `Th\u01B0 gi\u00E3n trong s\u1EF1 ri\u00EAng t\u01B0 c\u1EE7a h\u1ED3 b\u01A1i nh\u1ECF v\u00E0 khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi c\u1EE7a b\u1EA1n.`,
    [`Enjoy the shared swimming pool, gardens, and scheduled group wellness activities of the resort.`]: `T\u1EADn h\u01B0\u1EDFng h\u1ED3 b\u01A1i chung, c\u00E1c khu v\u01B0\u1EDDn v\u00E0 nh\u1EEFng ho\u1EA1t \u0111\u1ED9ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe theo nh\u00F3m theo l\u1ECBch c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng.`,
    [`Breakfast, spa treatments, and special dining are included only in the package you select. Bed & Breakfast is the default package; other treatments and experiences can be added at an additional charge.`]:
      `B\u1EEFa s\u00E1ng, li\u1EC7u tr\u00ECnh spa v\u00E0 \u1EA9m th\u1EF1c \u0111\u1EB7c bi\u1EC7t ch\u1EC9 \u0111\u01B0\u1EE3c bao g\u1ED3m trong g\u00F3i b\u1EA1n ch\u1ECDn. Bed & Breakfast l\u00E0 g\u00F3i m\u1EB7c \u0111\u1ECBnh; c\u00E1c li\u1EC7u tr\u00ECnh v\u00E0 tr\u1EA3i nghi\u1EC7m kh\u00E1c c\u00F3 th\u1EC3 b\u1ED5 sung v\u1EDBi chi ph\u00ED th\u00EAm.`,
    [`Other villas`]: `C\u00E1c bi\u1EC7t th\u1EF1 kh\u00E1c`,
    [`See all villas`]: `Xem t\u1EA5t c\u1EA3 bi\u1EC7t th\u1EF1`,
    [`Villa`]: `Bi\u1EC7t th\u1EF1`,
    [`Bathtub and rain shower`]: `B\u1ED3n t\u1EAFm v\u00E0 v\u00F2i sen m\u01B0a`,
    [`Reconnect with yourself in a villa designed around privacy, relaxation, and well-being. Surrounded by tropical greenery, the Private Pool Wellness Villa pairs natural finishes with a private swimming pool, an inviting outdoor lounge, and a calm atmosphere inspired by Bali's wellness traditions.`]:
      `K\u1EBFt n\u1ED1i l\u1EA1i v\u1EDBi ch\u00EDnh m\u00ECnh trong m\u1ED9t bi\u1EC7t th\u1EF1 \u0111\u01B0\u1EE3c thi\u1EBFt k\u1EBF xoay quanh s\u1EF1 ri\u00EAng t\u01B0, th\u01B0 gi\u00E3n v\u00E0 s\u1EE9c kh\u1ECFe. Gi\u1EEFa kh\u00F4ng gian xanh nhi\u1EC7t \u0111\u1EDBi, Private Pool Wellness Villa k\u1EBFt h\u1EE3p ho\u00E0n thi\u1EC7n t\u1EF1 nhi\u00EAn v\u1EDBi h\u1ED3 b\u01A1i ri\u00EAng, khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi \u1EA5m c\u00FAng v\u00E0 b\u1EA7u kh\u00F4ng kh\u00ED t\u0129nh l\u1EB7ng l\u1EA5y c\u1EA3m h\u1EE9ng t\u1EEB truy\u1EC1n th\u1ED1ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe c\u1EE7a Bali.`,
    [`Panoramic sea views meet spacious interiors and refined tropical design. With two bedrooms, a private infinity swimming pool and an ocean-facing terrace, the Oceanfront Wellness Villa gives families and small groups comfort and privacy in equal measure.`]:
      `T\u1EA7m nh\u00ECn to\u00E0n c\u1EA3nh ra bi\u1EC3n h\u00F2a c\u00F9ng n\u1ED9i th\u1EA5t r\u1ED9ng r\u00E3i v\u00E0 thi\u1EBFt k\u1EBF nhi\u1EC7t \u0111\u1EDBi tinh t\u1EBF. V\u1EDBi hai ph\u00F2ng ng\u1EE7, h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c ri\u00EAng v\u00E0 s\u00E2n hi\u00EAn h\u01B0\u1EDBng bi\u1EC3n, Oceanfront Wellness Villa mang \u0111\u1EBFn cho gia \u0111\u00ECnh v\u00E0 nh\u00F3m nh\u1ECF s\u1EF1 tho\u1EA3i m\u00E1i v\u00E0 ri\u00EAng t\u01B0 ngang nhau.`,
    [`Classical architectural details, natural stone, and warm teakwood give Heritage Garden Residence an atmosphere of understated grandeur. Set in a private tropical garden, this three-bedroom residence is a welcoming retreat for families and groups who want privacy and time together.`]:
      `Chi ti\u1EBFt ki\u1EBFn tr\u00FAc c\u1ED5 \u0111i\u1EC3n, \u0111\u00E1 t\u1EF1 nhi\u00EAn v\u00E0 g\u1ED7 t\u1EBFch \u1EA5m \u00E1p t\u1EA1o cho Heritage Garden Residence b\u1EA7u kh\u00F4ng kh\u00ED trang nh\u00E3, k\u00EDn \u0111\u00E1o. T\u1ECDa l\u1EA1c trong khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi ri\u00EAng, dinh th\u1EF1 ba ph\u00F2ng ng\u1EE7 n\u00E0y l\u00E0 n\u01A1i ngh\u1EC9 ng\u01A1i th\u00E2n m\u1EADt cho gia \u0111\u00ECnh v\u00E0 nh\u00F3m b\u1EA1n mu\u1ED1n c\u00F3 s\u1EF1 ri\u00EAng t\u01B0 v\u00E0 th\u1EDDi gian b\u00EAn nhau.`,
    [`Exceptional space and privacy define The Grand Haven Estate, a signature residence of classical tropical architecture, elegant interiors, and expansive private grounds. Four bedrooms, a large swimming pool, and generous living spaces make it the resort's most exclusive home for families and groups.`]:
      `Kh\u00F4ng gian r\u1ED9ng l\u1EDBn v\u00E0 s\u1EF1 ri\u00EAng t\u01B0 tuy\u1EC7t \u0111\u1ED1i l\u00E0m n\u00EAn The Grand Haven Estate, dinh th\u1EF1 \u0111\u1EB7c tr\u01B0ng v\u1EDBi ki\u1EBFn tr\u00FAc nhi\u1EC7t \u0111\u1EDBi c\u1ED5 \u0111i\u1EC3n, n\u1ED9i th\u1EA5t thanh l\u1ECBch v\u00E0 khu\u00F4n vi\u00EAn ri\u00EAng r\u1ED9ng m\u00EAnh m\u00F4ng. B\u1ED1n ph\u00F2ng ng\u1EE7, h\u1ED3 b\u01A1i l\u1EDBn v\u00E0 c\u00E1c kh\u00F4ng gian s\u1ED1ng ph\u00F3ng kho\u00E1ng bi\u1EBFn \u0111\u00E2y th\u00E0nh ng\u00F4i nh\u00E0 \u0111\u1ED9c quy\u1EC1n nh\u1EA5t c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng d\u00E0nh cho gia \u0111\u00ECnh v\u00E0 nh\u00F3m b\u1EA1n.`,
    [`The highest expression of exclusivity at The Grand Haven: an oceanfront residence where timeless royal elegance meets refined tropical architecture. Expansive living areas, five bedrooms, and sweeping ocean views are made for distinguished guests who value privacy, prestige, and personal service.`]:
      `\u0110\u1EC9nh cao c\u1EE7a s\u1EF1 \u0111\u1ED9c quy\u1EC1n t\u1EA1i The Grand Haven: m\u1ED9t dinh th\u1EF1 b\u00EAn b\u1EDD bi\u1EC3n, n\u01A1i n\u00E9t thanh l\u1ECBch ho\u00E0ng gia v\u01B0\u1EE3t th\u1EDDi gian g\u1EB7p ki\u1EBFn tr\u00FAc nhi\u1EC7t \u0111\u1EDBi tinh t\u1EBF. Kh\u00F4ng gian s\u1ED1ng r\u1ED9ng l\u1EDBn, n\u0103m ph\u00F2ng ng\u1EE7 v\u00E0 t\u1EA7m nh\u00ECn bao qu\u00E1t ra \u0111\u1EA1i d\u01B0\u01A1ng d\u00E0nh cho nh\u1EEFng v\u1ECB kh\u00E1ch qu\u00FD tr\u1ECDng s\u1EF1 ri\u00EAng t\u01B0, \u0111\u1EB3ng c\u1EA5p v\u00E0 d\u1ECBch v\u1EE5 c\u00E1 nh\u00E2n.`,
    [`Read more`]: `Xem th\u00EAm`,
    [`Key facts`]: `Th\u00F4ng tin ch\u00EDnh`,
    [`The Grand Haven \u2014 Your Private Sanctuary for Rest and Renewal`]: `The Grand Haven \u2014 Th\u00E1nh \u0111\u1ECBa ri\u00EAng t\u01B0 \u0111\u1EC3 ngh\u1EC9 ng\u01A1i v\u00E0 h\u1ED3i sinh`,
    [`Begin the day with a swim, take herbal tea on the terrace, or spend a quiet afternoon in your own sanctuary. It is a balance of tropical comfort and understated luxury for couples seeking a restorative escape.`]:
      `B\u1EAFt \u0111\u1EA7u ng\u00E0y m\u1EDBi b\u1EB1ng m\u1ED9t v\u00F2ng b\u01A1i, nh\u00E2m nhi tr\u00E0 th\u1EA3o m\u1ED9c tr\u00EAn s\u00E2n hi\u00EAn ho\u1EB7c d\u00E0nh m\u1ED9t bu\u1ED5i chi\u1EC1u y\u00EAn t\u0129nh trong th\u00E1nh \u0111\u1ECBa c\u1EE7a ri\u00EAng b\u1EA1n. \u0110\u00F3 l\u00E0 s\u1EF1 c\u00E2n b\u1EB1ng gi\u1EEFa ti\u1EC7n nghi nhi\u1EC7t \u0111\u1EDBi v\u00E0 sang tr\u1ECDng k\u00EDn \u0111\u00E1o d\u00E0nh cho c\u00E1c c\u1EB7p \u0111\u00F4i t\u00ECm ki\u1EBFm m\u1ED9t chuy\u1EBFn ngh\u1EC9 d\u01B0\u1EE1ng ph\u1EE5c h\u1ED3i.`,
    [`Private swimming pool`]: `H\u1ED3 b\u01A1i ri\u00EAng`,
    [`Private terrace and outdoor lounge`]: `S\u00E2n hi\u00EAn ri\u00EAng v\u00E0 khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi`,
    [`Freestanding soaking bathtub and rain shower`]: `B\u1ED3n ng\u00E2m \u0111\u1EE9ng \u0111\u1ED9c l\u1EADp v\u00E0 v\u00F2i sen m\u01B0a`,
    [`Wellness tea corner`]: `G\u00F3c tr\u00E0 th\u1EA3o m\u1ED9c`,
    [`Enjoy your own swimming pool and outdoor relaxation area.`]: `T\u1EADn h\u01B0\u1EDFng h\u1ED3 b\u01A1i ri\u00EAng v\u00E0 khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi c\u1EE7a b\u1EA1n.`,
    [`Join the scheduled group yoga and mindfulness sessions held at the resort.`]: `Tham gia c\u00E1c bu\u1ED5i yoga v\u00E0 thi\u1EC1n ch\u00E1nh ni\u1EC7m theo nh\u00F3m \u0111\u01B0\u1EE3c t\u1ED5 ch\u1EE9c t\u1EA1i khu ngh\u1EC9 d\u01B0\u1EE1ng theo l\u1ECBch.`,
    [`The Grand Haven \u2014 Where the Ocean Becomes Your Sanctuary`]: `The Grand Haven \u2014 N\u01A1i \u0111\u1EA1i d\u01B0\u01A1ng tr\u1EDF th\u00E0nh th\u00E1nh \u0111\u1ECBa c\u1EE7a b\u1EA1n`,
    [`Watch the ocean from your terrace, gather in the living and dining area, or float in your infinity pool as the sea breeze drifts through. Every space brings the calm of the coast into your stay.`]:
      `Ng\u1EAFm \u0111\u1EA1i d\u01B0\u01A1ng t\u1EEB s\u00E2n hi\u00EAn, qu\u00E2y qu\u1EA7n trong khu ph\u00F2ng kh\u00E1ch v\u00E0 ph\u00F2ng \u0103n, ho\u1EB7c th\u1EA3 m\u00ECnh trong h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c khi gi\u00F3 bi\u1EC3n l\u00F9a qua. M\u1ED7i kh\u00F4ng gian \u0111\u1EC1u mang s\u1EF1 b\u00ECnh y\u00EAn c\u1EE7a b\u1EDD bi\u1EC3n v\u00E0o k\u1EF3 ngh\u1EC9 c\u1EE7a b\u1EA1n.`,
    [`Two bedrooms, master with king-size bed`]: `Hai ph\u00F2ng ng\u1EE7, ph\u00F2ng ch\u00EDnh c\u00F3 gi\u01B0\u1EDDng c\u1EE1 King`,
    [`Private infinity swimming pool`]: `H\u1ED3 b\u01A1i v\u00F4 c\u1EF1c ri\u00EAng`,
    [`Ocean-facing terrace`]: `S\u00E2n hi\u00EAn h\u01B0\u1EDBng bi\u1EC3n`,
    [`Living room and private dining area`]: `Ph\u00F2ng kh\u00E1ch v\u00E0 khu \u0103n u\u1ED1ng ri\u00EAng`,
    [`Two private bathrooms`]: `Hai ph\u00F2ng t\u1EAFm ri\u00EAng`,
    [`Flat-screen TVs`]: `TV m\u00E0n h\u00ECnh ph\u1EB3ng`,
    [`Wardrobes and personal safes`]: `T\u1EE7 qu\u1EA7n \u00E1o v\u00E0 k\u00E9t an to\u00E0n c\u00E1 nh\u00E2n`,
    [`Relax in your private infinity pool with the ocean before you.`]: `Th\u01B0 gi\u00E3n trong h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c ri\u00EAng v\u1EDBi \u0111\u1EA1i d\u01B0\u01A1ng tr\u1EA3i d\u00E0i tr\u01B0\u1EDBc m\u1EAFt.`,
    [`The Grand Haven \u2014 Timeless Grandeur, Surrounded by Nature`]: `The Grand Haven \u2014 V\u1EBB tr\u00E1ng l\u1EC7 v\u01B0\u1EE3t th\u1EDDi gian gi\u1EEFa thi\u00EAn nhi\u00EAn`,
    [`Swim in your private pool, share leisurely meals in the dining area, or unwind in the outdoor lounge among lush greenery. It brings the comfort of a private home together with the hospitality of a luxury resort.`]:
      `B\u01A1i trong h\u1ED3 b\u01A1i ri\u00EAng, c\u00F9ng nhau th\u01B0\u1EDFng th\u1EE9c b\u1EEFa \u0103n thong th\u1EA3 t\u1EA1i khu \u0103n u\u1ED1ng ho\u1EB7c th\u01B0 gi\u00E3n \u1EDF khu ngo\u00E0i tr\u1EDDi gi\u1EEFa m\u00E0u xanh t\u01B0\u01A1i m\u00E1t. N\u01A1i \u0111\u00E2y k\u1EBFt h\u1EE3p s\u1EF1 \u1EA5m c\u00FAng c\u1EE7a m\u1ED9t ng\u00F4i nh\u00E0 ri\u00EAng v\u1EDBi l\u00F2ng hi\u1EBFu kh\u00E1ch c\u1EE7a m\u1ED9t khu ngh\u1EC9 d\u01B0\u1EE1ng sang tr\u1ECDng.`,
    [`Three bedrooms, master with king-size bed`]: `Ba ph\u00F2ng ng\u1EE7, ph\u00F2ng ch\u00EDnh c\u00F3 gi\u01B0\u1EDDng c\u1EE1 King`,
    [`Private swimming pool and tropical garden`]: `H\u1ED3 b\u01A1i ri\u00EAng v\u00E0 v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi`,
    [`Living room, private dining area, and outdoor lounge`]: `Ph\u00F2ng kh\u00E1ch, khu \u0103n u\u1ED1ng ri\u00EAng v\u00E0 khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi`,
    [`Private terrace`]: `S\u00E2n hi\u00EAn ri\u00EAng`,
    [`Three private bathrooms`]: `Ba ph\u00F2ng t\u1EAFm ri\u00EAng`,
    [`Bathtub in selected bathrooms and rain showers`]: `B\u1ED3n t\u1EAFm \u1EDF m\u1ED9t s\u1ED1 ph\u00F2ng t\u1EAFm v\u00E0 v\u00F2i sen m\u01B0a`,
    [`Make the most of your private pool, garden, and outdoor gathering spaces.`]: `T\u1EADn d\u1EE5ng t\u1ED1i \u0111a h\u1ED3 b\u01A1i ri\u00EAng, khu v\u01B0\u1EDDn v\u00E0 c\u00E1c kh\u00F4ng gian sum h\u1ECDp ngo\u00E0i tr\u1EDDi.`,
    [`Enjoy the shared resort facilities and scheduled group wellness activities.`]: `T\u1EADn h\u01B0\u1EDFng c\u00E1c ti\u1EC7n \u00EDch chung c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng v\u00E0 ho\u1EA1t \u0111\u1ED9ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe theo nh\u00F3m theo l\u1ECBch.`,
    [`Concierge assistance is available for restaurant and wellness reservations.`]: `L\u1EC5 t\u00E2n h\u1ED7 tr\u1EE3 \u0111\u1EB7t nh\u00E0 h\u00E0ng v\u00E0 d\u1ECBch v\u1EE5 ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe.`,
    [`The Grand Haven \u2014 An Exceptional Retreat, Entirely Your Own`]: `The Grand Haven \u2014 Ch\u1ED1n ngh\u1EC9 d\u01B0\u1EE1ng \u0111\u1EB7c bi\u1EC7t, ho\u00E0n to\u00E0n c\u1EE7a ri\u00EAng b\u1EA1n`,
    [`Gather in the grand living room, share long meals in the private dining area, or spend an afternoon among the tropical gardens. For a special occasion or simply time together, it offers the freedom of a private residence with personalised resort hospitality.`]:
      `Qu\u00E2y qu\u1EA7n trong ph\u00F2ng kh\u00E1ch l\u1EDBn, c\u00F9ng th\u01B0\u1EDFng th\u1EE9c nh\u1EEFng b\u1EEFa \u0103n d\u00E0i trong khu \u0103n u\u1ED1ng ri\u00EAng ho\u1EB7c d\u00E0nh m\u1ED9t bu\u1ED5i chi\u1EC1u gi\u1EEFa nh\u1EEFng khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi. Cho m\u1ED9t d\u1ECBp \u0111\u1EB7c bi\u1EC7t hay \u0111\u01A1n gi\u1EA3n l\u00E0 th\u1EDDi gian b\u00EAn nhau, n\u01A1i \u0111\u00E2y mang l\u1EA1i s\u1EF1 t\u1EF1 do c\u1EE7a m\u1ED9t dinh th\u1EF1 ri\u00EAng c\u00F9ng l\u00F2ng hi\u1EBFu kh\u00E1ch c\u00E1 nh\u00E2n h\u00F3a c\u1EE7a khu ngh\u1EC9 d\u01B0\u1EE1ng.`,
    [`Four bedrooms, master with king-size bed`]: `B\u1ED1n ph\u00F2ng ng\u1EE7, ph\u00F2ng ch\u00EDnh c\u00F3 gi\u01B0\u1EDDng c\u1EE1 King`,
    [`Large private swimming pool`]: `H\u1ED3 b\u01A1i ri\u00EAng c\u1EE1 l\u1EDBn`,
    [`Expansive tropical gardens`]: `Nh\u1EEFng khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi r\u1ED9ng l\u1EDBn`,
    [`Grand living room and spacious dining area`]: `Ph\u00F2ng kh\u00E1ch l\u1EDBn v\u00E0 khu \u0103n u\u1ED1ng r\u1ED9ng r\u00E3i`,
    [`Outdoor lounge areas and private terraces`]: `Khu th\u01B0 gi\u00E3n ngo\u00E0i tr\u1EDDi v\u00E0 c\u00E1c s\u00E2n hi\u00EAn ri\u00EAng`,
    [`Four private bathrooms`]: `B\u1ED1n ph\u00F2ng t\u1EAFm ri\u00EAng`,
    [`Premium minibar`]: `Minibar cao c\u1EA5p`,
    [`A signature welcome drink, seasonal fresh fruits, and herbal tea await on arrival.`]: `Th\u1EE9c u\u1ED1ng ch\u00E0o \u0111\u00F3n \u0111\u1EB7c tr\u01B0ng, tr\u00E1i c\u00E2y t\u01B0\u01A1i theo m\u00F9a v\u00E0 tr\u00E0 th\u1EA3o m\u1ED9c \u0111\u00E3 s\u1EB5n s\u00E0ng khi b\u1EA1n \u0111\u1EBFn.`,
    [`Enjoy exclusive use of the estate's swimming pool, gardens, and terraces.`]: `\u0110\u1ED9c quy\u1EC1n s\u1EED d\u1EE5ng h\u1ED3 b\u01A1i, khu v\u01B0\u1EDDn v\u00E0 c\u00E1c s\u00E2n hi\u00EAn c\u1EE7a dinh th\u1EF1.`,
    [`Concierge assistance is available for dining, spa, and resort arrangements.`]: `L\u1EC5 t\u00E2n h\u1ED7 tr\u1EE3 \u0111\u1EB7t b\u00E0n \u0103n, spa v\u00E0 c\u00E1c s\u1EAFp x\u1EBFp trong khu ngh\u1EC9 d\u01B0\u1EE1ng.`,
    [`The Grand Haven \u2014 The Ultimate Expression of Royal Luxury`]: `The Grand Haven \u2014 \u0110\u1EC9nh cao c\u1EE7a s\u1EF1 sang tr\u1ECDng ho\u00E0ng gia`,
    [`Spend the day by the private infinity pool, host an elegant dinner in the formal dining room, or retreat to the entertainment room and the dedicated wellness suite. With a butler, a personal concierge, and VIP privileges, every detail is arranged for families, VIP travellers, and life's most memorable occasions.`]:
      `D\u00E0nh c\u1EA3 ng\u00E0y b\u00EAn h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c ri\u00EAng, t\u1ED5 ch\u1EE9c b\u1EEFa t\u1ED1i thanh l\u1ECBch trong ph\u00F2ng \u0103n trang tr\u1ECDng ho\u1EB7c ngh\u1EC9 ng\u01A1i trong ph\u00F2ng gi\u1EA3i tr\u00ED v\u00E0 ph\u00F2ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe ri\u00EAng. V\u1EDBi qu\u1EA3n gia, l\u1EC5 t\u00E2n c\u00E1 nh\u00E2n v\u00E0 \u0111\u1EB7c quy\u1EC1n VIP, m\u1ECDi chi ti\u1EBFt \u0111\u1EC1u \u0111\u01B0\u1EE3c s\u1EAFp \u0111\u1EB7t cho gia \u0111\u00ECnh, kh\u00E1ch VIP v\u00E0 nh\u1EEFng d\u1ECBp \u0111\u00E1ng nh\u1EDB nh\u1EA5t c\u1EE7a cu\u1ED9c \u0111\u1EDDi.`,
    [`Five bedrooms, each with a private bathroom`]: `N\u0103m ph\u00F2ng ng\u1EE7, m\u1ED7i ph\u00F2ng c\u00F3 ph\u00F2ng t\u1EAFm ri\u00EAng`,
    [`Grand living room and formal dining area`]: `Ph\u00F2ng kh\u00E1ch l\u1EDBn v\u00E0 khu \u0103n u\u1ED1ng trang tr\u1ECDng`,
    [`Private entertainment room`]: `Ph\u00F2ng gi\u1EA3i tr\u00ED ri\u00EAng`,
    [`Dedicated wellness suite`]: `Ph\u00F2ng ch\u0103m s\u00F3c s\u1EE9c kh\u1ECFe ri\u00EAng bi\u1EC7t`,
    [`Marble bathrooms with soaking bathtubs`]: `Ph\u00F2ng t\u1EAFm \u1ED1p \u0111\u00E1 c\u1EA9m th\u1EA1ch v\u1EDBi b\u1ED3n ng\u00E2m`,
    [`Ocean-facing terraces and expansive tropical gardens`]: `S\u00E2n hi\u00EAn h\u01B0\u1EDBng bi\u1EC3n v\u00E0 nh\u1EEFng khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi r\u1ED9ng l\u1EDBn`,
    [`Personal wardrobes and safes`]: `T\u1EE7 qu\u1EA7n \u00E1o v\u00E0 k\u00E9t an to\u00E0n ri\u00EAng`,
    [`A signature welcome experience with seasonal fresh fruits and premium amenities.`]: `Tr\u1EA3i nghi\u1EC7m ch\u00E0o \u0111\u00F3n \u0111\u1EB7c tr\u01B0ng c\u00F9ng tr\u00E1i c\u00E2y t\u01B0\u01A1i theo m\u00F9a v\u00E0 ti\u1EC7n nghi cao c\u1EA5p.`,
    [`Exclusive VIP lounge access during your stay.`]: `S\u1EED d\u1EE5ng ph\u00F2ng ch\u1EDD VIP \u0111\u1ED9c quy\u1EC1n trong su\u1ED1t k\u1EF3 l\u01B0u tr\u00FA.`,
    [`Private airport transfers, subject to advance arrangement.`]: `\u0110\u01B0a \u0111\u00F3n s\u00E2n bay ri\u00EAng, c\u1EA7n s\u1EAFp x\u1EBFp tr\u01B0\u1EDBc.`,
    [`One signature spa treatment per guest per stay, for up to ten guests, subject to reservation and availability.`]: `M\u1ED9t li\u1EC7u tr\u00ECnh spa \u0111\u1EB7c tr\u01B0ng cho m\u1ED7i kh\u00E1ch trong m\u1ED7i k\u1EF3 l\u01B0u tr\u00FA, t\u1ED1i \u0111a m\u01B0\u1EDDi kh\u00E1ch, t\u00F9y theo \u0111\u1EB7t ch\u1ED7 v\u00E0 t\u00ECnh tr\u1EA1ng s\u1EB5n c\u00F3.`,
    [`Dedicated butler service and personalised concierge assistance throughout your stay.`]: `D\u1ECBch v\u1EE5 qu\u1EA3n gia ri\u00EAng v\u00E0 h\u1ED7 tr\u1EE3 l\u1EC5 t\u00E2n c\u00E1 nh\u00E2n h\u00F3a trong su\u1ED1t k\u1EF3 l\u01B0u tr\u00FA.`,
    [`Private use of the infinity pool, tropical gardens, and ocean-facing terraces.`]: `S\u1EED d\u1EE5ng ri\u00EAng h\u1ED3 b\u01A1i v\u00F4 c\u1EF1c, khu v\u01B0\u1EDDn nhi\u1EC7t \u0111\u1EDBi v\u00E0 c\u00E1c s\u00E2n hi\u00EAn h\u01B0\u1EDBng bi\u1EC3n.`
  },

  patterns: [
    // Chip th\u00F4ng tin tr\u00EAn th\u1EBB villa (trang ch\u1EE7 + danh s\u00E1ch)
    [/^(\d+) guests? \u00B7 (\d+) m\u00B2 \u00B7 (\d+) ?bedrooms?$/, '$1 kh\u00E1ch \u00B7 $2 m\u00B2 \u00B7 $3 ph\u00F2ng ng\u1EE7'],
    [/^(\d+) ?bedrooms?$/i, '$1 ph\u00F2ng ng\u1EE7'],
    [/^Max (\d+) ?guests?$/, 'T\u1ED1i \u0111a $1 kh\u00E1ch'],
    [/^(\d+) KING BEDS?$/, '$1 GI\u01AF\u1EDCNG KING'],
    [/^(\d+) King Beds?$/, '$1 gi\u01B0\u1EDDng King'],
    [/^(\d+) GUESTS?$/, '$1 KH\u00C1CH'],
    [/^(\d+) BEDROOMS? \u00B7 (\d+) PRIVATE BATHROOMS?$/, '$1 PH\u00D2NG NG\u1EE6 \u00B7 $2 PH\u00D2NG T\u1EAEM RI\u00CANG'],
    [/^(.+) photographs$/, '\u1EA2nh $1'],
    [/^(\d+) adults?$/, '$1 ng\u01B0\u1EDDi l\u1EDBn']
  ]
});
