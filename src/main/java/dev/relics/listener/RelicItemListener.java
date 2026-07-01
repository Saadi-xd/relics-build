package dev.relics.listener;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import dev.relics.util.Logger;
import dev.relics.util.RelicItemUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Listens for right-clicks with the physical Relic item in hand.
 *
 * <p>Plain right-click triggers the active ability. Sneak + right-click
 * triggers the ultimate. The relic item itself is the trigger — no
 * commands or empty-hand gestures required.
 */
public final class RelicItemListener implements Listener {

    private final RelicsOfFate plugin;

    public RelicItemListener(RelicsOfFate plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        if (event.getAction() != Action.RIGHT_CLICK_AIR
                && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Player player = event.getPlayer();
        ItemStack item = event.getItem();

        String itemRelicId = RelicItemUtil.getRelicId(item);
        if (itemRelicId == null) return;

        if (!player.hasPermission("relics.ability")) return;

        event.setCancelled(true);
        activateAbility(player, itemRelicId, player.isSneaking());
    }

    // ── Core activation logic ────────────────────────────────────────────────

    private void activateAbility(Player player, String itemRelicId, boolean ultimate) {
        PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
        if (data == null || data.getRelicId() == null) return;

        if (!itemRelicId.equals(data.getRelicId())) {
            Logger.send(player, "&cThis relic does not belong to you.");
            return;
        }

        Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
        if (relic == null) return;

        String cooldownKey = ultimate ? "ultimate" : "active";

        if (data.isOnCooldown(cooldownKey)) {
            long remaining = data.remainingCooldownSec(cooldownKey);
            String msg = plugin.getConfigManager()
                    .getMessage("ability-cooldown", "&cAbility on cooldown! &e{time}s &cremaining.")
                    .replace("{time}", String.valueOf(remaining));
            Logger.send(player, msg);
            return;
        }

        boolean success = ultimate
                ? plugin.getAbilityRegistry().executeUltimate(player, data)
                : plugin.getAbilityRegistry().executeActive(player, data);

        if (success) {
            plugin.getPlayerDataManager().saveAsync(data);
        }
    }
}
