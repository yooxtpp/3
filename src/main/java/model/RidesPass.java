package main.java.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RidesPass extends Card {

    private int ridesLeft;
    private final LocalDate expiryDate;

    public RidesPass(String id, PassType passType, int ridesLeft, LocalDate expiryDate) {
        super(id, passType);
        if (ridesLeft < 0) {
            throw new IllegalArgumentException("Кількість підйомів не може бути від'ємною");
        }
        this.ridesLeft = ridesLeft;
        this.expiryDate = expiryDate;
    }

    public int getRidesLeft() {
        return ridesLeft;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    @Override
    protected PassResult checkValidity(LocalDateTime now) {
        LocalDate today = now.toLocalDate();

        if (today.isAfter(expiryDate)) {
            return PassResult.EXPIRED;
        }
        if (!getPassType().getDayCategory().isValidOn(today)) {
            return PassResult.NOT_VALID_NOW;
        }
        if (ridesLeft <= 0) {
            return PassResult.NO_RIDES;
        }
        return PassResult.ALLOWED;
    }

    @Override
    public void charge() {
        if (ridesLeft <= 0) {
            throw new IllegalStateException("На картці не залишилось підйомів");
        }
        ridesLeft--;
    }
}
