package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.spa.support.dao.DeclaredGuest;
import com.grandhaven.spa.support.dao.RoomBookingDao;
import com.grandhaven.spa.support.dao.StayMember;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * {@link RoomPeople}: who is staying in a room, and when a declared guest is matched to an account (GAP-M3-15).
 *
 * <p>Layer: Test · Module: 3 · UC: UC11, UC15 · BR: ADR-M3-007
 */
class RoomPeopleTest {

    private static final int ROOM = 7;

    /** A room booking with these accounts and these declared guests (only the two methods RoomPeople reads). */
    private static RoomBookingDao room(List<StayMember> members, List<DeclaredGuest> declared) {
        return (RoomBookingDao) Proxy.newProxyInstance(RoomPeopleTest.class.getClassLoader(),
                new Class<?>[] {RoomBookingDao.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "findMembers":
                            return members;
                        case "findDeclaredGuests":
                            return declared;
                        default:
                            throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    private static List<Integer> keys(List<RoomPeople.Person> people) {
        return people.stream().map(RoomPeople.Person::key).collect(Collectors.toList());
    }

    @Test
    @DisplayName("Người đặt khai đúng một lần → dùng tài khoản, dòng khai trùng tên không lặp (hành vi cũ giữ nguyên)")
    void bookerDeclaredOnceIsTheAccount() throws Exception {
        List<RoomPeople.Person> people = RoomPeople.of(room(
                List.of(new StayMember(1001, 1, "Truong Vo", true)),
                List.of(new DeclaredGuest(501, "Mr Võ Trương"), new DeclaredGuest(502, "Peter Parker"))), ROOM);
        assertEquals(List.of(1001, -502), keys(people));
    }

    @Test
    @DisplayName("Hai người khai trùng tên người đặt → không ghép ai: cả hai hiện riêng, người đặt không được coi là đang ở")
    void twoDeclaredWithBookerNameAreNotMerged() throws Exception {
        List<RoomPeople.Person> people = RoomPeople.of(room(
                List.of(new StayMember(1001, 1, "Truong Vo", true)),
                List.of(new DeclaredGuest(501, "Truong Vo"), new DeclaredGuest(502, "Võ Trương"))), ROOM);
        assertEquals(List.of(-501, -502), keys(people));
        assertTrue(people.stream().noneMatch(RoomPeople.Person::account));
    }

    @Test
    @DisplayName("Người đặt không có trong bản khai → không là người ở phòng (hành vi cũ giữ nguyên)")
    void bookerNotDeclaredIsNotResident() throws Exception {
        List<RoomPeople.Person> people = RoomPeople.of(room(
                List.of(new StayMember(1001, 1, "Truong Vo", true)),
                List.of(new DeclaredGuest(501, "Guest One"))), ROOM);
        assertEquals(List.of(-501), keys(people));
    }

    @Test
    @DisplayName("Thành viên đã gắn phòng luôn có mặt; tên của họ khai hai lần → hai dòng khai vẫn hiện riêng")
    void memberWithNameDeclaredTwiceKeepsBothDeclarations() throws Exception {
        List<RoomPeople.Person> people = RoomPeople.of(room(
                List.of(new StayMember(1001, 1, "Peter Booker", true), new StayMember(1002, 2, "An Nguyen", false)),
                List.of(new DeclaredGuest(501, "Peter Booker"), new DeclaredGuest(502, "An Nguyen"),
                        new DeclaredGuest(503, "Nguyen An"))), ROOM);
        assertEquals(List.of(1001, 1002, -502, -503), keys(people));
    }

    @Test
    @DisplayName("Hai khách khai trùng tên nhau, không trùng tài khoản nào → hai lựa chọn riêng (hành vi cũ giữ nguyên)")
    void twoDeclaredGuestsWithSameNameStaySeparate() throws Exception {
        List<RoomPeople.Person> people = RoomPeople.of(room(
                List.of(new StayMember(1001, 1, "Peter Booker", true)),
                List.of(new DeclaredGuest(501, "Peter Booker"), new DeclaredGuest(502, "Lan Tran"),
                        new DeclaredGuest(503, "Tran Lan"))), ROOM);
        assertEquals(List.of(1001, -502, -503), keys(people));
    }

    @Test
    @DisplayName("Phòng chưa có bản khai (dữ liệu cũ) → dùng các tài khoản của phòng (hành vi cũ giữ nguyên)")
    void noDeclarationsUsesAccounts() throws Exception {
        List<RoomPeople.Person> people = RoomPeople.of(room(
                List.of(new StayMember(1001, 1, "Truong Vo", true), new StayMember(1002, 2, "An Nguyen", false)),
                List.of()), ROOM);
        assertEquals(List.of(1001, 1002), keys(people));
    }
}
