package dev.relics.listener;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Applies the handful of passives that can't be expressed as a simple potion
 * effect: lightning immunity, freeze immunity, lifesteal, reduced knockback,
 * saturation (no hunger loss), and the Phoenix ultimate's death-cancelling
 * revival.
 *
 * <p>No weaknesses exist in this version of the plugin — every branch here is
 * a pure buff, never a penalty. Each relic can grant up to two passives, so
 * every check here uses {@link Relic#hasPassive(String)} rather than a
 * single-value comparison.
 */
public final class PassiveEventListener implements Listener {

    private final RelicsOfFate plugin;

    public PassiveEventListener(RelicsOfFate plugin) { this.plugin = plugin; }

    private Relic relicOf(Player player) {
        PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
        if (data == null || data.getRelicId() == null) return null;
        return plugin.getRelicManager().getRelic(data.getRelicId());
    }

    // ── Lightning / freeze immunity ──────────────────────────────────────────

    @EventHandler(priority = EventPriority.NORMAL)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Relic relic = relicOf(player);
        if (relic == null) return;

        if (relic.hasPassive("LIGHTNING_IMMUNITY")
                && event.getCause() == EntityDamageEvent.DamageCause.LIGHTNING) {
            event.setCancelled(true);
        }

        if (relic.hasPassive("FREEZE_IMMUNITY")
                && event.getCause() == EntityDamageEvent.DamageCause.FREEZE) {
            event.setCancelled(true);
            player.setFreezeTicks(0);
        }
    }

    // ── Lifesteal (on dealing melee damage) ──────────────────────────────────

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAttack(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        Relic relic = relicOf(player);
        if (relic == null) return;

        if (relic.hasPassive("LIFESTEAL")) {
            double heal = event.getFinalDamage() * 0.10;
            double newHp = Math.min(player.getMaxHealth(), player.getHealth() + heal);
            player.setHealth(newHp);
        }
    }

    // ── Reduced knockback ─────────────────────────────────────────────────────

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onKnockback(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        Relic relic = relicOf(player);
        if (relic == null) return;

        if (relic.hasPassive("REDUCED_KNOCKBACK")) {
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                var v = player.getVelocity();
                player.setVelocity(v.multiply(0.5));
            });
        }
    }

    // ── Saturation (hunger never depletes) ────────────────────────────────────

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onFoodChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        // Only cancel decreases; let the food level still rise from eating.
        if (event.getFoodLevel() >= player.getFoodLevel()) return;

        Relic relic = relicOf(player);
        if (relic == null) return;

        if (relic.hasPassive("SATURATION")) {
            event.setCancelled(true);
        }
    }

    // ── Phoenix revival (Resurrection ultimate) ───────────────────────────────

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!player.hasMetadata("phoenix_revival")) return;

        player.removeMetadata("phoenix_revival", plugin);
        event.setCancelled(true);
        player.setHealth(player.getMaxHealth());
        player.getWorld().spawnParticle(org.bukkit.Particle.FLAME,
                player.getLocation().add(0, 1, 0), 200, 1, 1, 1, 0.2);
        player.getWorld().playSound(player.getLocation(),
                org.bukkit.Sound.ENTITY_BLAZE_HURT, 2f, 1f);
        player.sendMessage(org.bukkit.ChatColor.GOLD + "🔥 The Phoenix's flame brings you back!");
    }
}
