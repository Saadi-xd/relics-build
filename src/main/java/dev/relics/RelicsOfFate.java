package dev.relics;

import dev.relics.ability.AbilityRegistry;
import dev.relics.command.RelicCommandHandler;
import dev.relics.config.ConfigManager;
import dev.relics.database.DatabaseManager;
import dev.relics.listener.PassiveEventListener;
import dev.relics.listener.PlayerListener;
import dev.relics.listener.RelicItemListener;
import dev.relics.listener.RelicProtectionListener;
import dev.relics.manager.PlayerDataManager;
import dev.relics.manager.RelicManager;
import dev.relics.placeholder.RelicPlaceholderExpansion;
import dev.relics.util.Logger;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Main entry point for Relics of Fate.
 *
 * <p>Simplified architecture: no leveling, no weaknesses, no shrines.
 * Players get a random relic on first join with a physical relic item used
 * to trigger active/ultimate abilities. Passives are always-on buffs.
 */
public final class RelicsOfFate extends JavaPlugin {

    private static RelicsOfFate instance;

    private ConfigManager     configManager;
    private DatabaseManager   databaseManager;
    private RelicManager      relicManager;
    private PlayerDataManager playerDataManager;
    private AbilityRegistry   abilityRegistry;

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @Override
    public void onEnable() {
        instance = this;
        long start = System.currentTimeMillis();

        Logger.info("&6━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        Logger.info("&e  Relics of Fate  &6v" + getDescription().getVersion());
        Logger.info("&6━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");

        // 1. Configuration
        configManager = new ConfigManager(this);
        configManager.load();

        // 2. Database
        databaseManager = new DatabaseManager(this);
        if (!databaseManager.connect()) {
            Logger.severe("Database connection failed – disabling plugin.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        databaseManager.createTables();

        // 3. Core managers (relics & abilities before player data)
        relicManager       = new RelicManager(this);
        abilityRegistry    = new AbilityRegistry(this);
        playerDataManager  = new PlayerDataManager(this);

        // 4. Listeners
        registerListeners();

        // 5. Commands
        RelicCommandHandler cmd = new RelicCommandHandler(this);
        getCommand("relic").setExecutor(cmd);
        getCommand("relic").setTabCompleter(cmd);

        // 6. Optional integrations
        hookPlaceholderAPI();

        long elapsed = System.currentTimeMillis() - start;
        Logger.info("&aPlugin enabled in &e" + elapsed + "ms&a with &e"
                + relicManager.getCount() + " &arelics loaded.");
        Logger.info("&6━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    @Override
    public void onDisable() {
        Logger.info("Saving player data and shutting down…");

        if (playerDataManager != null) {
            playerDataManager.saveAll();
        }
        if (databaseManager != null) {
            databaseManager.disconnect();
        }

        Logger.info("Relics of Fate disabled. Goodbye!");
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private void registerListeners() {
        var pm = getServer().getPluginManager();
        pm.registerEvents(new PlayerListener(this),           this);
        pm.registerEvents(new RelicItemListener(this),        this);
        pm.registerEvents(new PassiveEventListener(this),     this);
        pm.registerEvents(new RelicProtectionListener(this),  this);
    }

    private void hookPlaceholderAPI() {
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new RelicPlaceholderExpansion(this).register();
            Logger.info("&aPlaceholderAPI hooked successfully.");
        } else {
            Logger.info("&ePlaceholderAPI not found – placeholders disabled.");
        }
    }

    // ── Static accessor ───────────────────────────────────────────────────────

    public static RelicsOfFate getInstance() { return instance; }

    // ── Getters ───────────────────────────────────────────────────────────────

    public ConfigManager     getConfigManager()     { return configManager; }
    public DatabaseManager   getDatabaseManager()   { return databaseManager; }
    public RelicManager      getRelicManager()      { return relicManager; }
    public PlayerDataManager getPlayerDataManager() { return playerDataManager; }
    public AbilityRegistry   getAbilityRegistry()   { return abilityRegistry; }
}
