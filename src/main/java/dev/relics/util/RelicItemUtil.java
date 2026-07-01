package dev.relics.util;

import dev.relics.RelicsOfFate;
import dev.relics.model.Relic;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;

/**
 * Creates and identifies physical Relic items.
 *
 * <p>Each relic item is tagged with a PersistentDataContainer entry storing
 * the relic ID, so it survives renames and server restarts. Right-click
 * triggers the active ability; sneak + right-click triggers the ultimate.
 */
public final class RelicItemUtil {

    private static NamespacedKey relicKey() {
        return new NamespacedKey(RelicsOfFate.getInstance(), "relic_id");
    }

    private RelicItemUtil() {}

    /** Build the relic item for a given relic, ready to give to a player. */
    public static ItemStack build(Relic relic) {
        var cfg = RelicsOfFate.getInstance().getConfigManager();
        Material material = cfg.getRelicItemMaterial();

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        String name = cfg.getRelicItemNameFormat().replace("{relic}", relic.getName());
        meta.setDisplayName(Logger.color(name));
        meta.setLore(buildLore(relic));
        meta.setUnbreakable(cfg.isRelicItemUnbreakable());

        if (cfg.isRelicItemGlow()) {
            meta.addEnchant(org.bukkit.enchantments.Enchantment.LUCK_OF_THE_SEA, 1, true);
            meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ENCHANTS);
        }

        meta.getPersistentDataContainer().set(relicKey(), PersistentDataType.STRING, relic.getId());
        item.setItemMeta(meta);
        return item;
    }

    private static List<String> buildLore(Relic relic) {
        List<String> lore = new java.util.ArrayList<>();
        lore.add("");
        for (String line : relic.getLore()) {
            lore.add(Logger.color(line));
        }
        lore.add("");
        lore.add(Logger.color("&eRight-Click &7- Active Ability"));
        lore.add(Logger.color("&dSneak + Right-Click &7- Ultimate Ability"));
        return lore;
    }

    /** Returns the relic ID stored on this item, or null if it's not a relic item. */
    public static String getRelicId(ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(relicKey(), PersistentDataType.STRING);
    }

    /** Whether the given item is a relic item (any relic). */
    public static boolean isRelicItem(ItemStack item) {
        return getRelicId(item) != null;
    }

    /**
     * Give the player their relic item, replacing any old one they're carrying.
     */
    public static void giveRelicItem(Player player, Relic relic) {
        removeAllRelicItems(player);
        player.getInventory().addItem(build(relic));
    }

    /** Strip every relic item from the player's inventory (used on reroll/admin give). */
    public static void removeAllRelicItems(Player player) {
        var inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (isRelicItem(stack)) {
                inv.setItem(i, null);
            }
        }
    }

    /** Whether the player currently has their relic item somewhere in their inventory. */
    public static boolean hasRelicItem(Player player, String relicId) {
        var inv = player.getInventory();
        // Use getSize()/getItem(i) rather than getContents(), since PlayerInventory#getContents()
        // only covers the 36 main slots and misses armor/offhand - keeping this consistent with
        // removeAllRelicItems() below, which scans the whole inventory.
        for (int i = 0; i < inv.getSize(); i++) {
            if (relicId.equals(getRelicId(inv.getItem(i)))) return true;
        }
        return false;
    }
}
