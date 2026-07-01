package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;

/** Frost – fires a snowball-based projectile with frost particle trail. */
public final class IceSpikeAbility extends ActiveAbility {

    public IceSpikeAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "ICE_SPIKE"; }
    @Override public String getDisplayName() { return "&b❄ Ice Spike"; }
    @Override public String getDescription() { return "Hurl a frozen spike that slows enemies."; }

    @Override
    public void execute(Player player) {
        Snowball spike = player.launchProjectile(Snowball.class);
        spike.setVelocity(player.getLocation().getDirection().multiply(2.5));

        new BukkitRunnable() {
            int ticks = 0;
            @Override public void run() {
                if (!spike.isValid() || ticks++ > 60) { cancel(); return; }
                spike.getWorld().spawnParticle(Particle.SNOWFLAKE, spike.getLocation(), 5, 0.1, 0.1, 0.1, 0.01);
                spike.getWorld().spawnParticle(Particle.ITEM_SNOWBALL, spike.getLocation(), 3, 0.1, 0.1, 0.1, 0);
            }
        }.runTaskTimer(plugin, 0L, 1L);

        player.getWorld().playSound(player.getLocation(), Sound.BLOCK_GLASS_BREAK, 1f, 1.5f);
        Logger.sendActionBar(player, "&b❄ Ice Spike launched!");
    }
}
