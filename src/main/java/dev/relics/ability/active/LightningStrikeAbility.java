package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/** Storm – calls three sequential lightning bolts at the cursor (max 30 blocks). */
public final class LightningStrikeAbility extends ActiveAbility {

    public LightningStrikeAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "LIGHTNING_STRIKE"; }
    @Override public String getDisplayName() { return "&e⚡ Lightning Strike"; }
    @Override public String getDescription() { return "Call lightning down on your target (30 blocks)."; }

    @Override
    public void execute(Player player) {
        Location target = raycastTarget(player, 30);

        new BukkitRunnable() {
            int i = 0;
            @Override public void run() {
                if (i >= 3) { cancel(); return; }
                double ox = (Math.random() - 0.5) * 2.0;
                double oz = (Math.random() - 0.5) * 2.0;
                Location loc = target.clone().add(ox, 0, oz);
                loc.getWorld().strikeLightning(loc);
                loc.getWorld().spawnParticle(Particle.ELECTRIC_SPARK, loc, 50, 1, 2, 1, 0.1);
                loc.getWorld().playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.5f, 0.8f);
                i++;
            }
        }.runTaskTimer(plugin, 0L, 5L);

        Logger.sendActionBar(player, "&e⚡ Lightning Strike!");
    }

    private Location raycastTarget(Player p, int range) {
        Location eye = p.getEyeLocation();
        var dir = eye.getDirection().normalize();
        for (int i = 1; i <= range; i++) {
            Location check = eye.clone().add(dir.clone().multiply(i));
            if (!check.getBlock().isPassable()) return check;
        }
        return eye.clone().add(dir.multiply(range));
    }
}
