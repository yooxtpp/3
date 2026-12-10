package main.java.model;

import java.time.LocalDateTime;

public class TimedPass extends Card {

    private final LocalDateTime validFrom;
    private final LocalDateTime validUntil;

    public TimedPass(String id, PassType passType, LocalDateTime validFrom, LocalDateTime validUntil) {
        super(id, passType);
        if (validUntil.isBefore(validFrom)) {
            throw new IllegalArgumentException("Кінець дії картки раніше за початок");
        }
        this.validFrom = validFrom;
        this.validUntil = validUntil;
    }

    public LocalDateTime getValidFrom() {
        return validFrom;
    }

    public LocalDateTime getValidUntil() {
        return validUntil;
    }

    @Override
    protected PassResult checkValidity(LocalDateTime now) {
        if (now.isAfter(validUntil)) {
            return PassResult.EXPIRED;
        }
        if (now.isBefore(validFrom)) {
            return PassResult.NOT_VALID_NOW;
        }
        if (!getPassType().getDayCategory().isValidOn(now.toLocalDate())) {
            return PassResult.NOT_VALID_NOW;
        }
        return PassResult.ALLOWED;
    }

    // Облік підйомів не ведеться
    @Override
    public void charge() {
    }
}
