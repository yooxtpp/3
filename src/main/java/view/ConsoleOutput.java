package main.java.view;

import main.java.model.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ConsoleOutput {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public void showMenu(LocalDateTime now, boolean systemTime) {
        System.out.println();
        System.out.println("Турнікет лижного підйомника");
        System.out.println("Поточний час турнікета: " + DATE_TIME_FORMAT.format(now)
                + (systemTime ? " (системний)" : " (встановлено вручну)"));
        System.out.println("1. Випустити ski-pass");
        System.out.println("2. Заблокувати ski-pass");
        System.out.println("3. Прикласти ski-pass до турнікета");
        System.out.println("4. Прикласти нечитану картку");
        System.out.println("5. Показати всі ski-pass");
        System.out.println("6. Статистика");
        System.out.println("7. Встановити час турнікета");
        System.out.println("8. Демонстрація");
        System.out.println("0. Вихід");
    }

    public void showCard(Card card) {
        System.out.print(card.getId());
        System.out.print(" | ");
        System.out.print(typeName(card.getPassType()));
        System.out.print(" | ");

        if (card instanceof TimedPass t) {
            System.out.print("діє з " + DATE_TIME_FORMAT.format(t.getValidFrom())
                    + " до " + DATE_TIME_FORMAT.format(t.getValidUntil()));
        } else if (card instanceof RidesPass r) {
            System.out.print("залишилось підйомів: " + r.getRidesLeft()
                    + ", діє до " + DATE_FORMAT.format(r.getExpiryDate()));
        }

        if (card.isBlocked()) {
            System.out.print(" | ЗАБЛОКОВАНО (" + card.getBlockReason() + ")");
        }
        System.out.println();
    }

    public void showListOfCards(List<Card> cards) {
        System.out.println("Усі ski-pass (" + cards.size() + ")");
        if (cards.isEmpty()) {
            System.out.println("Карток немає");
        } else {
            for (Card card : cards) {
                showCard(card);
            }
        }
    }

    public void showPassResult(Card card, PassResult passResult) {
        if (card == null || card.getId() == null || card.getId().isBlank()) {
            System.out.println(resultText(passResult));
        } else {
            System.out.println(card.getId() + " | " + resultText(passResult));
        }
    }

    public void showTotalStatistics(Statistics statistics) {
        System.out.println("Сумарна статистика");
        System.out.println("Усього спроб проходу: " + statistics.getTotal());
        System.out.println("Дозволено: " + statistics.getAllowedTotal());
        System.out.println("Відмовлено: " + statistics.getDeniedTotal());
        System.out.println("  з них картку не вдалося зчитати: " + statistics.getUnreadableTotal());
    }

    public void showStatisticsByType(Statistics statistics) {
        System.out.println("Статистика за типами ski-pass");

        System.out.printf("%-36s %10s %10s%n", "Тип ski-pass", "Дозволено", "Відмовлено");

        for (PassType type : PassType.values()) {
            System.out.printf("%-36s %10d %10d%n",
                    typeName(type),
                    statistics.getAllowedByType().get(type),
                    statistics.getDeniedByType().get(type));
        }

        System.out.printf("%-36s %10d %10d%n",
                "Нечитані картки (без типу)", 0, statistics.getUnreadableTotal());

        System.out.println("-".repeat(58));

        System.out.printf("%-36s %10d %10d%n",
                "Разом", statistics.getAllowedTotal(), statistics.getDeniedTotal());
    }

    public void showMessage(String message) {
        System.out.println(message);
    }

    public void showError(String error) {
        System.out.println("Помилка: " + error);
    }

    public void showPassTypeOptions() {
        System.out.println("Оберіть вид ski-pass:");

        PassType[] types = PassType.values();

        for (int i = 0; i < types.length; i++) {
            System.out.println((i + 1) + ". " + typeName(types[i]));
        }
    }

    public void showHalfDayOptions() {
        System.out.println("Оберіть половину дня:");
        System.out.println("1. З 9:00 до 13:00");
        System.out.println("2. З 13:00 до 17:00");
    }

    private String resultText(PassResult passResult) {
        return switch (passResult) {
            case ALLOWED -> "Прохід дозволено";
            case UNREADABLE -> "ВІДМОВА: картку не вдалося зчитати";
            case BLOCKED -> "ВІДМОВА: картку заблоковано";
            case EXPIRED -> "ВІДМОВА: термін дії картки закінчився";
            case NOT_VALID_NOW -> "ВІДМОВА: картка не діє у цей день або час";
            case NO_RIDES -> "ВІДМОВА: підйоми закінчились";
        };
    }

    private String typeName(PassType type) {
        if (type.getKind() == PassKind.SEASON) {
            return "Абонемент на сезон";
        }

        String days = switch (type.getDayCategory()) {
            case WORKDAY -> "Робочі дні";
            case WEEKEND -> "Вихідні";
            case ALL -> "Усі дні";
        };

        String kind = switch (type.getKind()) {
            case HALF_DAY -> "на півдня";
            case DAYS -> type.getAmount() == 1 ? "на день"
                    : type.getAmount() + (type.getAmount() < 5 ? " дні" : " днів");
            case RIDES -> type.getAmount() + " підйомів";
            case SEASON -> "сезон";
        };

        return days + ", " + kind;
    }
}
