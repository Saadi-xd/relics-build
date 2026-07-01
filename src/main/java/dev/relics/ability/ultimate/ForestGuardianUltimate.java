package dev.relics.ability.ultimate;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.potion.*;

/** Nature ultimate – become a living tree, massive defence + regen for 10s. */
public final class ForestGuardianUltimate extends ActiveAbility {

    public ForestGuardianUltimate(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "FOREST_GUARDIAN"; }
    @Override public String getDisplayName() { return "&2🌿 Forest Guardian"; }
    @Override public String getDescription() { return "Become a living tree – massive defence and regen for 10 seconds."; }

    @Override
    public void execute(Player player) {
        player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE,   200, 4, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, 200, 3, true, true));
        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH,     200, 2, true, true));

        Location loc = player.getLocation();
        loc.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, loc.clone().add(0,1,0), 200, 2, 2, 2, 0.1);
        loc.getWorld().spawnParticle(Particle.COMPOSTER,      loc.clone().add(0,1,0), 100, 3, 1, 3, 0.05);
        loc.getWorld().playSound(loc, Sound.BLOCK_WOOD_PLACE, 3f, 0.3f);
        loc.getWorld().playSound(loc, Sound.ENTITY_ELDER_GUARDIAN_AMBIENT, 1f, 0.8f);

        Logger.sendActionBar(player, "&2🌿 Forest Guardian – immovable, unbreakable!");
    }
}
