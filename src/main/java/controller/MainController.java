package main.java.controller;

import main.java.model.*;
import main.java.view.ConsoleInput;
import main.java.view.ConsoleOutput;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

public class MainController {

    private final Register register;
    private final TicketGate gate;
    private final ConsoleOutput view;
    private final ConsoleInput input;

    // Час, встановлений вручну (для імітації різних днів і годин); null — системний час
    private LocalDateTime manualTime;

    public MainController() {
        this.register = new Register();
        this.gate = new TicketGate(new Statistics());
        this.view = new ConsoleOutput();
        this.input = new ConsoleInput();
    }

    public void run() {
        boolean running = true;

        while (running) {
            view.showMenu(now(), manualTime == null);

            int choice = input.readIntInRange("Ваш вибір: ", 0, 8);

            switch (choice) {
                case 1 -> issueCard();
                case 2 -> blockCard();
                case 3 -> applyCard();
                case 4 -> applyUnreadable();
                case 5 -> showCards();
                case 6 -> showStatistics();
                case 7 -> setTime();
                case 8 -> runDemo();
                case 0 -> {
                    view.showMessage("Завершення роботи");
                    running = false;
                }
            }
        }
    }

    private LocalDateTime now() {
        return manualTime != null ? manualTime : LocalDateTime.now();
    }

    private void issueCard() {
        view.showPassTypeOptions();

        PassType[] types = PassType.values();
        PassType type = types[input.readIntInRange("Ваш вибір: ", 1, types.length) - 1];

        HalfDayPeriod halfDay = null;
        if (type.getKind() == PassKind.HALF_DAY) {
            view.showHalfDayOptions();
            int choice = input.readIntInRange("Ваш вибір: ", 1, HalfDayPeriod.values().length);
            halfDay = HalfDayPeriod.values()[choice - 1];
        }

        LocalDate date = input.readOptionalDate(
                "Перший день дії (дд.мм.рррр, Enter — поточна дата): ");
        if (date == null) {
            date = now().toLocalDate();
        }

        try {
            Card card = register.issue(type, date, halfDay);

            view.showMessage("Ski-pass успішно випущено:");
            view.showCard(card);
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    private void blockCard() {
        view.showListOfCards(register.getAllCards());

        String id = readCardId();
        String reason = input.readString("Причина блокування (порушення правил підйому): ");

        try {
            register.block(id, reason);

            view.showMessage("Ski-pass заблоковано:");
            view.showCard(register.findById(id));
        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    private void applyCard() {
        view.showListOfCards(register.getAllCards());

        String id = readCardId();
        Card card = register.findById(id);

        if (card == null) {
            view.showError("Картку не знайдено");
            return;
        }

        PassResult result = gate.process(card, now());

        view.showPassResult(card, result);
        view.showCard(card);
    }

    private void applyUnreadable() {
        PassResult result = gate.process(null, now());

        view.showPassResult(null, result);
    }

    private void showCards() {
        view.showListOfCards(register.getAllCards());
    }

    private void showStatistics() {
        Statistics statistics = gate.getStatistics();

        view.showTotalStatistics(statistics);
        view.showStatisticsByType(statistics);
    }

    private void setTime() {
        LocalDateTime time = input.readOptionalDateTime(
                "Дата й час (дд.мм.рррр гг:хх, Enter — повернути системний час): ");

        manualTime = time;
    }

    private void runDemo() {
        view.showMessage("ДЕМОНСТРАЦІЯ РОБОТИ ТУРНІКЕТА");

        // 12.12.2026 — субота, 13.12 — неділя, 14.12 — понеділок
        LocalDate saturday = LocalDate.of(2026, 12, 12);
        LocalDate sunday = saturday.plusDays(1);
        LocalDate monday = saturday.plusDays(2);
        LocalDate wednesday = monday.plusDays(2);
        LocalDate saturdayInPeriod = saturday.plusDays(7);

        Statistics demoStatistics = new Statistics();
        Register demoRegister = new Register();
        TicketGate demoGate = new TicketGate(demoStatistics);

        try {
            Card weekendTwoDays = demoRegister.issue(PassType.WEEKEND_TWO_DAYS, saturday, null);
            Card workdayAfternoon = demoRegister.issue(PassType.WORKDAY_HALF_DAY, monday, HalfDayPeriod.AFTERNOON);
            Card workdayFiveDays = demoRegister.issue(PassType.WORKDAY_FIVE_DAYS, wednesday, null);
            Card workdayRides = demoRegister.issue(PassType.WORKDAY_RIDES_10, monday, null);
            Card season = demoRegister.issue(PassType.SEASON, saturday, null);
            Card blockedCard = demoRegister.issue(PassType.WORKDAY_ONE_DAY, monday, null);
            demoRegister.block(blockedCard.getId(), "порушення правил підйому");

            view.showMessage("\nВипущені демонстраційні картки:");
            view.showListOfCards(demoRegister.getAllCards());

            view.showMessage("\nПроходи через турнікет");

            // Вихідні на 2 дні: субота і неділя — так, понеділок — термін закінчився
            applyDemoCard(demoGate, weekendTwoDays, saturday.atTime(11, 0), 1);
            applyDemoCard(demoGate, weekendTwoDays, sunday.atTime(11, 0), 1);
            applyDemoCard(demoGate, weekendTwoDays, monday.atTime(11, 0), 1);

            // Робочі дні, друга половина дня: до 13:00 — ще не діє, потім — так, наступного дня — ні
            applyDemoCard(demoGate, workdayAfternoon, monday.atTime(10, 0), 1);
            applyDemoCard(demoGate, workdayAfternoon, monday.atTime(14, 0), 1);
            applyDemoCard(demoGate, workdayAfternoon, monday.plusDays(1).atTime(14, 0), 1);

            // 5 робочих днів: у суботу всередині періоду картка не діє
            applyDemoCard(demoGate, workdayFiveDays, wednesday.atTime(10, 0), 1);
            applyDemoCard(demoGate, workdayFiveDays, saturdayInPeriod.atTime(10, 0), 1);

            // 10 підйомів на робочі дні: у вихідний — відмова, у будній — 10 проходів і відмова
            applyDemoCard(demoGate, workdayRides, saturday.atTime(10, 0), 1);
            applyDemoCard(demoGate, workdayRides, monday.atTime(10, 0), 11);

            // Абонемент на сезон діє щодня
            applyDemoCard(demoGate, season, saturday.atTime(10, 0), 1);
            applyDemoCard(demoGate, season, monday.atTime(10, 0), 1);

            // Заблокована картка
            applyDemoCard(demoGate, blockedCard, monday.atTime(10, 0), 1);

            // Картку не вдалося зчитати
            view.showPassResult(null, demoGate.process(null, monday.atTime(10, 0)));

            view.showMessage("\nСтатистика демонстрації");
            view.showTotalStatistics(demoStatistics);
            view.showStatisticsByType(demoStatistics);

        } catch (IllegalArgumentException e) {
            view.showError(e.getMessage());
        }
    }

    private void applyDemoCard(TicketGate demoGate, Card card, LocalDateTime time, int attempts) {
        for (int i = 0; i < attempts; i++) {
            PassResult result = demoGate.process(card, time);
            view.showPassResult(card, result);
        }
        view.showCard(card);
    }

    private String readCardId() {
        return input.readString("Введіть ID картки: ").trim().toUpperCase(Locale.ROOT);
    }
}
