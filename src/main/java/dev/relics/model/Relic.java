package dev.relics.model;

import org.bukkit.ChatColor;
import org.bukkit.Material;

import java.util.List;

/**
 * Immutable relic definition loaded from relics.yml.
 * Simplified: no weaknesses, no leveling — just passives + active + ultimate.
 *
 * <p>Every relic grants exactly two always-on passive abilities (see
 * {@link #getPassiveIds()}), one active ability (triggered by right-click)
 * and one ultimate ability (triggered by sneak + right-click).
 */
public final class Relic {

    private final String       id;
    private final String       name;
    private final ChatColor    color;
    private final Material     icon;
    private final List<String> lore;
    private final List<String> passiveIds;
    private final String       activeId;
    private final String       ultimateId;
    private final String       particleTheme;

    public Relic(String id, String name, ChatColor color, Material icon,
                 List<String> lore, List<String> passiveIds, String activeId,
                 String ultimateId, String particleTheme) {
        this.id            = id;
        this.name          = name;
        this.color         = color;
        this.icon          = icon;
        this.lore          = List.copyOf(lore);
        this.passiveIds    = List.copyOf(passiveIds);
        this.activeId      = activeId;
        this.ultimateId    = ultimateId;
        this.particleTheme = particleTheme;
    }

    /** Colourised bold display name, e.g. "&e&lStorm". */
    public String getColoredName() {
        return color + "" + ChatColor.BOLD + name;
    }

    public String       getId()            { return id; }
    public String       getName()          { return name; }
    public ChatColor    getColor()         { return color; }
    public Material     getIcon()          { return icon; }
    public List<String> getLore()          { return lore; }

    /** All passive ability IDs granted by this relic (normally 2). */
    public List<String> getPassiveIds()    { return passiveIds; }

    /** Whether this relic grants the given passive ability ID. */
    public boolean hasPassive(String passiveId) {
        return passiveId != null && passiveIds.contains(passiveId);
    }

    /**
     * @deprecated kept for backwards compatibility with anything that only
     * expects a single passive; returns the first configured passive, or
     * {@code null} if none are configured.
     */
    @Deprecated
    public String getPassiveId() { return passiveIds.isEmpty() ? null : passiveIds.get(0); }

    public String       getActiveId()      { return activeId; }
    public String       getUltimateId()    { return ultimateId; }
    public String       getParticleTheme() { return particleTheme; }
}
