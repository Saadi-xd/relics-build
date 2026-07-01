package dev.relics.ability;

import dev.relics.RelicsOfFate;
import org.bukkit.entity.Player;

/** Base for always-on passive abilities. */
public abstract class PassiveAbility {

    protected final RelicsOfFate plugin;

    protected PassiveAbility(RelicsOfFate plugin) { this.plugin = plugin; }

    public abstract String getId();
    public abstract String getDisplayName();
    public abstract String getDescription();

    /** Apply the passive to the player. Called on main thread at login/relic-assign. */
    public abstract void apply(Player player);

    /** Remove the passive from the player. Called on main thread at logout/relic-change. */
    public abstract void remove(Player player);
}
