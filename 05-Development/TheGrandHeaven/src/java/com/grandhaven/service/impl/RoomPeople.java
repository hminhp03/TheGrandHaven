package com.grandhaven.service.impl;

import com.grandhaven.spa.support.RecipientKey;
import com.grandhaven.spa.support.dao.DeclaredGuest;
import com.grandhaven.spa.support.dao.RoomBookingDao;
import com.grandhaven.spa.support.dao.StayMember;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Những người đang Ở trong một phòng (room_booking) = những người dùng được liệu trình. Dùng chung cho phía khách
 * (UC11, {@link SpaSessionServiceImpl}) và phía lễ tân (UC15, {@link ReceptionSpaServiceImpl}) để hai bên luôn cùng
 * một danh sách.
 *
 * <p>Nguồn chính là bản khai lưu trú (check-in chỉ xong khi khai đủ {@code guest_count} người). Tài khoản trùng tên
 * với một người đã khai được dùng thay bản khai (đăng nhập được, có hồ sơ sức khoẻ). Thành viên đã gắn phòng luôn có
 * mặt. Người đặt phòng CHỈ có mặt khi có trong bản khai — người đặt hộ mà không ở lại thì không phải người dùng liệu
 * trình (ADR-M3-007). Phòng chưa có bản khai nào (dữ liệu cũ) thì dùng các tài khoản của phòng.
 *
 * <p>Chỉ một tên khai <b>duy nhất</b> mới được ghép với tài khoản (GAP-M3-15): nếu từ hai người trong bản khai trở lên
 * cùng tên (sau {@link PersonNames#key}) thì đó là những người khác nhau (giấy tờ khác nhau) và không ai được ghép —
 * tất cả hiện riêng theo bản khai, người đặt phòng trùng tên đó không được coi là đang ở phòng. Nhờ vậy dữ liệu (hồ sơ
 * sức khoẻ, buổi spa) của hai người trùng tên không bị dồn vào một tài khoản.
 *
 * <p>Layer: Service (helper) · Module: 3 · UC: UC11, UC15 · BR: ADR-M3-007
 *
 * @author Võ Quang Trường
 */
final class RoomPeople {

    /**
     * Một người dùng được liệu trình: tài khoản ({@code key} dương = guest_profile_id) hoặc khách chỉ có tên trong
     * bản khai lưu trú ({@code key} âm, xem {@link RecipientKey}).
     */
    record Person(int key, String name, boolean booker) {
        boolean account() {
            return key > 0;
        }
    }

    private RoomPeople() {
    }

    static List<Person> of(RoomBookingDao roomBookingDao, int roomBookingId) throws SQLException {
        List<DeclaredGuest> declared = roomBookingDao.findDeclaredGuests(roomBookingId);
        // Số người khai mang mỗi tên: chỉ tên khai đúng một lần mới ghép được với tài khoản (GAP-M3-15)
        Map<String, Integer> declaredNameCount = new HashMap<>();
        for (DeclaredGuest guest : declared) {
            declaredNameCount.merge(PersonNames.key(guest.guestName()), 1, Integer::sum);
        }
        List<Person> people = new ArrayList<>();
        Set<Integer> seen = new LinkedHashSet<>();
        Set<String> accountNames = new LinkedHashSet<>();
        for (StayMember member : roomBookingDao.findMembers(roomBookingId)) {
            String nameKey = PersonNames.key(member.fullName());
            boolean resident = declared.isEmpty() || !member.booker() || declaredOnce(declaredNameCount, nameKey);
            if (resident && seen.add(member.guestProfileId())) {
                people.add(new Person(RecipientKey.ofProfile(member.guestProfileId()), member.fullName(),
                        member.booker()));
                accountNames.add(nameKey);
            }
        }
        for (DeclaredGuest guest : declared) {
            String nameKey = PersonNames.key(guest.guestName());
            if (declaredOnce(declaredNameCount, nameKey) && accountNames.contains(nameKey)) {
                continue;
            }
            people.add(new Person(RecipientKey.ofDeclaration(guest.declarationId()), guest.guestName(), false));
        }
        return people;
    }

    /** Tên (khoá {@link PersonNames#key}) có đúng một người khai trong phòng không — điều kiện để ghép với tài khoản. */
    private static boolean declaredOnce(Map<String, Integer> declaredNameCount, String nameKey) {
        return !nameKey.isEmpty() && declaredNameCount.getOrDefault(nameKey, 0) == 1;
    }

    /** {@code key} (xem {@link RecipientKey}) có phải một người đang ở phòng không. */
    static boolean contains(List<Person> people, int key) {
        for (Person person : people) {
            if (person.key() == key) {
                return true;
            }
        }
        return false;
    }
}
