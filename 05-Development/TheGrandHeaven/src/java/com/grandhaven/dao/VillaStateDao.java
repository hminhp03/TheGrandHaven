package com.grandhaven.dao;

import com.grandhaven.constant.FrontDeskStatus;
import com.grandhaven.constant.HousekeepingStatus;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Narrow Module 2 villa locking and compare-and-set contract used by Module 6.
 * Layer: DAO
 * Module: 6
 * UC: UC26, UC27, UC29
 * BR: BR-08, BR-09, Data BR #11, #12, #14
 * @author The Grand Haven Team
 */
public interface VillaStateDao {
    /** Lists villa status for maintenance reporting without acquiring row locks. */
    List<LockedVilla> findAllForMaintenance() throws SQLException;
    /** Locks a villa row and returns its current states. */
    LockedVilla lockVilla(Connection connection, int villaId) throws SQLException;
    /** Changes the front-desk status only if it still has the expected value; returns the rows changed. */
    int compareAndSetFrontDesk(Connection connection, int villaId,
            FrontDeskStatus from, FrontDeskStatus to) throws SQLException;
    /** Changes the housekeeping status only if it still has the expected value; returns the rows changed. */
    int compareAndSetHousekeeping(Connection connection, int villaId,
            HousekeepingStatus from, HousekeepingStatus to) throws SQLException;
    /** Marks occupied villas with a stay that began before the business date as dirty. */
    int markOccupiedDirty(Connection connection, LocalDate businessDate) throws SQLException;
    /**
     * Tells whether a confirmed booking of the villa's category is still waiting for its villa on the date.
     * A villa is only assigned at check-in, so arrivals are expected per category, never per villa.
     */
    boolean hasWaitingArrivalInCategory(Connection connection, int villaId, LocalDate date) throws SQLException;

    final class LockedVilla {
        private final int villaId;
        private final String villaNumber;
        private final FrontDeskStatus frontDeskStatus;
        private final HousekeepingStatus housekeepingStatus;
        private final int categoryId;
        private final String categoryName;

        public LockedVilla(int villaId, String villaNumber, FrontDeskStatus frontDeskStatus,
                HousekeepingStatus housekeepingStatus, int categoryId, String categoryName) {
            this.villaId = villaId;
            this.villaNumber = villaNumber;
            this.frontDeskStatus = frontDeskStatus;
            this.housekeepingStatus = housekeepingStatus;
            this.categoryId = categoryId;
            this.categoryName = categoryName;
        }

        public int getVillaId() { return villaId; }
        public String getVillaNumber() { return villaNumber; }
        public FrontDeskStatus getFrontDeskStatus() { return frontDeskStatus; }
        public HousekeepingStatus getHousekeepingStatus() { return housekeepingStatus; }
        public int getCategoryId() { return categoryId; }
        public String getCategoryName() { return categoryName; }
    }
}
