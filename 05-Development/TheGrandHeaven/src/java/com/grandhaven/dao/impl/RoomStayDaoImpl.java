package com.grandhaven.dao.impl;

import com.grandhaven.constant.RoomBookingStatus;
import com.grandhaven.dao.RoomStayDao;
import com.grandhaven.model.VillaStay;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads active stay and folio status without joining guest data.
 * Layer: DAO
 * Module: 6
 * UC: UC28, UC30
 * BR: BR-02, BR-07, BR-10
 * @author The Grand Haven Team
 */
public class RoomStayDaoImpl implements RoomStayDao {
    @Override
    public List<VillaStay> findOpenActiveStays() throws SQLException {
        String sql = "SELECT current_stays.room_booking_id, current_stays.villa_id, "
                + "current_stays.villa_number, current_stays.status, "
                + "current_stays.check_in_date, current_stays.check_out_date, "
                + "current_stays.front_desk_status, current_stays.housekeeping_status, "
                + "f.folio_id, N'Open' AS folio_status "
                + "FROM (SELECT rb.room_booking_id, rb.villa_id, v.villa_number, rb.status, "
                + "b.check_in_date, b.check_out_date, v.front_desk_status, v.housekeeping_status, "
                + "ROW_NUMBER() OVER (PARTITION BY rb.villa_id "
                + "ORDER BY rb.room_booking_id DESC) AS stay_rank "
                + "FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
                + "JOIN villa v ON v.villa_id = rb.villa_id "
                + "WHERE rb.status = N'Checked-In') current_stays "
                + "JOIN folio f ON f.room_booking_id = current_stays.room_booking_id AND f.folio_status = N'Open' "
                + "WHERE current_stays.stay_rank = 1 "
                + "ORDER BY current_stays.villa_number";
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            List<VillaStay> stays = new ArrayList<>();
            while (result.next()) {
                stays.add(mapStay(result));
            }
            return stays;
        }
    }

    @Override
    public VillaStay findActiveStayByVilla(int villaId) throws SQLException {
        String sql = "SELECT TOP 1 rb.room_booking_id, rb.villa_id, v.villa_number, rb.status, "
                + "b.check_in_date, b.check_out_date, f.folio_id, f.folio_status, "
                + "v.front_desk_status, v.housekeeping_status "
                + "FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
                + "JOIN villa v ON v.villa_id = rb.villa_id "
                + "LEFT JOIN folio f ON f.room_booking_id = rb.room_booking_id "
                + "WHERE rb.villa_id = ? AND rb.status = N'Checked-In' "
                + "ORDER BY rb.room_booking_id DESC";
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapStay(result) : null;
            }
        }
    }

    @Override
    public VillaStay findByRoomBookingId(int roomBookingId) throws SQLException {
        try (Connection connection = DbContext.getConnection()) {
            return findByRoomBookingId(connection, roomBookingId);
        }
    }

    @Override
    public VillaStay findByRoomBookingId(Connection connection, int roomBookingId)
            throws SQLException {
        String sql = "SELECT rb.room_booking_id, rb.villa_id, v.villa_number, rb.status, "
                + "b.check_in_date, b.check_out_date, f.folio_id, f.folio_status, "
                + "v.front_desk_status, v.housekeeping_status "
                + "FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
                + "JOIN villa v ON v.villa_id = rb.villa_id "
                + "LEFT JOIN folio f ON f.room_booking_id = rb.room_booking_id "
                + "WHERE rb.room_booking_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomBookingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapStay(result) : null;
            }
        }
    }

    @Override
    public boolean lockRoomBooking(Connection connection, int roomBookingId) throws SQLException {
        String sql = "SELECT room_booking_id FROM room_booking "
                + "WITH (UPDLOCK, HOLDLOCK, ROWLOCK) WHERE room_booking_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomBookingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    @Override
    public VillaStay findStayForUpdate(Connection connection, int roomBookingId) throws SQLException {
        String sql = "SELECT rb.room_booking_id, rb.villa_id, v.villa_number, rb.status, "
                + "b.check_in_date, b.check_out_date, f.folio_id, f.folio_status, "
                + "v.front_desk_status, v.housekeeping_status "
                + "FROM room_booking rb JOIN booking b ON b.booking_id = rb.booking_id "
                + "JOIN villa v ON v.villa_id = rb.villa_id "
                + "LEFT JOIN folio f WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                + "ON f.room_booking_id = rb.room_booking_id WHERE rb.room_booking_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, roomBookingId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? mapStay(result) : null;
            }
        }
    }

    private VillaStay mapStay(ResultSet result) throws SQLException {
        VillaStay stay = new VillaStay();
        stay.setRoomBookingId(result.getInt("room_booking_id"));
        stay.setVillaId(result.getInt("villa_id"));
        stay.setVillaNumber(result.getString("villa_number"));
        stay.setStatus(RoomBookingStatus.fromDbValue(result.getString("status")));
        java.sql.Date checkIn = result.getDate("check_in_date");
        java.sql.Date checkOut = result.getDate("check_out_date");
        stay.setCheckInDate(checkIn == null ? null : checkIn.toLocalDate());
        stay.setCheckOutDate(checkOut == null ? null : checkOut.toLocalDate());
        stay.setFolioId(result.getInt("folio_id"));
        stay.setFolioStatus(result.getString("folio_status"));
        try {
            stay.setFrontDeskStatus(result.getString("front_desk_status"));
            stay.setHousekeepingStatus(result.getString("housekeeping_status"));
        } catch (SQLException ignore) {
            // In case columns were not projected in any custom caller
        }
        return stay;
    }
}
