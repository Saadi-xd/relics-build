package dev.relics.listener;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import dev.relics.util.Logger;
import dev.relics.util.RelicItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.FireworkEffect;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Firework;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.meta.FireworkMeta;

/**
 * Handles player join/quit lifecycle, including the dramatic first-join
 * relic-assignment sequence. On assignment, the player is given a physical
 * relic item (see RelicItemUtil) used to trigger their abilities.
 */
public final class PlayerListener implements Listener {

    private final RelicsOfFate plugin;

    public PlayerListener(RelicsOfFate plugin) { this.plugin = plugin; }

    // ── Join ──────────────────────────────────────────────────────────────────

    @EventHandler(priority = EventPriority.MONITOR)
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        event.setJoinMessage(null);

        plugin.getPlayerDataManager().loadOrCreate(player).thenAccept(data ->
            Bukkit.getScheduler().runTask(plugin, () -> {
                if (!player.isOnline()) return;

                if (data.getRelicId() == null) {
                    if (plugin.getConfigManager().isFirstJoinEnabled()) {
                        runFirstJoinSequence(player, data);
                    } else {
                        assignSilently(player, data);
                    }
                } else {
                    Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
                    if (relic != null) {
                        plugin.getAbilityRegistry().applyPassive(player, relic);
                        if (!RelicItemUtil.hasRelicItem(player, relic.getId())) {
                            RelicItemUtil.giveRelicItem(player, relic);
                            Logger.send(player, plugin.getConfigManager()
                                    .getMessage("relic-item-lost", "&cYour relic item was replaced."));
                        }
                        Logger.send(player, "&7Welcome back. Your relic: " + relic.getColoredName());
                    }
                }
            })
        );
    }

    private void assignSilently(Player player, PlayerData data) {
        Relic relic = plugin.getRelicManager().getRandomRelic();
        plugin.getPlayerDataManager().assignRelic(data, relic);
        plugin.getAbilityRegistry().applyPassive(player, relic);
        RelicItemUtil.giveRelicItem(player, relic);
        Logger.send(player, "&aYou have been assigned the " + relic.getColoredName() + " &arelic!");
    }

    // ── First-join dramatic sequence ─────────────────────────────────────────

    private void runFirstJoinSequence(Player player, PlayerData data) {
        var cfg = plugin.getConfigManager();

        player.sendTitle("", "", 0, cfg.getFadeTicks(), 20);
        player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 1f, 0.5f);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            Logger.sendTitle(player, "&5&lThe Relics have chosen…", "",
                    10, cfg.getTitleStayTicks(), 20);
            player.playSound(player.getLocation(), Sound.BLOCK_PORTAL_TRIGGER, 1f, 0.6f);
            spawnWaitingParticles(player, cfg.getRevealDelayTicks());
        }, cfg.getFadeTicks());

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            if (!player.isOnline()) return;
            revealRelic(player, data);
        }, cfg.getFadeTicks() + cfg.getRevealDelayTicks());
    }

    private void spawnWaitingParticles(Player player, int durationTicks) {
        Bukkit.getScheduler().runTaskTimer(plugin, new Runnable() {
            int elapsed = 0;
            @Override public void run() {
                if (!player.isOnline() || elapsed >= durationTicks) return;
                Location loc = player.getLocation().add(0, 1, 0);
                player.getWorld().spawnParticle(Particle.PORTAL, loc, 10, 0.5, 1, 0.5, 0.1);
                player.getWorld().spawnParticle(Particle.WITCH, loc, 2, 0.3, 0.5, 0.3, 0);
                elapsed += 10;
            }
        }, 0L, 10L);
    }

    private void revealRelic(Player player, PlayerData data) {
        Relic relic = plugin.getRelicManager().getRandomRelic();
        plugin.getPlayerDataManager().assignRelic(data, relic);
        plugin.getAbilityRegistry().applyPassive(player, relic);
        RelicItemUtil.giveRelicItem(player, relic);

        var cfg = plugin.getConfigManager();

        Logger.sendTitle(player,
                "&6&lYou have inherited…",
                relic.getColoredName() + "&6&l Relic",
                10, 60, 20);

        player.playSound(player.getLocation(), Sound.UI_TOAST_CHALLENGE_COMPLETE, 1f, 1f);
        player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1f, 0.7f);

        for (int i = 0; i < cfg.getFireworkCount(); i++) {
            int idx = i;
            Bukkit.getScheduler().runTaskLater(plugin, () -> spawnFirework(player, relic), idx * 5L);
        }

        Location loc = player.getLocation().add(0, 1, 0);
        player.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, loc, 100, 1, 1, 1, 0.3);

        Logger.sendActionBar(player, "&7Check your inventory for your Relic item!");

        if (cfg.isAnnounceOnJoin()) {
            String msg = cfg.getAnnounceFormat()
                    .replace("{player}", player.getName())
                    .replace("{relic}", relic.getName());
            Bukkit.broadcastMessage(Logger.color(msg));
        }
    }

    private void spawnFirework(Player player, Relic relic) {
        if (!player.isOnline()) return;
        Firework fw = player.getWorld().spawn(player.getLocation(), Firework.class);
        FireworkMeta meta = fw.getFireworkMeta();
        meta.addEffect(FireworkEffect.builder()
                .withColor(org.bukkit.Color.RED)
                .with(FireworkEffect.Type.BURST)
                .trail(true)
                .flicker(true)
                .build());
        meta.setPower(1);
        fw.setFireworkMeta(meta);
    }

    // ── Quit ──────────────────────────────────────────────────────────────────

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        event.setQuitMessage(null);
        Player player = event.getPlayer();
        plugin.getAbilityRegistry().removePassive(player);
        plugin.getPlayerDataManager().unload(player.getUniqueId());
    }
}
