package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

/**
 * Phoenix – sacrifice half current HP to ignite all nearby enemies
 * and gain Fire Resistance + Regeneration for 10 seconds.
 */
public final class RebirthFlameAbility extends ActiveAbility {

    public RebirthFlameAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "REBIRTH_FLAME"; }
    @Override public String getDisplayName() { return "&6🔥 Rebirth Flame"; }
    @Override public String getDescription() { return "Sacrifice half your HP to ignite all nearby enemies. Gain fire resist & regen."; }

    @Override
    public void execute(Player player) {
        if (player.getHealth() < 4) {
            Logger.send(player, "&cNot enough health to use Rebirth Flame.");
            return;
        }

        player.setHealth(Math.max(1, player.getHealth() - (player.getHealth() * 0.5)));

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.FLAME,        loc.clone().add(0, 1, 0), 150, 2, 1, 2, 0.2);
        loc.getWorld().spawnParticle(Particle.LARGE_SMOKE,  loc.clone().add(0, 1, 0),  50, 1, 1, 1, 0.05);
        loc.getWorld().spawnParticle(Particle.LAVA,         loc.clone().add(0, 1, 0),  30, 1, 0.5, 1, 0);
        loc.getWorld().playSound(loc, Sound.ENTITY_BLAZE_DEATH, 2f, 0.8f);

        for (Entity e : player.getWorld().getNearbyEntities(loc, 8, 5, 8)) {
            if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
            le.setFireTicks(120);
            le.damage(6.0, player);
            le.getWorld().spawnParticle(Particle.FLAME, le.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.1);
        }

        player.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 200, 0, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION,    200, 1, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,            80, 1, true, true));

        Logger.sendActionBar(player, "&6🔥 Rebirth Flame! Arise from the ashes!");
    }
}
