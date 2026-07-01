package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/** Void ultimate – pulls all nearby entities in, then blasts them away. */
public final class BlackHoleUltimate extends ActiveAbility {

    public BlackHoleUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "BLACK_HOLE"; }
    @Override public String getDisplayName() { return "&5🌀 Black Hole"; }
    @Override public String getDescription() { return "Pull all nearby entities in, then blast them away."; }

    @Override
    public void execute(Player player) {
        Location centre = player.getLocation();
        new BukkitRunnable() {
            int tick = 0;
            @Override public void run() {
                if (tick++ >= 40) {
                    for (Entity e : centre.getWorld().getNearbyEntities(centre, 10, 8, 10)) {
                        if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
                        Vector away = le.getLocation().toVector().subtract(centre.toVector()).normalize().multiply(3).setY(1);
                        le.setVelocity(away);
                        le.damage(18.0, player);
                    }
                    centre.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, centre, 5, 3, 3, 3, 0);
                    centre.getWorld().playSound(centre, Sound.ENTITY_GENERIC_EXPLODE, 3f, 0.3f);
                    cancel();
                    return;
                }
                for (Entity e : centre.getWorld().getNearbyEntities(centre, 15, 10, 15)) {
                    if (!(e instanceof LivingEntity) || e.equals(player)) continue;
                    Vector pull = centre.toVector().subtract(e.getLocation().toVector()).normalize().multiply(0.8);
                    e.setVelocity(pull);
                }
                centre.getWorld().spawnParticle(Particle.PORTAL, centre, 80, 5, 3, 5, 0.5);
                centre.getWorld().playSound(centre, Sound.BLOCK_PORTAL_AMBIENT, 0.5f, 0.3f);
            }
        }.runTaskTimer(plugin, 0L, 1L);
        Logger.sendActionBar(player, "&5🌀 Black Hole!");
    }
}
