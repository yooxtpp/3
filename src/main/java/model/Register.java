package main.java.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Register {

    private static final int SEASON_END_MONTH = 4;
    private static final int SEASON_END_DAY = 30;

    private final Map<String, Card> cards = new LinkedHashMap<>();
    private int idCounter;

    /**
     * Випускає ski-pass.
     *
     * @param type    вид картки
     * @param date    перший день дії (для карток без обліку підйомів) або дата випуску
     * @param halfDay половина дня (потрібна лише для карток "на півдня")
     */
    public Card issue(PassType type, LocalDate date, HalfDayPeriod halfDay) {
        if (type == null || date == null) {
            throw new IllegalArgumentException("Не вказано тип картки або дату");
        }

        Card card;

        switch (type.getKind()) {
            case HALF_DAY -> {
                if (halfDay == null) {
                    throw new IllegalArgumentException("Для картки на півдня потрібно вказати половину дня");
                }
                checkStartDate(type, date);
                card = new TimedPass(createId("TM"), type,
                        date.atTime(halfDay.getStart()), date.atTime(halfDay.getEnd()));
            }
            case DAYS -> {
                checkStartDate(type, date);
                LocalDate lastDay = lastDay(type, date);
                card = new TimedPass(createId("TM"), type,
                        date.atTime(HalfDayPeriod.MORNING.getStart()),
                        lastDay.atTime(HalfDayPeriod.AFTERNOON.getEnd()));
            }
            case RIDES -> card = new RidesPass(createId("RD"), type, type.getAmount(), seasonEnd(date));
            case SEASON -> card = new TimedPass(createId("SE"), type,
                    date.atTime(HalfDayPeriod.MORNING.getStart()),
                    seasonEnd(date).atTime(HalfDayPeriod.AFTERNOON.getEnd()));
            default -> throw new IllegalArgumentException("Невідомий тип картки");
        }

        cards.put(card.getId(), card);
        return card;
    }

    public void block(String id, String reason) {
        Card card = cards.get(id);

        if (card == null) {
            throw new IllegalArgumentException("Картку не знайдено");
        }
        if (card.isBlocked()) {
            throw new IllegalArgumentException("Картку вже заблоковано");
        }

        card.block(reason);
    }

    public Card findById(String id) {
        return cards.get(id);
    }

    public ArrayList<Card> getAllCards() {
        return new ArrayList<>(cards.values());
    }

    private void checkStartDate(PassType type, LocalDate date) {
        boolean weekend = DayCategory.isWeekend(date);

        switch (type.getDayCategory()) {
            case WORKDAY -> {
                if (weekend) {
                    throw new IllegalArgumentException("Картка на робочі дні має починатися з робочого дня");
                }
            }
            case WEEKEND -> {
                if (!weekend) {
                    throw new IllegalArgumentException("Картка на вихідні має починатися з вихідного дня");
                }
                if (type.getKind() == PassKind.DAYS && type.getAmount() == 2
                        && date.getDayOfWeek() != DayOfWeek.SATURDAY) {
                    throw new IllegalArgumentException("Картка на два вихідні дні має починатися з суботи");
                }
            }
            default -> {
            }
        }
    }

    // Останній день дії: для робочих днів вихідні пропускаються
    private LocalDate lastDay(PassType type, LocalDate start) {
        if (type.getDayCategory() == DayCategory.WEEKEND) {
            return start.plusDays(type.getAmount() - 1);
        }

        LocalDate day = start;
        int counted = 1;

        while (counted < type.getAmount()) {
            day = day.plusDays(1);
            if (!DayCategory.isWeekend(day)) {
                counted++;
            }
        }

        return day;
    }

    // Сезон завершується 30 квітня
    private LocalDate seasonEnd(LocalDate date) {
        LocalDate end = LocalDate.of(date.getYear(), SEASON_END_MONTH, SEASON_END_DAY);
        return date.isAfter(end) ? end.plusYears(1) : end;
    }

    private String createId(String prefix) {
        idCounter++;
        return prefix + "-" + String.format("%06d", idCounter);
    }
}
