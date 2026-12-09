package com.grandhaven.dao;

import com.grandhaven.model.VillaStay;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Read-only stay context and room-booking lock used for quantity submissions.
 * Layer: DAO
 * Module: 6
 * UC: UC28, UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public interface RoomStayDao {
    /** Returns the current stay of a villa, or {@code null}. */
    VillaStay findActiveStayByVilla(int villaId) throws SQLException;
    /** Lists current stays with open folios without guest identity data. */
    List<VillaStay> findOpenActiveStays() throws SQLException;
    /** Returns a stay by room booking id. */
    VillaStay findByRoomBookingId(int roomBookingId) throws SQLException;
    /** Returns a stay by room booking id inside the caller's transaction. */
    VillaStay findByRoomBookingId(Connection connection, int roomBookingId) throws SQLException;
    /** Locks a room booking row for the transaction. */
    boolean lockRoomBooking(Connection connection, int roomBookingId) throws SQLException;
    /** Locks and returns a stay by room booking id. */
    VillaStay findStayForUpdate(Connection connection, int roomBookingId) throws SQLException;
}
