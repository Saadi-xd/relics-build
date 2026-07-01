package dev.relics.placeholder;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.jetbrains.annotations.NotNull;

/**
 * Provides placeholders for use in other plugins.
 * Supported: %relics_name%, %relics_name_colored%,
 * %relics_cooldown_active%, %relics_cooldown_ultimate%
 */
public final class RelicPlaceholderExpansion extends PlaceholderExpansion {

    private final RelicsOfFate plugin;

    public RelicPlaceholderExpansion(RelicsOfFate plugin) { this.plugin = plugin; }

    @Override public @NotNull String getIdentifier() { return "relics"; }
    @Override public @NotNull String getAuthor()     { return "RelicsTeam"; }
    @Override public @NotNull String getVersion()    { return plugin.getDescription().getVersion(); }
    @Override public boolean persist()                { return true; }

    @Override
    public String onPlaceholderRequest(org.bukkit.entity.Player player, @NotNull String params) {
        if (player == null) return "";

        PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
        if (data == null) return "";

        return switch (params.toLowerCase()) {
            case "name" -> {
                Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
                yield relic != null ? relic.getName() : "None";
            }
            case "name_colored" -> {
                Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
                yield relic != null ? relic.getColoredName() : "&7None";
            }
            case "cooldown_active"   -> String.valueOf(data.remainingCooldownSec("active"));
            case "cooldown_ultimate" -> String.valueOf(data.remainingCooldownSec("ultimate"));
            default -> null;
        };
    }
}
