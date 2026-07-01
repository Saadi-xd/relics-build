package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Void / Shadow – permanent night vision via an infinite potion effect. */
public final class NightVisionPassive extends PassiveAbility {

    public NightVisionPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "NIGHT_VISION"; }
    @Override public String getDisplayName() { return "&5👁 Night Vision"; }
    @Override public String getDescription() { return "See perfectly in the dark at all times."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.NIGHT_VISION, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.NIGHT_VISION);
    }
}
