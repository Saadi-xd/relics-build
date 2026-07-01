package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/** Earth – stomps the ground, sending shockwaves that knock back nearby enemies. */
public final class EarthquakeAbility extends ActiveAbility {

    public EarthquakeAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "EARTHQUAKE"; }
    @Override public String getDisplayName() { return "&2⚒ Earthquake"; }
    @Override public String getDescription() { return "Stomp the ground, knocking back and damaging enemies in 10 blocks."; }

    @Override
    public void execute(Player player) {
        Location ground = player.getLocation();

        new BukkitRunnable() {
            int wave = 1;
            @Override public void run() {
                if (wave > 3) { cancel(); return; }
                double radius = wave * 3.0;

                for (int deg = 0; deg < 360; deg += 15) {
                    double rad = Math.toRadians(deg);
                    double x = ground.getX() + radius * Math.cos(rad);
                    double z = ground.getZ() + radius * Math.sin(rad);
                    ground.getWorld().spawnParticle(Particle.BLOCK,
                            new Location(ground.getWorld(), x, ground.getY() + 0.1, z),
                            3, 0, 0.3, 0, 0.05, Material.DIRT.createBlockData());
                }

                ground.getWorld().playSound(ground, Sound.BLOCK_GRAVEL_FALL, 2f, 0.5f);

                for (Entity e : ground.getWorld().getNearbyEntities(ground, radius + 1, 3, radius + 1)) {
                    if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
                    if (e instanceof Player) continue;
                    le.damage(4.0, player);
                    Vector kb = le.getLocation().toVector()
                            .subtract(ground.toVector()).normalize().multiply(1.2).setY(0.6);
                    le.setVelocity(kb);
                }
                wave++;
            }
        }.runTaskTimer(plugin, 0L, 8L);

        ground.getWorld().playSound(ground, Sound.ENTITY_RAVAGER_ROAR, 2f, 0.6f);
        player.setVelocity(player.getVelocity().add(new Vector(0, 0.3, 0)));
        Logger.sendActionBar(player, "&2⚒ Earthquake!");
    }
}
