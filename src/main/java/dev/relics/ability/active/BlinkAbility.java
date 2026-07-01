package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.Player;

/** Void – teleports the player forward up to 20 blocks through clear space. */
public final class BlinkAbility extends ActiveAbility {

    public BlinkAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "BLINK"; }
    @Override public String getDisplayName() { return "&5✦ Blink"; }
    @Override public String getDescription() { return "Teleport forward up to 20 blocks."; }

    @Override
    public void execute(Player player) {
        Location origin = player.getLocation().clone();
        Location dest   = safeDest(player, 20);

        origin.getWorld().spawnParticle(Particle.PORTAL, origin, 60, 0.3, 1, 0.3, 0.1);
        origin.getWorld().playSound(origin, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 1.2f);

        player.teleport(dest);

        dest.getWorld().spawnParticle(Particle.PORTAL,         dest, 80, 0.5, 1, 0.5, 0.2);
        dest.getWorld().spawnParticle(Particle.REVERSE_PORTAL, dest, 30, 0.3, 1, 0.3, 0.05);
        dest.getWorld().playSound(dest, Sound.ENTITY_ENDERMAN_TELEPORT, 1f, 0.8f);

        Logger.sendActionBar(player, "&5✦ Blink!");
    }

    private Location safeDest(Player player, int range) {
        var dir  = player.getLocation().getDirection().setY(0).normalize();
        Location best = player.getLocation();
        for (int i = 1; i <= range; i++) {
            Location check = player.getLocation().clone().add(dir.clone().multiply(i));
            if (!check.getBlock().isPassable()) break;
            if (!check.clone().add(0, 1, 0).getBlock().isPassable()) break;
            best = check;
        }
        best.setYaw(player.getLocation().getYaw());
        best.setPitch(player.getLocation().getPitch());
        return best;
    }
}
