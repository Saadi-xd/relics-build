package dev.relics.config;

import dev.relics.RelicsOfFate;
import dev.relics.util.Logger;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

/** Loads and exposes all configuration values. Safe to reload at runtime. */
public final class ConfigManager {

    private final RelicsOfFate plugin;
    private FileConfiguration  config;
    private FileConfiguration  relicsConfig;

    public ConfigManager(RelicsOfFate plugin) { this.plugin = plugin; }

    // ── Load ──────────────────────────────────────────────────────────────────

    public void load() {
        plugin.saveDefaultConfig();
        saveIfAbsent("relics.yml");
        plugin.reloadConfig();
        config       = plugin.getConfig();
        relicsConfig = YamlConfiguration.loadConfiguration(
                new File(plugin.getDataFolder(), "relics.yml"));
        Logger.info("&aConfiguration loaded.");
    }

    private void saveIfAbsent(String name) {
        File f = new File(plugin.getDataFolder(), name);
        if (!f.exists()) plugin.saveResource(name, false);
    }

    // ── Accessors ─────────────────────────────────────────────────────────────

    public FileConfiguration getConfig()       { return config; }
    public FileConfiguration getRelicsConfig() { return relicsConfig; }

    public boolean isDebug() { return config.getBoolean("debug", false); }

    public String getPrefix() {
        return config.getString("messages.prefix", "&8[&6Relics&8] &r");
    }

    public String getDatabaseFile() { return config.getString("database.file", "relics.db"); }

    public boolean isFirstJoinEnabled()  { return config.getBoolean("first-join.enabled", true); }
    public int     getFadeTicks()        { return config.getInt("first-join.fade-ticks", 40); }
    public int     getTitleStayTicks()   { return config.getInt("first-join.title-stay-ticks", 60); }
    public int     getRevealDelayTicks() { return config.getInt("first-join.reveal-delay-ticks", 100); }
    public int     getFireworkCount()    { return config.getInt("first-join.firework-count", 5); }
    public boolean isAnnounceOnJoin()    { return config.getBoolean("first-join.announce-to-server", true); }
    public String  getAnnounceFormat()   {
        return config.getString("first-join.announce-format",
                "&6⚡ &e{player} &6has awakened the &c{relic} &6Relic!");
    }

    public int getActiveCooldownSec()   { return config.getInt("cooldowns.active-seconds", 20); }
    public int getUltimateCooldownSec() { return config.getInt("cooldowns.ultimate-seconds", 90); }

    public Material getRelicItemMaterial() {
        Material m = Material.matchMaterial(config.getString("relic-item.material", "NETHER_STAR"));
        return m != null ? m : Material.NETHER_STAR;
    }
    public String  getRelicItemNameFormat() { return config.getString("relic-item.name-format", "&6&l✦ {relic} Relic"); }
    public boolean isRelicItemUnbreakable() { return config.getBoolean("relic-item.unbreakable", true); }
    public boolean isRelicItemGlow()        { return config.getBoolean("relic-item.glow", true); }

    public String getMessage(String key, String fallback) {
        return config.getString("messages." + key, fallback);
    }
}
