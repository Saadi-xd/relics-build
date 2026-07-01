package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Shadow – permanent Jump Boost I, for silent rooftop-to-rooftop leaps. */
public final class JumpBoostPassive extends PassiveAbility {

    public JumpBoostPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "JUMP_BOOST"; }
    @Override public String getDisplayName() { return "&8⬆ Silent Leap"; }
    @Override public String getDescription() { return "You jump higher at all times. Jump Boost I."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.JUMP_BOOST, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.JUMP_BOOST);
    }
}
