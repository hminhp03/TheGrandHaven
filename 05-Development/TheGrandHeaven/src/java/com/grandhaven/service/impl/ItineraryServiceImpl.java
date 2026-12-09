package com.grandhaven.service.impl;

import com.grandhaven.dao.GuestProfileDao;
import com.grandhaven.dao.ItineraryDao;
import com.grandhaven.dao.impl.GuestProfileDaoImpl;
import com.grandhaven.dao.impl.ItineraryDaoImpl;
import com.grandhaven.dto.response.ItineraryDayDto;
import com.grandhaven.dto.response.ItineraryItemDto;
import com.grandhaven.dto.response.ItineraryResponse;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.dto.response.SpaSessionResponse;
import com.grandhaven.service.ItineraryService;
import com.grandhaven.service.SpaSessionService;
import com.grandhaven.service.StayService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tổng hợp lịch trình một kỳ lưu trú gồm các buổi spa (Module 3), bữa ăn (Module 4) và thời điểm nhận/trả phòng.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC10
 * <p>BR: Không có
 *
 * @author TheGrandHaven Team
 */
public class ItineraryServiceImpl implements ItineraryService {
    private static final String ARRIVAL = "ARRIVAL";
    private static final String CHECK_OUT = "CHECK_OUT";

    private final StayService stayService;
    private final ItineraryDao itineraryDao;
    private final SpaSessionService spaSessionService;
    private final GuestProfileDao guestProfileDao;

    /** Khi không có Service của Module 3, phần spa dùng các dòng chỉ đọc mà ItineraryDao cung cấp. */
    public ItineraryServiceImpl() {
        this(null);
    }

    /** @param spaSessionService Service Module 3 cung cấp các buổi spa cùng quyền đổi/hủy của khách */
    public ItineraryServiceImpl(SpaSessionService spaSessionService) {
        this(new StayServiceImpl(), new ItineraryDaoImpl(), spaSessionService, new GuestProfileDaoImpl());
    }

    /** Constructor hỗ trợ tiêm dependency giả khi kiểm thử; ứng dụng dùng các constructor công khai. */
    ItineraryServiceImpl(StayService stayService, ItineraryDao itineraryDao, SpaSessionService spaSessionService,
            GuestProfileDao guestProfileDao) {
        this.stayService = stayService;
        this.itineraryDao = itineraryDao;
        this.spaSessionService = spaSessionService;
        this.guestProfileDao = guestProfileDao;
    }

    @Override
    public ItineraryResponse getItinerary(int accountId) throws SQLException {
        return getItinerary(accountId, null);
    }

    @Override
    public ItineraryResponse getItinerary(int accountId, Integer bookingId) throws SQLException {
        // Lấy các booking thuộc tài khoản, chọn kỳ lưu trú hợp lệ rồi gộp dịch vụ theo ngày và giờ.
        ItineraryResponse response = new ItineraryResponse();
        // StayService đã giới hạn booking theo account; chỉ kỳ đang ở hoặc sắp đến mới xuất hiện trong choices.
        List<MyBookingCardDto> choices = selectableStays(stayService.getMyBookings(accountId));
        response.setChoices(choices);
        MyBookingCardDto booking = selectBooking(choices, bookingId);
        if (booking == null) return response;
        response.setBooking(booking);
        // room_booking_id chỉ có sau khi booking có suất ở; dùng khóa này để liên kết lịch phòng/villa đang nhận.
        response.setRoomBookingId(itineraryDao.findCheckedInRoomBookingId(booking.getBookingId()));
        // Lịch gom theo LocalDate: dịch vụ spa, bữa ăn từ DB và mốc nhận/trả phòng do hệ thống dựng.
        Map<LocalDate, List<ItineraryItemDto>> schedule = new TreeMap<>();
        addSpa(schedule, accountId, booking);
        merge(schedule, itineraryDao.findMeals(booking.getBookingId()));
        addStayMoments(schedule, booking);
        LocalDate day = booking.getCheckIn();
        while (day != null && booking.getCheckOut() != null && day.isBefore(booking.getCheckOut())) {
            // Tạo một ngày cho mỗi đêm lưu trú; checkout là mốc kết thúc nên không tạo thành ngày lưu trú mới.
            ItineraryDayDto itineraryDay = new ItineraryDayDto();
            itineraryDay.setDate(day);
            itineraryDay.setArrival(day.equals(booking.getCheckIn()));
            itineraryDay.setTheme(itineraryDay.isArrival() ? "Day of Arrival" : "A day to restore and explore");
            List<ItineraryItemDto> items = schedule.getOrDefault(day, new ArrayList<>());
            items.sort(Comparator.comparing(ItineraryItemDto::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
            itineraryDay.setItems(items);
            response.getDays().add(itineraryDay);
            day = day.plusDays(1);
        }
        return response;
    }

    @Override
    public Integer bookingOfStay(int roomBookingId) throws SQLException {
        return itineraryDao.findBookingIdByRoomBooking(roomBookingId);
    }

    /** Chỉ chọn kỳ đang lưu trú hoặc sắp đến; các kỳ đang diễn ra được xếp trước kỳ đến gần nhất. */
    private List<MyBookingCardDto> selectableStays(MyBookingsResponse bookings) {
        List<MyBookingCardDto> stays = new ArrayList<>(bookings.getActive());
        stays.addAll(bookings.getUpcoming());
        return stays;
    }

    /** Dùng booking được yêu cầu nếu thuộc danh sách của khách; nếu không thì chọn kỳ đầu tiên hợp lệ. */
    private MyBookingCardDto selectBooking(List<MyBookingCardDto> choices, Integer bookingId) {
        if (bookingId != null) {
            for (MyBookingCardDto choice : choices) {
                if (choice.getBookingId() == bookingId) return choice;
            }
        }
        return choices.isEmpty() ? null : choices.get(0);
    }

    /** Lấy buổi spa theo quyền của khách từ Module 3; nếu Service chưa được cung cấp thì dùng bản ghi chỉ đọc. */
    private void addSpa(Map<LocalDate, List<ItineraryItemDto>> schedule, int accountId, MyBookingCardDto booking)
            throws SQLException {
        if (spaSessionService == null) {
            // Chế độ fallback chỉ đọc dữ liệu spa theo booking_id từ DAO, dùng khi chưa kết nối Service Module 3.
            merge(schedule, itineraryDao.findSpaSessions(booking.getBookingId()));
            return;
        }
        // Quyền đọc spa xác định bằng guest_profile_id và booking_id trước khi đưa buổi hẹn vào lịch.
        Integer guestProfileId = guestProfileDao.findIdByAccountId(accountId);
        if (guestProfileId == null) return;
        for (SpaSessionResponse session : spaSessionService.getStaySessions(guestProfileId, booking.getBookingId())) {
            ItineraryItemDto item = new ItineraryItemDto(session.getStartTime().toLocalTime(), "SPA",
                    session.getServiceName(), session.getStatus());
            item.setSpaSession(session);
            schedule.computeIfAbsent(session.getStartTime().toLocalDate(), ignored -> new ArrayList<>()).add(item);
        }
    }

    private void merge(Map<LocalDate, List<ItineraryItemDto>> target, Map<LocalDate, List<ItineraryItemDto>> source) {
        for (Map.Entry<LocalDate, List<ItineraryItemDto>> entry : source.entrySet())
            target.computeIfAbsent(entry.getKey(), ignored -> new ArrayList<>()).addAll(entry.getValue());
    }

    private void addStayMoments(Map<LocalDate, List<ItineraryItemDto>> schedule, MyBookingCardDto booking) {
        // Mốc check-in/check-out lấy từ booking.check_in_date/check_out_date, không phải bản ghi dịch vụ phát sinh.
        schedule.computeIfAbsent(booking.getCheckIn(), ignored -> new ArrayList<>())
                .add(stayMoment(LocalTime.of(15, 0), ARRIVAL, "Arrival & check-in", "Welcome pavilion host greeting and villa settling."));
        if (booking.getCheckOut() != null)
            schedule.computeIfAbsent(booking.getCheckOut(), ignored -> new ArrayList<>())
                    .add(stayMoment(LocalTime.of(12, 0), CHECK_OUT, "Check-out", "A warm farewell from The Grand Haven."));
    }

    private ItineraryItemDto stayMoment(LocalTime time, String code, String title, String detail) {
        ItineraryItemDto item = new ItineraryItemDto(time, "STAY", title, detail);
        item.setCode(code);
        return item;
    }
}
