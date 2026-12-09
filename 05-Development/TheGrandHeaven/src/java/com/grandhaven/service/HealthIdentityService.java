package com.grandhaven.service;
import com.grandhaven.dto.response.MyBookingCardDto;
import java.sql.SQLException;
/**
 * Owned booking context for health identity before check-in.
 * Layer: Service. Module: 1. UC: UC02, UC10. BR: BR-03.
 * @author TheGrandHaven Team
 */
public interface HealthIdentityService {
    /** Returns a requested owned booking or the active/nearest upcoming booking. */
    MyBookingCardDto findStay(int accountId, Integer bookingId) throws SQLException;
}
