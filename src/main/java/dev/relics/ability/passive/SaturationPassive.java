package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;

/**
 * Frost / Nature / Phoenix – hunger never depletes.
 * Event-driven: actual cancellation happens in PassiveEventListener by
 * checking the player's relic passives on FoodLevelChangeEvent.
 */
public final class SaturationPassive extends PassiveAbility {

    public SaturationPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "SATURATION"; }
    @Override public String getDisplayName() { return "&6🍗 Never Hungry"; }
    @Override public String getDescription() { return "Your hunger never depletes."; }

    @Override public void apply(Player player)  { /* event-driven */ }
    @Override public void remove(Player player) { }
}
