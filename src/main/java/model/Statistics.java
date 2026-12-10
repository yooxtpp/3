package main.java.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

public class Statistics {
    private long allowedTotal = 0;
    private long deniedTotal = 0;
    private long unreadableTotal = 0;
    private final EnumMap<PassType, Long> allowedByType = new EnumMap<>(PassType.class);
    private final EnumMap<PassType, Long> deniedByType = new EnumMap<>(PassType.class);

    public Statistics() {
        for (PassType type : PassType.values()) {
            allowedByType.put(type, 0L);
            deniedByType.put(type, 0L);
        }
    }

    public void record(PassType passType, PassResult result) {
        if (result == PassResult.ALLOWED) {
            allowedByType.merge(passType, 1L, Long::sum);
            allowedTotal++;
        } else {
            deniedByType.merge(passType, 1L, Long::sum);
            deniedTotal++;
        }
    }

    public void recordUnreadable() {
        unreadableTotal++;
        deniedTotal++;
    }

    public Map<PassType, Long> getAllowedByType() {
        return Collections.unmodifiableMap(allowedByType);
    }

    public Map<PassType, Long> getDeniedByType() {
        return Collections.unmodifiableMap(deniedByType);
    }

    public long getUnreadableTotal() {
        return unreadableTotal;
    }

    public long getAllowedTotal() {
        return allowedTotal;
    }

    public long getDeniedTotal() {
        return deniedTotal;
    }

    public long getTotal() {
        return allowedTotal + deniedTotal;
    }
}
