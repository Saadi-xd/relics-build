package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

/** Shadow ultimate – become invisible and resistant for 8s, then burst out. */
public final class ShadowRealmUltimate extends ActiveAbility {

    public ShadowRealmUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "SHADOW_REALM"; }
    @Override public String getDisplayName() { return "&8☽ Shadow Realm"; }
    @Override public String getDescription() { return "Become invisible and resistant for 8 seconds, then burst out."; }

    @Override
    public void execute(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 160, 0, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,   160, 4, true, false));
        player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED,        160, 1, true, false));

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.SMOKE, loc.clone().add(0,1,0), 150, 1, 1, 1, 0.05);
        loc.getWorld().playSound(loc, Sound.ENTITY_ENDERMAN_SCREAM, 2f, 0.5f);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            Location pl = player.getLocation();
            for (Entity e : player.getWorld().getNearbyEntities(pl, 5, 3, 5)) {
                if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
                le.damage(14.0, player);
                le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, 60, 0, true, true));
            }
            pl.getWorld().spawnParticle(Particle.LARGE_SMOKE, pl.clone().add(0,1,0), 200, 2, 2, 2, 0.1);
            pl.getWorld().playSound(pl, Sound.ENTITY_WITHER_SPAWN, 1f, 1.5f);
            Logger.sendActionBar(player, "&8☽ Emerged from the Shadow Realm!");
        }, 160L);

        Logger.sendActionBar(player, "&8☽ Entering Shadow Realm…");
    }
}
