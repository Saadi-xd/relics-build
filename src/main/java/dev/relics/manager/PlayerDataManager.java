package dev.relics.manager;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory cache backed by async DB I/O.
 * All reads are O(1) non-blocking. Writes flush to DB asynchronously.
 */
public final class PlayerDataManager {

    private final RelicsOfFate          plugin;
    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    public PlayerDataManager(RelicsOfFate plugin) {
        this.plugin = plugin;
    }

    public PlayerData getPlayer(UUID uuid)    { return cache.get(uuid); }
    public PlayerData getPlayer(Player p)     { return cache.get(p.getUniqueId()); }
    public boolean    isLoaded(UUID uuid)     { return cache.containsKey(uuid); }
    public Collection<PlayerData> allLoaded() { return cache.values(); }

    public CompletableFuture<PlayerData> loadOrCreate(Player player) {
        UUID uuid = player.getUniqueId();
        return CompletableFuture.supplyAsync(() -> {
            if (!plugin.getDatabaseManager().playerExists(uuid)) {
                PlayerData fresh = new PlayerData(uuid, player.getName());
                plugin.getDatabaseManager().savePlayer(fresh);
                return fresh;
            }
            PlayerData loaded = plugin.getDatabaseManager().loadPlayer(uuid);
            if (loaded == null) return new PlayerData(uuid, player.getName());
            loaded.setPlayerName(player.getName());
            return loaded;
        }).thenApply(data -> { cache.put(uuid, data); return data; });
    }

    public void unload(UUID uuid) {
        PlayerData data = cache.remove(uuid);
        if (data != null)
            CompletableFuture.runAsync(() -> plugin.getDatabaseManager().savePlayer(data));
    }

    public void assignRelic(PlayerData data, Relic relic) {
        data.setRelicId(relic.getId());
        data.getCooldowns().clear();
        saveAsync(data);
    }

    public void saveAsync(PlayerData data) {
        CompletableFuture.runAsync(() -> plugin.getDatabaseManager().savePlayer(data));
    }

    public void saveAll() {
        cache.values().forEach(plugin.getDatabaseManager()::savePlayer);
    }
}
