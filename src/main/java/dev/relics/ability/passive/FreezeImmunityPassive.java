package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;

/** Frost – immune to powder snow freezing (handled in PassiveEventListener). */
public final class FreezeImmunityPassive extends PassiveAbility {

    public FreezeImmunityPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "FREEZE_IMMUNITY"; }
    @Override public String getDisplayName() { return "&b❄ Freeze Immunity"; }
    @Override public String getDescription() { return "Powder snow and freezing cannot slow you."; }

    @Override public void apply(Player player)  { /* event-driven */ }
    @Override public void remove(Player player) { }
}
