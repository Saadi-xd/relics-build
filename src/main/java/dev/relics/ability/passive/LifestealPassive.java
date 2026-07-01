package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;

/** Blood – heals 10% of melee damage dealt (handled in PassiveEventListener). */
public final class LifestealPassive extends PassiveAbility {

    public LifestealPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "LIFESTEAL"; }
    @Override public String getDisplayName() { return "&4♥ Lifesteal"; }
    @Override public String getDescription() { return "Heal for 10% of melee damage dealt."; }

    @Override public void apply(Player player)  { /* event-driven */ }
    @Override public void remove(Player player) { }
}
