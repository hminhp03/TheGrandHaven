package com.grandhaven.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.grandhaven.dao.ItineraryDao;
import com.grandhaven.dto.response.ItineraryDayDto;
import com.grandhaven.dto.response.ItineraryItemDto;
import com.grandhaven.dto.response.ItineraryResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.service.StayService;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** UC10 — chọn gói (booking) để xem lịch trình: {@link ItineraryServiceImpl}. */
class ItineraryServiceImplTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 10);

    private static MyBookingCardDto stay(int id, String villa, LocalDate in, LocalDate out) {
        MyBookingCardDto card = new MyBookingCardDto();
        card.setBookingId(id);
        card.setBookingCode("GH-00000" + id);
        card.setPackageName("Package " + id);
        card.setVillaNumber(villa);
        card.setCheckIn(in);
        card.setCheckOut(out);
        return card;
    }

    /** Tài khoản có 1 gói đang ở (id 1) và 2 gói sắp tới (id 3 và 2, cố ý để sai thứ tự). */
    private static ItineraryServiceImpl service(List<Integer> askedBookingIds) {
        MyBookingsResponse bookings = new MyBookingsResponse();
        bookings.getActive().add(stay(1, "V1", TODAY.minusDays(1), TODAY.plusDays(2)));
        bookings.getUpcoming().add(stay(2, null, TODAY.plusDays(10), TODAY.plusDays(12)));
        bookings.getUpcoming().add(stay(3, "V3", TODAY.plusDays(20), TODAY.plusDays(21)));
        bookings.getPending().add(stay(4, null, TODAY.plusDays(30), TODAY.plusDays(31)));
        bookings.getPast().add(stay(5, "V5", TODAY.minusDays(40), TODAY.minusDays(38)));
        StayService stayService = (StayService) Proxy.newProxyInstance(StayService.class.getClassLoader(),
                new Class<?>[] {StayService.class}, (proxy, method, args) -> bookings);
        ItineraryDao dao = (ItineraryDao) Proxy.newProxyInstance(ItineraryDao.class.getClassLoader(),
                new Class<?>[] {ItineraryDao.class}, (proxy, method, args) -> {
                    if (method.getName().equals("findCheckedInRoomBookingId")
                            || method.getName().equals("findBookingIdByRoomBooking")) {
                        return null;
                    }
                    int bookingId = (Integer) args[0];
                    askedBookingIds.add(bookingId);
                    Map<LocalDate, List<ItineraryItemDto>> byDay = new TreeMap<>();
                    // mỗi gói có đúng 1 buổi spa, tên mang mã gói để kiểm tra dữ liệu không lẫn
                    if (method.getName().equals("findSpaSessions")) {
                        List<ItineraryItemDto> items = new ArrayList<>();
                        items.add(new ItineraryItemDto(LocalTime.of(10, 0), "SPA", "Spa of " + bookingId, "Scheduled"));
                        byDay.put(TODAY.plusDays(bookingId == 1 ? 0 : bookingId == 2 ? 10 : 20), items);
                    }
                    return byDay;
                });
        return new ItineraryServiceImpl(stayService, dao, null, null);
    }

    private static ItineraryResponse get(Integer bookingId, List<Integer> asked) throws Exception {
        return service(asked).getItinerary(7, bookingId);
    }

    @Test
    @DisplayName("UC10 Không chọn gói → như cũ: gói đang ở; danh sách chọn = đang ở rồi sắp tới")
    void defaultIsStayingBooking() throws Exception {
        List<Integer> asked = new ArrayList<>();
        ItineraryResponse r = get(null, asked);
        assertEquals(1, r.getBooking().getBookingId());
        assertEquals(List.of(1, 2, 3), r.getChoices().stream().map(MyBookingCardDto::getBookingId).toList());
        assertEquals(List.of(1, 1), asked, "chỉ đọc spa + bữa ăn của gói 1");
    }

    @Test
    @DisplayName("UC10 Chọn một gói sắp tới → lịch trình đúng gói đó, không lẫn buổi spa gói khác")
    void chosenBookingShowsOnlyItsOwnSchedule() throws Exception {
        List<Integer> asked = new ArrayList<>();
        ItineraryResponse r = get(3, asked);
        assertEquals(3, r.getBooking().getBookingId());
        assertEquals(List.of(3, 3), asked);
        assertEquals(1, r.getDays().size());
        ItineraryDayDto day = r.getDays().get(0);
        assertEquals(TODAY.plusDays(20), day.getDate());
        assertTrue(day.getItems().stream().anyMatch(i -> "Spa of 3".equals(i.getTitle())));
        assertTrue(r.getDays().stream().flatMap(d -> d.getItems().stream())
                .noneMatch(i -> "Spa of 1".equals(i.getTitle()) || "Spa of 2".equals(i.getTitle())));
    }

    @Test
    @DisplayName("UC10 bookingId không thuộc tài khoản / chưa thanh toán / đã qua → về gói mặc định")
    void foreignOrIneligibleBookingFallsBack() throws Exception {
        for (int id : new int[] {99, 4, 5, 0, -1}) {
            List<Integer> asked = new ArrayList<>();
            ItineraryResponse r = get(id, asked);
            assertEquals(1, r.getBooking().getBookingId(), "bookingId=" + id);
            assertEquals(List.of(1, 1), asked, "bookingId=" + id + ": không đọc dữ liệu của gói lạ");
        }
    }

    @Test
    @DisplayName("UC10 Không có gói đang ở hay sắp tới → trống, không lỗi")
    void noStays() throws Exception {
        StayService empty = (StayService) Proxy.newProxyInstance(StayService.class.getClassLoader(),
                new Class<?>[] {StayService.class}, (proxy, method, args) -> new MyBookingsResponse());
        ItineraryServiceImpl svc = new ItineraryServiceImpl(empty, null, null, null);
        ItineraryResponse r = svc.getItinerary(7, 3);
        assertNull(r.getBooking());
        assertTrue(r.getChoices().isEmpty());
        assertTrue(r.getDays().isEmpty());
        assertNull(svc.getItinerary(7).getBooking());
    }
}
