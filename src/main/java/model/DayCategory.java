package main.java.model;

import java.time.DayOfWeek;
import java.time.LocalDate;

public enum DayCategory {
    WORKDAY,
    WEEKEND,
    ALL;

    public boolean isValidOn(LocalDate date) {
        boolean weekend = isWeekend(date);
        return switch (this) {
            case WORKDAY -> !weekend;
            case WEEKEND -> weekend;
            case ALL -> true;
        };
    }

    public static boolean isWeekend(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();
        return day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
    }
}
