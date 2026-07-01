package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

/** Nature – roots all nearby enemies in place with cobwebs and slowness. */
public final class EntangleAbility extends ActiveAbility {

    public EntangleAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "ENTANGLE"; }
    @Override public String getDisplayName() { return "&2✿ Entangle"; }
    @Override public String getDescription() { return "Root all enemies within 8 blocks."; }

    @Override
    public void execute(Player player) {
        Location centre = player.getLocation();
        int rooted = 0;

        for (Entity e : player.getWorld().getNearbyEntities(centre, 8, 5, 8)) {
            if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
            if (e instanceof Player) continue;

            le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 10, true, true));
            le.addPotionEffect(new PotionEffect(PotionEffectType.WEAKNESS, 80, 1, true, true));

            Location feet = le.getLocation().getBlock().getLocation();
            if (feet.getBlock().getType().isAir()) {
                feet.getBlock().setType(Material.COBWEB);
                plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                    if (feet.getBlock().getType() == Material.COBWEB)
                        feet.getBlock().setType(Material.AIR);
                }, 80L);
            }

            centre.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                    le.getLocation().add(0, 1, 0), 10, 0.3, 0.5, 0.3, 0);
            rooted++;
        }

        centre.getWorld().spawnParticle(Particle.COMPOSTER, centre, 60, 4, 1, 4, 0);
        centre.getWorld().playSound(centre, Sound.BLOCK_GRASS_PLACE, 2f, 0.5f);
        centre.getWorld().playSound(centre, Sound.ENTITY_SPIDER_AMBIENT, 1f, 0.7f);

        Logger.sendActionBar(player, "&2✿ Entangled &a" + rooted + "&2 enemies!");
    }
}
