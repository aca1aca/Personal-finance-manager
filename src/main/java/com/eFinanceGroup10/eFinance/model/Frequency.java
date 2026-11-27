package com.eFinanceGroup10.eFinance.model;

import java.time.LocalDate;

/** How often a recurring transaction repeats. */
public enum Frequency {
    DAILY,
    WEEKLY,
    MONTHLY;

    /** Returns the next payment date after {@code from}. */
    public LocalDate next(LocalDate from) {
        return switch (this) {
            case DAILY -> from.plusDays(1);
            case WEEKLY -> from.plusWeeks(1);
            case MONTHLY -> from.plusMonths(1);
        };
    }

    /** Parses a frequency case-insensitively; returns null for unknown values. */
    public static Frequency parse(String value) {
        if (value == null) return null;
        for (Frequency f : values()) {
            if (f.name().equalsIgnoreCase(value.trim())) return f;
        }
        return null;
    }
}
