package com.grandhaven.service.impl;

import com.grandhaven.constant.ArrivalReadiness;
import com.grandhaven.dao.BookingDao;
import com.grandhaven.dao.VillaDao;
import com.grandhaven.dao.impl.BookingDaoImpl;
import com.grandhaven.dao.impl.VillaDaoImpl;
import com.grandhaven.dto.response.ArrivalRowResponse;
import com.grandhaven.dto.response.CalendarDayResponse;
import com.grandhaven.dto.response.CalendarEventResponse;
import com.grandhaven.dto.response.DashboardAlertResponse;
import com.grandhaven.dto.response.ReceptionCalendarResponse;
import com.grandhaven.dto.response.ReceptionDashboardResponse;
import com.grandhaven.dto.response.VillaTileResponse;
import com.grandhaven.service.CheckInService;
import com.grandhaven.service.ReceptionDashboardService;
import com.grandhaven.service.VillaLifecycleService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Tổng hợp dashboard lễ tân từ danh sách khách đến/đi, tình trạng villa và các khoản còn phải thu.
 *
 * <p>Layer: Service
 * <p>Module: 2 — Gói nghỉ dưỡng và đặt chỗ lưu trú
 * <p>UC: UC08, UC09
 * <p>BR: BR-03, BR-09, BR-11
 *
 * @author Phan Hải Minh
 */
public class ReceptionDashboardServiceImpl implements ReceptionDashboardService {

    private final CheckInService checkInService = new CheckInServiceImpl();
    private final VillaLifecycleService lifecycleService = new VillaLifecycleServiceImpl();
    private final VillaDao villaDao = new VillaDaoImpl();
    private final BookingDao bookingDao = new BookingDaoImpl();

    @Override
    public ReceptionDashboardResponse getDashboard(LocalDate date) throws SQLException {
        lifecycleService.runIfDue(); // Data BR #15/#16: the villa counts below follow today's arrivals
        List<ArrivalRowResponse> arrivals = checkInService.getArrivals(date);
        List<ArrivalRowResponse> departures = checkInService.getDepartures(date);

        ReceptionDashboardResponse dashboard = new ReceptionDashboardResponse();
        dashboard.setDate(date);
        dashboard.setArrivals(arrivals);
        dashboard.setArrivalCount(arrivals.size());
        dashboard.setDepartureCount(departures.size());

        int ready = 0;
        int waiting = 0;
        for (ArrivalRowResponse row : arrivals) {
            if (row.getReadiness() == ArrivalReadiness.READY) {
                ready++;
            }
            if (row.isWaitlisted()) {
                waiting++;
            }
        }
        dashboard.setReadyCount(ready);
        dashboard.setWaitlistCount(waiting);

        // Tổng hợp số dư cần thu từ khách đến nhận phòng và khách trả phòng; tránh đếm hai lần cùng một booking.
        Set<Integer> seen = new LinkedHashSet<>();
        BigDecimal total = BigDecimal.ZERO;
        List<ArrivalRowResponse> owing = new ArrayList<>();
        for (List<ArrivalRowResponse> group : List.of(arrivals, departures)) {
            for (ArrivalRowResponse row : group) {
                boolean collectable = row.isDepositReceived() && row.getBalanceDue().signum() > 0;
                if (collectable && seen.add(row.getBookingId())) {
                    owing.add(row);
                    total = total.add(row.getBalanceDue());
                }
            }
        }
        dashboard.setBalances(owing);
        dashboard.setBalanceCount(owing.size());
        dashboard.setBalanceAmount(total);

        int[] occupancy = villaDao.countOccupancy();
        dashboard.setTotalVillas(occupancy[0]);
        dashboard.setOccupiedVillas(occupancy[1]);

        // Đếm villa còn trống, bẩn hoặc đang bị khóa để hỗ trợ điều phối vận hành trong ngày.
        int free = 0;
        int dirty = 0;
        int outOfService = 0;
        for (Map.Entry<String, Integer> entry : villaDao.countStatusMatrix().entrySet()) {
            String[] key = entry.getKey().split("\\|");
            boolean locked = key[0].equals("Out of Order") || key[0].equals("Out of Service");
            if (locked) {
                outOfService += entry.getValue();
            } else if (key[1].equals("Dirty")) {
                dirty += entry.getValue();
            } else if (key[0].equals("Vacant") || key[0].equals("Expected Arrival")) {
                free += entry.getValue();
            }
        }
        dashboard.setFreeVillas(free);
        dashboard.setDirtyVillas(dirty);
        dashboard.setOutOfServiceVillas(outOfService);
        dashboard.setPendingBookings(bookingDao.countPendingHeld(BookingServiceImpl.PAYMENT_HOLD_MINUTES));
        int waitingArrivals = 0;
        for (ArrivalRowResponse row : arrivals) {
            if ("Confirmed".equals(row.getStatus())) {
                waitingArrivals++;
            }
        }
        dashboard.setWaitingArrivals(waitingArrivals);

        // Dựng góc nhìn bảy ngày kế tiếp và tính số khách đang ở trong resort theo từng ngày.
        LocalDate lastNight = date.plusDays(6);
        List<ArrivalRowResponse> upcoming = checkInService.getStays(date, lastNight);
        int guestsInHouse = 0;
        for (ArrivalRowResponse stay : upcoming) {
            if ("Checked-In".equals(stay.getStatus()) && !stay.getCheckIn().isAfter(date)
                    && stay.getCheckOut().isAfter(date)) {
                guestsInHouse += stay.getGuestCount();
            }
        }
        dashboard.setInHouseGuests(guestsInHouse);
        for (LocalDate day = date; !day.isAfter(lastNight); day = day.plusDays(1)) {
            dashboard.getOutlook().add(buildDay(day, upcoming, occupancy[0], date, null, true));
        }

        List<DashboardAlertResponse> alerts = buildAlerts(arrivals);
        dashboard.setAlerts(alerts);
        for (DashboardAlertResponse alert : alerts) {
            if (!DashboardAlertResponse.READY.equals(alert.getPriority())) {
                dashboard.setAttentionCount(dashboard.getAttentionCount() + 1);
            }
            if (DashboardAlertResponse.URGENT.equals(alert.getPriority())) {
                dashboard.setUrgentCount(dashboard.getUrgentCount() + 1);
            }
        }
        return dashboard;
    }

    private List<DashboardAlertResponse> buildAlerts(List<ArrivalRowResponse> arrivals) throws SQLException {
        List<DashboardAlertResponse> urgent = new ArrayList<>();
        List<DashboardAlertResponse> attention = new ArrayList<>();
        List<DashboardAlertResponse> ready = new ArrayList<>();

        // BR-11 / EF08-1: cảnh báo khi số khách đến vượt số villa sạch đủ điều kiện bàn giao.
        Map<Integer, Integer> waitingByCategory = new LinkedHashMap<>();
        Map<Integer, String> categoryNames = new LinkedHashMap<>();
        for (ArrivalRowResponse row : arrivals) {
            if ("Confirmed".equals(row.getStatus())) {
                waitingByCategory.merge(row.getVillaCategoryId(), 1, Integer::sum);
                categoryNames.put(row.getVillaCategoryId(), row.getCategoryName());
            }
        }
        Map<Integer, Integer> eligible = villaDao.countEligibleByCategory();
        for (Map.Entry<Integer, Integer> entry : waitingByCategory.entrySet()) {
            int free = eligible.getOrDefault(entry.getKey(), 0);
            String name = categoryNames.get(entry.getKey());
            if (free < entry.getValue()) {
                urgent.add(new DashboardAlertResponse(name + " · short of clean villas",
                        entry.getValue() + " arrival(s) today, " + free + " clean villa(s) ready.",
                        DashboardAlertResponse.URGENT, 0));
            } else {
                ready.add(new DashboardAlertResponse(name + " · ready for assignment",
                        free + " clean villa(s) for " + entry.getValue() + " arrival(s) today.",
                        DashboardAlertResponse.READY, 0));
            }
        }

        // Phân loại cảnh báo villa không thể bàn giao: đang bảo trì, vừa trả phòng hoặc còn bẩn.
        for (VillaTileResponse villa : villaDao.findAttentionVillas()) {
            String title = villa.getVillaNumber() + " · " + villa.getCategoryName();
            String fd = villa.getFrontDeskStatus();
            if ("Out of Order".equals(fd) || "Out of Service".equals(fd)) {
                urgent.add(new DashboardAlertResponse(title, fd + " — " + (villa.getIssue() != null
                        ? villa.getIssue() : "maintenance hold") + ".", DashboardAlertResponse.URGENT,
                        villa.getVillaId()));
            } else if ("Departure".equals(fd)) {
                attention.add(new DashboardAlertResponse(title, "Departure"
                        + (villa.getOccupantName() != null ? " of " + villa.getOccupantName() : "")
                        + " — priority clean after check-out.", DashboardAlertResponse.ATTENTION, villa.getVillaId()));
            } else {
                attention.add(new DashboardAlertResponse(title, fd + " but dirty — cleaning required before assignment.",
                        DashboardAlertResponse.ATTENTION, villa.getVillaId()));
            }
        }
        List<DashboardAlertResponse> all = new ArrayList<>(urgent);
        all.addAll(attention);
        all.addAll(ready);
        return all;
    }

    @Override
    public ReceptionCalendarResponse getCalendar(String view, LocalDate anchor, LocalDate selected) throws SQLException {
        LocalDate today = LocalDate.now();
        boolean week = "week".equals(view);
        LocalDate day = anchor == null ? today : anchor;
        ReceptionCalendarResponse calendar = new ReceptionCalendarResponse();
        calendar.setView(week ? "week" : "month");
        calendar.setAnchor(day);

        LocalDate gridFrom;
        LocalDate gridTo;
        YearMonth month = YearMonth.from(day);
        if (week) {
            gridFrom = day.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            gridTo = gridFrom.plusDays(6);
            DateTimeFormatter shortDay = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);
            calendar.setTitle(gridFrom.format(shortDay) + " \u2013 " + gridTo.format(shortDay.withLocale(Locale.ENGLISH))
                    + " " + gridTo.getYear());
            calendar.setPrevious(gridFrom.minusWeeks(1));
            calendar.setNext(gridFrom.plusWeeks(1));
        } else {
            gridFrom = month.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            gridTo = month.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));
            calendar.setTitle(month.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)));
            calendar.setPrevious(month.minusMonths(1).atDay(1));
            calendar.setNext(month.plusMonths(1).atDay(1));
        }

        LocalDate chosen = selected;
        if (chosen == null || chosen.isBefore(gridFrom) || chosen.isAfter(gridTo)) {
            chosen = !today.isBefore(gridFrom) && !today.isAfter(gridTo) ? today : (week ? gridFrom : month.atDay(1));
        }
        calendar.setSelectedDay(chosen);

        List<ArrivalRowResponse> stays = checkInService.getStays(gridFrom, gridTo);
        int totalVillas = villaDao.countOccupancy()[0];
        List<CalendarDayResponse> row = new ArrayList<>();
        for (LocalDate d = gridFrom; !d.isAfter(gridTo); d = d.plusDays(1)) {
            CalendarDayResponse cell = buildDay(d, stays, totalVillas, today, chosen, true);
            cell.setInMonth(week || YearMonth.from(d).equals(month));
            row.add(cell);
            if (row.size() == 7) {
                calendar.getWeeks().add(row);
                row = new ArrayList<>();
            }
        }

        for (ArrivalRowResponse stay : stays) {
            if (stay.getCheckIn().equals(chosen)) {
                calendar.getSelectedArrivals().add(stay);
            }
            if (stay.getCheckOut().equals(chosen) && !"Pending".equals(stay.getStatus())) {
                calendar.getSelectedDepartures().add(stay);
            }
            if (isStaying(stay, chosen)) {
                calendar.getSelectedStaying().add(stay);
            }
        }
        return calendar;
    }

    /** Tính số lượt đến/đi, khách đang ở và các sự kiện trong ngày từ những kỳ lưu trú có liên quan. */
    private static CalendarDayResponse buildDay(LocalDate day, List<ArrivalRowResponse> stays, int totalVillas,
                                                LocalDate today, LocalDate selected, boolean withEvents) {
        CalendarDayResponse cell = new CalendarDayResponse();
        cell.setDate(day);
        cell.setToday(day.equals(today));
        cell.setSelected(day.equals(selected));
        for (ArrivalRowResponse stay : stays) {
            if (stay.getCheckIn().equals(day)) {
                cell.setArrivals(cell.getArrivals() + 1);
                if (withEvents) {
                    cell.getEvents().add(event(stay, CalendarEventResponse.ARRIVAL));
                }
            }
            if (stay.getCheckOut().equals(day) && !"Pending".equals(stay.getStatus())) {
                cell.setDepartures(cell.getDepartures() + 1);
                if (withEvents) {
                    cell.getEvents().add(event(stay, CalendarEventResponse.DEPARTURE));
                }
            }
            if (isStaying(stay, day)) {
                cell.setStaying(cell.getStaying() + 1);
            }
        }
        cell.setPercent(totalVillas == 0 ? 0 : Math.min(100, Math.round(cell.getStaying() * 100f / totalVillas)));
        return cell;
    }

    /** Khách chiếm villa trong các đêm từ check-in đến trước ngày check-out. */
    private static boolean isStaying(ArrivalRowResponse stay, LocalDate night) {
        return !"Pending".equals(stay.getStatus()) && !stay.getCheckIn().isAfter(night)
                && stay.getCheckOut().isAfter(night);
    }

    private static CalendarEventResponse event(ArrivalRowResponse stay, String type) {
        CalendarEventResponse event = new CalendarEventResponse();
        event.setType(type);
        event.setBookingId(stay.getBookingId());
        event.setBookingCode(stay.getBookingCode());
        event.setGuestName(stay.getBookerName());
        event.setCategoryName(stay.getCategoryName());
        event.setVillaNumber(stay.getVillaNumber());
        event.setStatus(stay.getStatus());
        event.setNights(stay.getNights());
        event.setGuestCount(stay.getGuestCount());
        event.setReadiness(stay.getReadiness());
        return event;
    }
}
