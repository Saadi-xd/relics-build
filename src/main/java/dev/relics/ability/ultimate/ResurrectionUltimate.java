package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Phoenix ultimate – the next time you would die, return with full HP instead. */
public final class ResurrectionUltimate extends ActiveAbility {

    public ResurrectionUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "RESURRECTION"; }
    @Override public String getDisplayName() { return "&6🔥 Resurrection"; }
    @Override public String getDescription() { return "The next time you would die, return with full HP instead."; }

    @Override
    public void execute(Player player) {
        player.setMetadata("phoenix_revival",
                new org.bukkit.metadata.FixedMetadataValue(plugin, true));

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.FLAME, loc.clone().add(0,1,0), 200, 2, 2, 2, 0.2);
        loc.getWorld().spawnParticle(Particle.LARGE_SMOKE, loc.clone().add(0,2,0), 50, 1, 1, 1, 0.05);
        loc.getWorld().playSound(loc, Sound.ENTITY_BLAZE_HURT, 2f, 0.6f);

        Logger.sendActionBar(player, "&6🔥 Resurrection ready – death cannot claim you!");
    }
}
