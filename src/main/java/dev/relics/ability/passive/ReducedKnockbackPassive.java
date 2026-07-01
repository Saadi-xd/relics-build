package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;

/** Earth – halves knockback received (event-driven in PassiveEventListener). */
public final class ReducedKnockbackPassive extends PassiveAbility {

    public ReducedKnockbackPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "REDUCED_KNOCKBACK"; }
    @Override public String getDisplayName() { return "&2⚓ Reduced Knockback"; }
    @Override public String getDescription() { return "You are knocked back half as far."; }

    @Override public void apply(Player player)  { /* event-driven */ }
    @Override public void remove(Player player) { }
}
