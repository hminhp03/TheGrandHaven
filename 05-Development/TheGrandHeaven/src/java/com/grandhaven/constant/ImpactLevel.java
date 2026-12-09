package com.grandhaven.constant;

/**
 * Front-desk impact of an open maintenance report.
 * Layer: Constant
 * Module: 6
 * UC: UC29
 * BR: BR-09, Data BR #14
 * @author The Grand Haven Team
 */
public enum ImpactLevel {
    OOO("OOO", 2),
    OOS("OOS", 1),
    NONE("None", 0);

    private final String dbValue;
    private final int rank;

    ImpactLevel(String dbValue, int rank) {
        this.dbValue = dbValue;
        this.rank = rank;
    }

    public String toDbValue() {
        return dbValue;
    }

    public int rank() {
        return rank;
    }

    public static ImpactLevel fromRank(Integer rank) {
        if (rank == null) {
            return null;
        }
        for (ImpactLevel impact : values()) {
            if (impact.rank == rank) {
                return impact;
            }
        }
        throw new IllegalArgumentException("Unknown impact rank: " + rank);
    }

    public static ImpactLevel fromDbValue(String value) {
        for (ImpactLevel impact : values()) {
            if (impact.dbValue.equals(value)) {
                return impact;
            }
        }
        throw new IllegalArgumentException("Unknown impact level: " + value);
    }
}
