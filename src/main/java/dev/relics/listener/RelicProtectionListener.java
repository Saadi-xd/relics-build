package dev.relics.listener;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import dev.relics.util.Logger;
import dev.relics.util.RelicItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Iterator;

/**
 * Makes the physical Relic item soulbound to its owner.
 *
 * <p>This is what fixes the duplication / theft bugs reported against the
 * old build: previously the relic item was a normal item, so it could be
 * dropped, stored in a chest, given to another player, or lost to a killer
 * on death — and because {@code /relic item} would blindly hand out a fresh
 * copy any time it was run, doing so after dropping or dying created
 * duplicates.
 *
 * <p>The fix here is the standard, reliable pattern for this kind of item:
 * rather than trying to track a physical item across every possible chest,
 * hopper, shulker box, or other player's inventory it could end up in (which
 * is not reliably possible with the vanilla API), the relic item simply
 * cannot leave the owner's own inventory at all:
 * <ul>
 *   <li>It cannot be dropped (Q or click-drag out of the inventory).</li>
 *   <li>It cannot be placed into a chest, shulker box, hopper, another
 *       player's inventory, etc. — any inventory that isn't the owner's own
 *       player inventory.</li>
 *   <li>It never appears in the death drop list, and is restored on
 *       respawn, so a killer can never loot it.</li>
 * </ul>
 * Combined with the duplicate-guard in {@code /relic item} (see
 * {@code RelicCommandHandler}), the item can now only ever exist as exactly
 * one copy, always in its owner's inventory.
 */
public final class RelicProtectionListener implements Listener {

    private final RelicsOfFate plugin;

    public RelicProtectionListener(RelicsOfFate plugin) { this.plugin = plugin; }

    // ── Cannot be dropped ─────────────────────────────────────────────────────

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrop(PlayerDropItemEvent event) {
        if (!RelicItemUtil.isRelicItem(event.getItemDrop().getItemStack())) return;

        event.setCancelled(true);
        Logger.send(event.getPlayer(), plugin.getConfigManager()
                .getMessage("relic-soulbound", "&cYour Relic is bound to you and cannot be dropped."));
    }

    // ── Cannot be stored in a chest / other player's inventory / etc ────────────

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        boolean movingRelic = RelicItemUtil.isRelicItem(event.getCurrentItem())
                || RelicItemUtil.isRelicItem(event.getCursor());
        if (!movingRelic) return;

        // Clicking outside the open window drops whatever is on the cursor,
        // same as pressing Q — block it here too since it doesn't always
        // route through PlayerDropItemEvent.
        if (event.getSlotType() == org.bukkit.event.inventory.InventoryType.SlotType.OUTSIDE) {
            event.setCancelled(true);
            Logger.send(player, plugin.getConfigManager()
                    .getMessage("relic-soulbound", "&cYour Relic is bound to you and cannot be dropped."));
            return;
        }

        InventoryType topType = event.getView().getTopInventory().getType();
        boolean foreignOpen = !event.getView().getTopInventory().equals(player.getInventory())
                && topType != InventoryType.CRAFTING
                && topType != InventoryType.CREATIVE;

        // Nothing foreign is open (just the player's own inventory/crafting
        // grid) — the item can't leave the player's possession, so allow it.
        if (!foreignOpen) return;

        int topSize = event.getView().getTopInventory().getSize();
        boolean clickedTopInventory = event.getRawSlot() >= 0 && event.getRawSlot() < topSize;
        boolean shiftMovesToTop = event.isShiftClick() && !clickedTopInventory;

        if (clickedTopInventory || shiftMovesToTop) {
            event.setCancelled(true);
            Logger.send(player, plugin.getConfigManager()
                    .getMessage("relic-soulbound", "&cYour Relic is bound to you and cannot be stored or given away."));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!RelicItemUtil.isRelicItem(event.getOldCursor())) return;

        InventoryType topType = event.getView().getTopInventory().getType();
        boolean foreignOpen = !event.getView().getTopInventory().equals(player.getInventory())
                && topType != InventoryType.CRAFTING
                && topType != InventoryType.CREATIVE;
        if (!foreignOpen) return;

        int topSize = event.getView().getTopInventory().getSize();
        for (int slot : event.getRawSlots()) {
            if (slot < topSize) {
                event.setCancelled(true);
                Logger.send(player, plugin.getConfigManager()
                        .getMessage("relic-soulbound", "&cYour Relic is bound to you and cannot be stored or given away."));
                return;
            }
        }
    }

    // ── Cannot be lost on death; auto-restored on respawn ────────────────────

    @EventHandler(priority = EventPriority.HIGH)
    public void onDeath(PlayerDeathEvent event) {
        Iterator<ItemStack> it = event.getDrops().iterator();
        while (it.hasNext()) {
            if (RelicItemUtil.isRelicItem(it.next())) {
                it.remove();
            }
        }
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();

        Bukkit.getScheduler().runTask(plugin, () -> {
            if (!player.isOnline()) return;

            PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
            if (data == null || data.getRelicId() == null) return;

            Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
            if (relic == null) return;

            if (!RelicItemUtil.hasRelicItem(player, relic.getId())) {
                RelicItemUtil.giveRelicItem(player, relic);
            }
        });
    }
}
