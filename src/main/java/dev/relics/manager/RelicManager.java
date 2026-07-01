package dev.relics.manager;

import dev.relics.RelicsOfFate;
import dev.relics.model.Relic;
import dev.relics.util.Logger;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.*;

/** Loads all relics from relics.yml and provides lookup/random-pick methods. */
public final class RelicManager {

    private final RelicsOfFate       plugin;
    private final Map<String, Relic> relics = new LinkedHashMap<>();
    private final Random             rng    = new Random();

    public RelicManager(RelicsOfFate plugin) {
        this.plugin = plugin;
        load();
    }

    public void load() {
        relics.clear();
        ConfigurationSection sec =
                plugin.getConfigManager().getRelicsConfig().getConfigurationSection("relics");
        if (sec == null) { Logger.warn("relics.yml has no 'relics' section!"); return; }

        for (String key : sec.getKeys(false)) {
            ConfigurationSection def = sec.getConfigurationSection(key);
            if (def == null) continue;
            try {
                relics.put(key.toLowerCase(), build(key.toLowerCase(), def));
            } catch (Exception e) {
                Logger.warn("Failed to load relic '" + key + "': " + e.getMessage());
            }
        }
        Logger.info("&aLoaded &e" + relics.size() + " &arelics.");
    }

    private Relic build(String id, ConfigurationSection d) {
        String name      = d.getString("name", cap(id));
        ChatColor color  = chatColor(d.getString("color", "WHITE"));
        Material icon    = material(d.getString("icon",  "NETHER_STAR"));
        List<String> lore = d.getStringList("lore");
        List<String> passives = readPassives(d);
        String active    = d.getString("active",   "NONE");
        String ultimate  = d.getString("ultimate", "NONE");
        String particleTheme = d.getString("particle-theme", "DEFAULT");

        return new Relic(id, name, color, icon, lore, passives, active, ultimate, particleTheme);
    }

    /**
     * Reads the relic's passives. Supports the current "passives" list format
     * ({@code passives: [ID_ONE, ID_TWO]}) and falls back to the legacy
     * single "passive" string for older relics.yml files, so old configs
     * don't break on update.
     */
    private List<String> readPassives(ConfigurationSection d) {
        if (d.isList("passives")) {
            List<String> list = d.getStringList("passives");
            if (!list.isEmpty()) return list;
        }
        String legacy = d.getString("passive");
        if (legacy != null && !legacy.isBlank()) {
            return List.of(legacy);
        }
        return List.of();
    }

    public Relic getRelic(String id) {
        return id == null ? null : relics.get(id.toLowerCase());
    }

    public Collection<Relic> getAll()  { return Collections.unmodifiableCollection(relics.values()); }
    public Set<String>       getIds()  { return Collections.unmodifiableSet(relics.keySet()); }
    public int               getCount(){ return relics.size(); }

    public Relic getRandomRelic() {
        if (relics.isEmpty()) throw new IllegalStateException("No relics loaded!");
        List<Relic> list = new ArrayList<>(relics.values());
        return list.get(rng.nextInt(list.size()));
    }

    private ChatColor chatColor(String s) {
        try { return ChatColor.valueOf(s.toUpperCase()); }
        catch (IllegalArgumentException e) { return ChatColor.WHITE; }
    }

    private Material material(String s) {
        Material m = Material.matchMaterial(s);
        return m != null ? m : Material.NETHER_STAR;
    }

    private String cap(String s) {
        return s.isEmpty() ? s :
                Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }
}
