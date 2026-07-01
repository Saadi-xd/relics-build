package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Inferno / Earth – permanent Resistance I, a thick hide of flame-forged stone. */
public final class ResistanceBoostPassive extends PassiveAbility {

    public ResistanceBoostPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "RESISTANCE_BOOST"; }
    @Override public String getDisplayName() { return "&7⛨ Thick Hide"; }
    @Override public String getDescription() { return "You take slightly less damage at all times. Resistance I."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.RESISTANCE, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.RESISTANCE);
    }
}
