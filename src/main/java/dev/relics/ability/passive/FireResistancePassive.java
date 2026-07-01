package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Inferno / Phoenix – permanent fire resistance. */
public final class FireResistancePassive extends PassiveAbility {

    public FireResistancePassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "FIRE_RESISTANCE"; }
    @Override public String getDisplayName() { return "&c🔥 Fire Resistance"; }
    @Override public String getDescription() { return "Fire and lava cannot harm you."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.FIRE_RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.FIRE_RESISTANCE);
    }
}
