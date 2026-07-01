package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

/** Frost ultimate – freeze every nearby entity solid for 5 seconds. */
public final class AbsoluteZeroUltimate extends ActiveAbility {

    public AbsoluteZeroUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "ABSOLUTE_ZERO"; }
    @Override public String getDisplayName() { return "&b❄ Absolute Zero"; }
    @Override public String getDescription() { return "Freeze every nearby entity solid for 5 seconds."; }

    @Override
    public void execute(Player player) {
        Location loc = player.getLocation();
        for (Entity e : player.getWorld().getNearbyEntities(loc, 12, 8, 12)) {
            if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
            le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 100, 255, true, false));
            le.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 100, 255, true, false));
            le.setFreezeTicks(le.getMaxFreezeTicks());
            le.damage(10.0, player);
        }
        loc.getWorld().spawnParticle(Particle.SNOWFLAKE, loc.clone().add(0,1,0), 500, 8, 2, 8, 0.1);
        loc.getWorld().playSound(loc, Sound.BLOCK_POWDER_SNOW_FALL, 3f, 0.3f);
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 1, true, true));
        Logger.sendActionBar(player, "&b❄ Absolute Zero!");
    }
}
