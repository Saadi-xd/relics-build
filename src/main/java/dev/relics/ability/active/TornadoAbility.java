package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/** Wind – spawns a tornado at the cursor that sucks in and launches enemies. */
public final class TornadoAbility extends ActiveAbility {

    public TornadoAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "TORNADO"; }
    @Override public String getDisplayName() { return "&f🌪 Tornado"; }
    @Override public String getDescription() { return "Summon a tornado that lifts and scatters enemies."; }

    @Override
    public void execute(Player player) {
        Location centre = player.getTargetBlockExact(25) != null
                ? player.getTargetBlockExact(25).getLocation().add(0.5, 0, 0.5)
                : player.getLocation().add(player.getLocation().getDirection().multiply(10));

        centre.getWorld().playSound(centre, Sound.ENTITY_ENDER_DRAGON_FLAP, 2f, 1.5f);

        new BukkitRunnable() {
            double angle = 0;
            int    tick  = 0;

            @Override public void run() {
                if (tick++ >= 60) { cancel(); return; }

                for (int h = 0; h < 8; h++) {
                    double a = angle + h * 0.4;
                    double r = 2.0 - h * 0.05;
                    double x = centre.getX() + r * Math.cos(a);
                    double z = centre.getZ() + r * Math.sin(a);
                    double y = centre.getY() + h * 0.5;
                    centre.getWorld().spawnParticle(Particle.CLOUD,
                            new Location(centre.getWorld(), x, y, z), 1, 0, 0, 0, 0);
                }
                angle += 0.5;

                if (tick % 5 == 0) {
                    for (Entity e : centre.getWorld().getNearbyEntities(centre, 4, 5, 4)) {
                        if (!(e instanceof LivingEntity) || e.equals(player)) continue;
                        if (e instanceof Player) continue;

                        Vector pull = centre.toVector().subtract(e.getLocation().toVector())
                                .normalize().multiply(0.6).setY(0.4);
                        e.setVelocity(pull);

                        if (tick >= 55) {
                            e.setVelocity(new Vector(
                                    (Math.random() - 0.5) * 2,
                                    2.0,
                                    (Math.random() - 0.5) * 2));
                            ((LivingEntity) e).damage(6.0, player);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 1L);

        Logger.sendActionBar(player, "&f🌪 Tornado summoned!");
    }
}
