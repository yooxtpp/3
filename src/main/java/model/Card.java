package main.java.model;

import java.time.LocalDateTime;

public abstract class Card {

    private final String id;
    private final PassType passType;
    private boolean blocked;
    private String blockReason;

    public Card(String id, PassType passType) {
        this.id = id;
        this.passType = passType;
    }

    public final PassResult check(LocalDateTime now) {
        if (blocked) {
            return PassResult.BLOCKED;
        }
        return checkValidity(now);
    }

    protected abstract PassResult checkValidity(LocalDateTime now);

    public abstract void charge();

    public void block(String reason) {
        this.blocked = true;
        this.blockReason = reason;
    }

    public String getId() {
        return id;
    }

    public PassType getPassType() {
        return passType;
    }

    public boolean isBlocked() {
        return blocked;
    }

    public String getBlockReason() {
        return blockReason;
    }
}
