package github.io.vv1sion.exEnderchest.cache;

import github.io.vv1sion.exEnderchest.model.EnderChestData;
import github.io.vv1sion.exEnderchest.storage.EnderChestStorage;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class EnderChestCache {

    private final EnderChestStorage storage;
    private final Map<UUID, EnderChestData> entries = new ConcurrentHashMap<>();

    public EnderChestCache(EnderChestStorage storage) {
        this.storage = storage;
    }

    public EnderChestData get(UUID playerId) {
        return entries.computeIfAbsent(playerId, storage::load);
    }

    public void put(UUID playerId, EnderChestData data) {
        storage.save(playerId, data);
        entries.put(playerId, data);
    }

    public void evict(UUID playerId) {
        entries.remove(playerId);
    }
}
