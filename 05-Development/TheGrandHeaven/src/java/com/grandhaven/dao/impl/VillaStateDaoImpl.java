package com.grandhaven.dao.impl;

import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import com.grandhaven.dao.VillaStateDao;
import com.grandhaven.util.DbContext;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * SQL Server villa locks and compare-and-set updates required by Module 6.
 * Layer: DAO
 * Module: 6
 * UC: UC26, UC27, UC29
 * BR: BR-08, BR-09, Data BR #11, #12, #14
 * @author The Grand Haven Team
 */
public class VillaStateDaoImpl implements VillaStateDao {
    @Override
    public List<LockedVilla> findAllForMaintenance() throws SQLException {
        String sql = "SELECT v.villa_id, v.villa_number, v.front_desk_status, "
                + "v.housekeeping_status, vc.villa_category_id, vc.category_name "
                + "FROM villa v JOIN villa_category vc "
                + "ON vc.villa_category_id = v.villa_category_id "
                + "ORDER BY v.villa_number";
        try (Connection connection = DbContext.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet result = statement.executeQuery()) {
            List<LockedVilla> villas = new ArrayList<>();
            while (result.next()) {
                villas.add(new LockedVilla(result.getInt("villa_id"),
                        result.getString("villa_number"),
                        FrontDeskStatus.fromDbValue(result.getString("front_desk_status")),
                        HousekeepingStatus.fromDbValue(result.getString("housekeeping_status")),
                        result.getInt("villa_category_id"), result.getString("category_name")));
            }
            return villas;
        }
    }

    @Override
    public LockedVilla lockVilla(Connection connection, int villaId) throws SQLException {
        String sql = "SELECT v.villa_id, v.villa_number, v.front_desk_status, "
                + "v.housekeeping_status, vc.villa_category_id, vc.category_name "
                + "FROM villa v WITH (UPDLOCK, HOLDLOCK, ROWLOCK) "
                + "JOIN villa_category vc ON vc.villa_category_id = v.villa_category_id "
                + "WHERE v.villa_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return null;
                }
                return new LockedVilla(villaId, result.getString("villa_number"),
                        FrontDeskStatus.fromDbValue(result.getString("front_desk_status")),
                        HousekeepingStatus.fromDbValue(result.getString("housekeeping_status")),
                        result.getInt("villa_category_id"), result.getString("category_name"));
            }
        }
    }

    @Override
    public int compareAndSetFrontDesk(
            Connection connection, int villaId, FrontDeskStatus from, FrontDeskStatus to)
            throws SQLException {
        String sql = "UPDATE villa SET front_desk_status = ? "
                + "WHERE villa_id = ? AND front_desk_status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, to.toDbValue());
            statement.setInt(2, villaId);
            statement.setString(3, from.toDbValue());
            return statement.executeUpdate();
        }
    }

    @Override
    public int compareAndSetHousekeeping(
            Connection connection, int villaId, HousekeepingStatus from, HousekeepingStatus to)
            throws SQLException {
        String sql = "UPDATE villa SET housekeeping_status = ? "
                + "WHERE villa_id = ? AND housekeeping_status = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, to.toDbValue());
            statement.setInt(2, villaId);
            statement.setString(3, from.toDbValue());
            return statement.executeUpdate();
        }
    }

    @Override
    public int markOccupiedDirty(Connection connection, LocalDate businessDate) throws SQLException {
        String sql = "UPDATE v SET housekeeping_status = N'Dirty' FROM villa v "
                + "WHERE v.front_desk_status = N'Occupied' AND v.housekeeping_status = N'Clean'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            return statement.executeUpdate();
        }
    }

    @Override
    public boolean hasWaitingArrivalInCategory(Connection connection, int villaId, LocalDate date)
            throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM villa v JOIN room_booking rb "
                + "ON rb.villa_category_id = v.villa_category_id AND rb.status = N'Reserved' "
                + "JOIN booking b ON b.booking_id = rb.booking_id "
                + "WHERE v.villa_id = ? AND b.booking_status = N'Confirmed' "
                + "AND b.check_in_date = ?) THEN 1 ELSE 0 END";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, villaId);
            statement.setObject(2, date);
            try (ResultSet result = statement.executeQuery()) {
                result.next();
                return result.getBoolean(1);
            }
        }
    }
}
