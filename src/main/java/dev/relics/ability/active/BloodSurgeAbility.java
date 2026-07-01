package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.potion.*;

/** Blood – drains 4 HP from all nearby enemies and heals the caster. */
public final class BloodSurgeAbility extends ActiveAbility {

    public BloodSurgeAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "BLOOD_SURGE"; }
    @Override public String getDisplayName() { return "&4♥ Blood Surge"; }
    @Override public String getDescription() { return "Drain life from nearby enemies, healing yourself."; }

    @Override
    public void execute(Player player) {
        double totalHealed = 0;

        for (Entity e : player.getWorld().getNearbyEntities(player.getLocation(), 6, 4, 6)) {
            if (!(e instanceof LivingEntity le) || e.equals(player)) continue;
            if (e instanceof Player) continue;

            double drain = Math.min(4.0, le.getHealth());
            le.damage(drain, player);
            totalHealed += drain * 0.5;

            e.getWorld().spawnParticle(Particle.CRIT, e.getLocation().add(0, 1, 0), 20, 0.2, 0.5, 0.2, 0.1);
        }

        if (totalHealed > 0) {
            double newHp = Math.min(player.getMaxHealth(), player.getHealth() + totalHealed);
            player.setHealth(newHp);
        }

        player.getWorld().spawnParticle(Particle.CRIT, player.getLocation().add(0, 1, 0),
                80, 1, 1, 1, 0.15);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_PLAYER_HURT, 0.5f, 0.5f);
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_WITCH_DRINK, 1f, 1.2f);

        player.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 60, 0, true, true));

        Logger.sendActionBar(player, "&4♥ Blood Surge! Healed &c+"
                + String.format("%.1f", totalHealed) + "&4 HP");
    }
}
