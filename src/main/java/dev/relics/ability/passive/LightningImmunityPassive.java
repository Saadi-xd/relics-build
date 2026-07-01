package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;

/**
 * Storm – grants immunity to lightning damage.
 * Actual cancellation happens in PassiveEventListener by checking the
 * player's relic passive id; this class just marks intent.
 */
public final class LightningImmunityPassive extends PassiveAbility {

    public LightningImmunityPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "LIGHTNING_IMMUNITY"; }
    @Override public String getDisplayName() { return "&e⚡ Lightning Immunity"; }
    @Override public String getDescription() { return "Lightning never harms you."; }

    @Override public void apply(Player player)  { /* handled via event cancellation */ }
    @Override public void remove(Player player) { /* nothing to remove */ }
}
