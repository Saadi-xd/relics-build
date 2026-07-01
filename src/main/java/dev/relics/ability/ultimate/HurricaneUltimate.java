package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/** Wind ultimate – summon a hurricane that flings everyone skyward. */
public final class HurricaneUltimate extends ActiveAbility {

    public HurricaneUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "HURRICANE"; }
    @Override public String getDisplayName() { return "&f🌪 Hurricane"; }
    @Override public String getDescription() { return "Summon a hurricane that flings everyone skyward."; }

    @Override
    public void execute(Player player) {
        Location centre = player.getLocation();
        new BukkitRunnable() {
            double angle = 0;
            int    tick  = 0;
            @Override public void run() {
                if (tick++ >= 100) { cancel(); return; }
                double r = 2 + tick * 0.2;
                for (int i = 0; i < 12; i++) {
                    double a = angle + i * (Math.PI * 2 / 12);
                    double x = centre.getX() + r * Math.cos(a);
                    double z = centre.getZ() + r * Math.sin(a);
                    centre.getWorld().spawnParticle(Particle.CLOUD,
                            new Location(centre.getWorld(), x, centre.getY() + tick * 0.1, z),
                            1, 0, 0, 0, 0);
                }
                angle += 0.3;

                if (tick % 3 == 0) {
                    for (Entity e : centre.getWorld().getNearbyEntities(centre, r+2, 10, r+2)) {
                        if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
                        le.setVelocity(new Vector(
                                (Math.random()-0.5)*1.5, 0.5 + tick * 0.015, (Math.random()-0.5)*1.5));
                        le.damage(3.0, player);
                    }
                }
                if (tick % 20 == 0)
                    centre.getWorld().playSound(centre, Sound.ENTITY_ENDER_DRAGON_FLAP, 1.5f, 1.2f);
            }
        }.runTaskTimer(plugin, 0L, 1L);
        Logger.sendActionBar(player, "&f🌪 Hurricane! None can stand before you!");
    }
}
