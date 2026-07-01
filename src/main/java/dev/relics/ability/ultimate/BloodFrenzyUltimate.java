package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Blood ultimate – berserker state, Strength/Haste/Speed for 8s. */
public final class BloodFrenzyUltimate extends ActiveAbility {

    public BloodFrenzyUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "BLOOD_FRENZY"; }
    @Override public String getDisplayName() { return "&4♥ Blood Frenzy"; }
    @Override public String getDescription() { return "Berserker state – Strength, Haste and Speed for 8 seconds."; }

    @Override
    public void execute(Player player) {
        // Toned down from the original Strength IV / Haste III / Speed II
        // stack, which had no offensive drawback and out-scaled every other
        // relic's ultimate. Now roughly on par with Forest Guardian/Inferno
        // Wave: a real combat buff, not an "unkillable for 10s" button.
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,     160, 1, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.HASTE,        160, 1, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,        160, 0, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,   160, 0, true, true));
        player.setHealth(Math.min(player.getMaxHealth(), player.getHealth() + 4));

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.CRIT, loc.clone().add(0,1,0), 200, 1, 1, 1, 0.3);
        loc.getWorld().playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 1f, 0.5f);
        loc.getWorld().playSound(loc, Sound.ENTITY_RAVAGER_ROAR, 2f, 0.7f);

        Logger.sendActionBar(player, "&4♥ BLOOD FRENZY – nothing can stop you!");
    }
}
