package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/** Earth ultimate – massive earthquake, hurls everything 20 blocks away. */
public final class TectonicShiftUltimate extends ActiveAbility {

    public TectonicShiftUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "TECTONIC_SHIFT"; }
    @Override public String getDisplayName() { return "&2⚒ Tectonic Shift"; }
    @Override public String getDescription() { return "Trigger a massive earthquake, hurling everything 20 blocks away."; }

    @Override
    public void execute(Player player) {
        Location loc = player.getLocation();
        for (Entity e : player.getWorld().getNearbyEntities(loc, 20, 10, 20)) {
            if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
            Vector kb = le.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(3).setY(1.5);
            le.setVelocity(kb);
            le.damage(15.0, player);
        }
        new BukkitRunnable() {
            int w = 1;
            @Override public void run() {
                if (w > 5) { cancel(); return; }
                double r = w * 4.0;
                for (int d = 0; d < 360; d += 10) {
                    double rad = Math.toRadians(d);
                    Location ring = loc.clone().add(r * Math.cos(rad), 0, r * Math.sin(rad));
                    ring.getWorld().spawnParticle(Particle.BLOCK, ring, 5, 0, 0.5, 0, 0.05, Material.DIRT.createBlockData());
                }
                loc.getWorld().playSound(loc, Sound.ENTITY_RAVAGER_ROAR, 2f, 0.4f);
                w++;
            }
        }.runTaskTimer(plugin, 0L, 4L);
        Logger.sendActionBar(player, "&2⚒ Tectonic Shift – the earth tears apart!");
    }
}
