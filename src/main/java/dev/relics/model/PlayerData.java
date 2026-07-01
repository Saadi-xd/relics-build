package dev.relics.model;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * All persisted data for one player.
 * Simplified: just which relic they have and ability cooldowns.
 * No XP, no levels, no weaknesses, no shrines.
 */
public final class PlayerData {

    private final UUID   uuid;
    private String       playerName;
    private String       relicId;

    /** ability-id ("active" / "ultimate") -> expiry epoch-ms */
    private final Map<String, Long> cooldowns = new HashMap<>();

    public PlayerData(UUID uuid, String playerName) {
        this.uuid       = uuid;
        this.playerName = playerName;
    }

    // ── Cooldowns ─────────────────────────────────────────────────────────────

    public boolean isOnCooldown(String key) {
        Long exp = cooldowns.get(key);
        return exp != null && exp > System.currentTimeMillis();
    }

    public long remainingCooldownMs(String key) {
        Long exp = cooldowns.get(key);
        return exp == null ? 0 : Math.max(0, exp - System.currentTimeMillis());
    }

    public long remainingCooldownSec(String key) {
        long ms = remainingCooldownMs(key);
        return ms / 1000 + (ms % 1000 > 0 ? 1 : 0);
    }

    public void setCooldown(String key, long durationMs) {
        cooldowns.put(key, System.currentTimeMillis() + durationMs);
    }

    public void clearCooldown(String key) { cooldowns.remove(key); }

    // ── Getters / setters ─────────────────────────────────────────────────────

    public UUID   getUuid()       { return uuid; }
    public String getPlayerName() { return playerName; }
    public void   setPlayerName(String n) { this.playerName = n; }

    public String getRelicId()          { return relicId; }
    public void   setRelicId(String id) { this.relicId = id; }

    public Map<String, Long> getCooldowns() { return cooldowns; }
}
