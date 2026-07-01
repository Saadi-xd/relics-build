package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

/** Storm ultimate – rains 20 lightning bolts across a wide area. */
public final class LightningStormUltimate extends ActiveAbility {

    public LightningStormUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "LIGHTNING_STORM"; }
    @Override public String getDisplayName() { return "&e⚡ Lightning Storm"; }
    @Override public String getDescription() { return "Rain 20 lightning bolts across a wide area."; }

    @Override
    public void execute(Player player) {
        Location centre = player.getLocation();
        new BukkitRunnable() {
            int count = 0;
            @Override public void run() {
                if (count++ >= 20) { cancel(); return; }
                double angle = Math.random() * Math.PI * 2;
                double dist  = Math.random() * 20;
                Location loc = centre.clone().add(Math.cos(angle)*dist, 0, Math.sin(angle)*dist);
                loc.getWorld().strikeLightning(loc);
            }
        }.runTaskTimer(plugin, 0L, 3L);
        Logger.sendActionBar(player, "&e⚡ Lightning Storm unleashed!");
    }
}
