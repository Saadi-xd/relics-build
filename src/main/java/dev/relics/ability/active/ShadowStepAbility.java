package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

import java.util.Comparator;
import java.util.Optional;

/** Shadow – vanishes and dashes behind the nearest hostile within 15 blocks. */
public final class ShadowStepAbility extends ActiveAbility {

    public ShadowStepAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "SHADOW_STEP"; }
    @Override public String getDisplayName() { return "&8☽ Shadow Step"; }
    @Override public String getDescription() { return "Dash behind the nearest enemy within 15 blocks."; }

    @Override
    public void execute(Player player) {
        Optional<Entity> target = player.getWorld()
                .getNearbyEntities(player.getLocation(), 15, 10, 15).stream()
                .filter(e -> e instanceof Monster && !e.equals(player))
                .min(Comparator.comparingDouble(e -> e.getLocation().distanceSquared(player.getLocation())));

        if (target.isEmpty()) {
            Logger.send(player, "&8No target nearby.");
            return;
        }

        Entity enemy = target.get();
        Location behind = enemy.getLocation().clone().subtract(
                enemy.getLocation().getDirection().multiply(1.5));
        behind.setY(enemy.getLocation().getY());
        behind.setYaw(enemy.getLocation().getYaw() + 180);
        behind.setPitch(0);

        player.getWorld().spawnParticle(Particle.SMOKE, player.getLocation(), 30, 0.3, 0.5, 0.3, 0.05);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.5f);

        player.teleport(behind);

        player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 20, 0, true, false));
        behind.getWorld().spawnParticle(Particle.SMOKE, behind, 40, 0.3, 0.5, 0.3, 0.05);
        behind.getWorld().playSound(behind, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.5f);

        Logger.sendActionBar(player, "&8☽ Shadow Step!");
    }
}
