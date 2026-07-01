package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

/** Inferno ultimate – ignite and damage every entity within 15 blocks. */
public final class InfernoWaveUltimate extends ActiveAbility {

    public InfernoWaveUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "INFERNO_WAVE"; }
    @Override public String getDisplayName() { return "&c🔥 Inferno Wave"; }
    @Override public String getDescription() { return "Ignite and damage all entities within 15 blocks."; }

    @Override
    public void execute(Player player) {
        Location loc = player.getLocation();
        for (Entity e : player.getWorld().getNearbyEntities(loc, 15, 8, 15)) {
            if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
            le.setFireTicks(200);
            le.damage(20.0, player);
        }
        loc.getWorld().spawnParticle(Particle.FLAME, loc.clone().add(0,1,0), 300, 8, 1, 8, 0.3);
        loc.getWorld().spawnParticle(Particle.LAVA,  loc.clone().add(0,1,0),  50, 5, 1, 5, 0.1);
        loc.getWorld().playSound(loc, Sound.ENTITY_BLAZE_DEATH, 3f, 0.6f);
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 200, 2, true, true));
        Logger.sendActionBar(player, "&c🔥 Inferno Wave!");
    }
}
