package com.grandhaven.service.impl;
import com.grandhaven.dto.response.MyBookingCardDto;
import com.grandhaven.dto.response.MyBookingsResponse;
import com.grandhaven.service.HealthIdentityService;
import com.grandhaven.service.StayService;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
/**
 * Uses owned bookings rather than the checked-in spa roster.
 * Layer: Service. Module: 1. UC: UC02, UC10. BR: BR-03.
 * @author TheGrandHaven Team
 */
public class HealthIdentityServiceImpl implements HealthIdentityService {
    private final StayService stays;
    public HealthIdentityServiceImpl() { this(new StayServiceImpl()); }
    /** Accepts a booking service for isolated ownership regression tests. */
    public HealthIdentityServiceImpl(StayService stays) { this.stays = stays; }
    @Override
    public MyBookingCardDto findStay(int accountId, Integer bookingId) throws SQLException {
        // BR-03: StayService/DAO returns only bookings owned by the authenticated account.
        MyBookingsResponse bookings = stays.getMyBookings(accountId);
        if (bookingId != null) {
            return bookings.getAll().stream().filter(b -> b.getBookingId() == bookingId)
                    .filter(this::eligible).findFirst().orElse(null);
        }
        for (List<MyBookingCardDto> group : List.of(bookings.getActive(), bookings.getUpcoming(), bookings.getPending())) {
            MyBookingCardDto selected = group.stream().filter(this::eligible)
                    .min(Comparator.comparing(MyBookingCardDto::getCheckIn,
                            Comparator.nullsLast(Comparator.naturalOrder()))
                            .thenComparingInt(MyBookingCardDto::getBookingId)).orElse(null);
            if (selected != null) { return selected; }
        }
        return null;
    }
    private boolean eligible(MyBookingCardDto booking) {
        return !"Cancelled".equalsIgnoreCase(booking.getStatus()) && !"No-Show".equalsIgnoreCase(booking.getStatus());
    }
}
