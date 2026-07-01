package dev.relics.ability.passive;

import dev.relics.RelicsOfFate;
import dev.relics.ability.PassiveAbility;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Storm / Wind – permanent Speed I, always on your feet. */
public final class SpeedBoostPassive extends PassiveAbility {

    public SpeedBoostPassive(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "SPEED_BOOST"; }
    @Override public String getDisplayName() { return "&b➤ Swiftness"; }
    @Override public String getDescription() { return "You move faster at all times. Speed I."; }

    @Override
    public void apply(Player player) {
        player.addPotionEffect(new PotionEffect(
                PotionEffectType.SPEED, Integer.MAX_VALUE, 0, false, false));
    }

    @Override
    public void remove(Player player) {
        player.removePotionEffect(PotionEffectType.SPEED);
    }
}
