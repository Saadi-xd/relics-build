package dev.relics.ability;

import dev.relics.RelicsOfFate;
import org.bukkit.entity.Player;

/** Base for all player-triggered active and ultimate abilities. */
public abstract class ActiveAbility {

    protected final RelicsOfFate plugin;

    protected ActiveAbility(RelicsOfFate plugin) { this.plugin = plugin; }

    public abstract String getId();
    public abstract String getDisplayName();
    public abstract String getDescription();

    /** Execute the ability. Called on the main thread after cooldown check. */
    public abstract void execute(Player player);
}
