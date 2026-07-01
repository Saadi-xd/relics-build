package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Wind – permanent Slow Falling so the player drifts down safely. */
public final class SlowFallingPassive extends PassiveAbility {

    public SlowFallingPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "SLOW_FALLING"; }
    @Override public String getDisplayName() { return "&f🪂 Slow Falling"; }
    @Override public String getDescription() { return "You drift down gently and take no fall damage."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SLOW_FALLING, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.SLOW_FALLING);
    }
}
