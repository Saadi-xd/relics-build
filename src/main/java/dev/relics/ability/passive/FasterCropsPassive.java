package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Nature – Haste I, makes farming and breaking crops faster. */
public final class FasterCropsPassive extends PassiveAbility {

    public FasterCropsPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "FASTER_CROPS"; }
    @Override public String getDisplayName() { return "&a🌿 Faster Crops"; }
    @Override public String getDescription() { return "Crops grow and break faster near you. Haste I."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.HASTE, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.HASTE);
    }
}
