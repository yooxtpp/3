package main.java.model;


public enum PassType {
    WORKDAY_HALF_DAY(DayCategory.WORKDAY, PassKind.HALF_DAY, 1),
    WORKDAY_ONE_DAY(DayCategory.WORKDAY, PassKind.DAYS, 1),
    WORKDAY_TWO_DAYS(DayCategory.WORKDAY, PassKind.DAYS, 2),
    WORKDAY_FIVE_DAYS(DayCategory.WORKDAY, PassKind.DAYS, 5),
    WORKDAY_RIDES_10(DayCategory.WORKDAY, PassKind.RIDES, 10),
    WORKDAY_RIDES_20(DayCategory.WORKDAY, PassKind.RIDES, 20),
    WORKDAY_RIDES_50(DayCategory.WORKDAY, PassKind.RIDES, 50),
    WORKDAY_RIDES_100(DayCategory.WORKDAY, PassKind.RIDES, 100),

    WEEKEND_HALF_DAY(DayCategory.WEEKEND, PassKind.HALF_DAY, 1),
    WEEKEND_ONE_DAY(DayCategory.WEEKEND, PassKind.DAYS, 1),
    WEEKEND_TWO_DAYS(DayCategory.WEEKEND, PassKind.DAYS, 2),
    WEEKEND_RIDES_10(DayCategory.WEEKEND, PassKind.RIDES, 10),
    WEEKEND_RIDES_20(DayCategory.WEEKEND, PassKind.RIDES, 20),
    WEEKEND_RIDES_50(DayCategory.WEEKEND, PassKind.RIDES, 50),
    WEEKEND_RIDES_100(DayCategory.WEEKEND, PassKind.RIDES, 100),

    SEASON(DayCategory.ALL, PassKind.SEASON, 0);

    private final DayCategory dayCategory;
    private final PassKind kind;
    private final int amount;

    PassType(DayCategory dayCategory, PassKind kind, int amount) {
        this.dayCategory = dayCategory;
        this.kind = kind;
        this.amount = amount;
    }

    public DayCategory getDayCategory() {
        return dayCategory;
    }

    public PassKind getKind() {
        return kind;
    }

    public int getAmount() {
        return amount;
    }
}
