package github.io.vv1sion.exEnderchest.util;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.LongSupplier;

public final class Cooldown {

    private final LongSupplier durationMillis;
    private final Map<UUID, Long> lastUse = new ConcurrentHashMap<>();

    public Cooldown(LongSupplier durationMillis) {
        this.durationMillis = durationMillis;
    }

    public boolean isReady(UUID id) {
        return remainingMillis(id) == 0;
    }

    public void trigger(UUID id) {
        lastUse.put(id, System.currentTimeMillis());
    }

    public long remainingMillis(UUID id) {
        Long last = lastUse.get(id);
        if (last == null) {
            return 0;
        }
        return Math.max(0, durationMillis.getAsLong() - (System.currentTimeMillis() - last));
    }

    public long remainingSeconds(UUID id) {
        return (remainingMillis(id) + 999) / 1000;
    }

    public void clear(UUID id) {
        lastUse.remove(id);
    }
}
