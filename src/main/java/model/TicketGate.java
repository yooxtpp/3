package main.java.model;

import java.time.LocalDateTime;

public class TicketGate {
    private final Statistics statistics;

    public TicketGate(Statistics statistics) {
        if (statistics == null) {
            throw new IllegalArgumentException("Statistics cannot be null");
        }
        this.statistics = statistics;
    }

    public PassResult process(Card card, LocalDateTime now) {
        try {
            read(card);
        } catch (CardReadException e) {
            statistics.recordUnreadable();
            return PassResult.UNREADABLE;
        }

        PassResult result = card.check(now);

        if (result == PassResult.ALLOWED) {
            card.charge();
        }

        statistics.record(card.getPassType(), result);
        return result;
    }

    private void read(Card card) throws CardReadException {
        if (card == null || card.getId() == null || card.getId().isBlank()) {
            throw new CardReadException("Card is unreadable");
        }
    }

    public Statistics getStatistics() {
        return statistics;
    }
}
