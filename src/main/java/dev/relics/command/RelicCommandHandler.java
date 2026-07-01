package dev.relics.command;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import dev.relics.util.Logger;
import dev.relics.util.RelicItemUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles {@code /relic} and subcommands.
 * Player: info, ability, item (re-issue).
 * Admin: give, reroll, reload.
 */
public final class RelicCommandHandler implements CommandExecutor, TabCompleter {

    private final RelicsOfFate plugin;

    public RelicCommandHandler(RelicsOfFate plugin) { this.plugin = plugin; }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return handleInfo(sender);
        }

        String sub = args[0].toLowerCase();
        return switch (sub) {
            case "info"    -> handleInfo(sender);
            case "ability" -> handleAbility(sender);
            case "item"    -> handleReissueItem(sender);
            case "admin"   -> handleAdmin(sender, args);
            case "help"    -> { sendHelp(sender); yield true; }
            default        -> { sendHelp(sender); yield true; }
        };
    }

    // ── Player subcommands ───────────────────────────────────────────────────

    private boolean handleInfo(CommandSender sender) {
        Player player = requirePlayer(sender);
        if (player == null) return true;

        PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
        if (data == null || data.getRelicId() == null) {
            Logger.send(player, "&cYou don't have a relic yet.");
            return true;
        }

        Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
        if (relic == null) return true;

        Logger.sendRaw(player, "&8&m                                        ");
        Logger.sendRaw(player, "  " + relic.getColoredName());
        for (String line : relic.getLore()) Logger.sendRaw(player, "  " + line);
        Logger.sendRaw(player, "&8&m                                        ");
        return true;
    }

    private boolean handleAbility(CommandSender sender) {
        Player player = requirePlayer(sender);
        if (player == null) return true;

        PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
        if (data == null || data.getRelicId() == null) {
            Logger.send(player, "&cYou don't have a relic yet.");
            return true;
        }

        Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
        if (relic == null) return true;

        var active   = plugin.getAbilityRegistry().getActive(relic.getActiveId());
        var ultimate = plugin.getAbilityRegistry().getUltimate(relic.getUltimateId());

        Logger.send(player, "&6Your Abilities:");
        for (String passiveId : relic.getPassiveIds()) {
            var passive = plugin.getAbilityRegistry().getPassive(passiveId);
            if (passive != null) {
                Logger.sendRaw(player, "&f● " + passive.getDisplayName());
                Logger.sendRaw(player, "  &7" + passive.getDescription());
            }
        }
        if (active != null) {
            Logger.sendRaw(player, "&e⚔ " + active.getDisplayName());
            Logger.sendRaw(player, "  &7" + active.getDescription());
            Logger.sendRaw(player, "  &7Cooldown: &e" + plugin.getConfigManager().getActiveCooldownSec() + "s");
        }
        if (ultimate != null) {
            Logger.sendRaw(player, "&d★ " + ultimate.getDisplayName());
            Logger.sendRaw(player, "  &7" + ultimate.getDescription());
            Logger.sendRaw(player, "  &7Cooldown: &e" + plugin.getConfigManager().getUltimateCooldownSec() + "s");
        }
        Logger.sendRaw(player, "&7Hold your Relic item: &fRight-Click &7= active, &fSneak + Right-Click &7= ultimate");
        return true;
    }

    private boolean handleReissueItem(CommandSender sender) {
        Player player = requirePlayer(sender);
        if (player == null) return true;

        PlayerData data = plugin.getPlayerDataManager().getPlayer(player);
        if (data == null || data.getRelicId() == null) {
            Logger.send(player, "&cYou don't have a relic yet.");
            return true;
        }

        Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
        if (relic == null) return true;

        // Guard against duplication: only re-issue the item if the player
        // genuinely doesn't have it anymore (lost, cleared, etc). Since the
        // item is soulbound (can't be dropped, stored, or lost on death),
        // running this command while already holding it would otherwise
        // simply hand out a second copy.
        if (RelicItemUtil.hasRelicItem(player, relic.getId())) {
            Logger.send(player, "&eYou already have your Relic item.");
            return true;
        }

        RelicItemUtil.giveRelicItem(player, relic);
        Logger.send(player, "&aYour Relic item has been reissued.");
        return true;
    }

    // ── Admin subcommands ─────────────────────────────────────────────────────

    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("relics.admin")) {
            sender.sendMessage(Logger.color(plugin.getConfigManager()
                    .getMessage("no-permission", "&cNo permission.")));
            return true;
        }
        if (args.length < 2) {
            sendAdminHelp(sender);
            return true;
        }

        String action = args[1].toLowerCase();
        return switch (action) {
            case "give"   -> adminGive(sender, args);
            case "reroll" -> adminReroll(sender, args);
            case "reload" -> adminReload(sender);
            default       -> { sendAdminHelp(sender); yield true; }
        };
    }

    private boolean adminGive(CommandSender sender, String[] args) {
        if (args.length < 4) {
            sender.sendMessage(Logger.color("&cUsage: /relic admin give <player> <relic>"));
            return true;
        }
        Player target = Bukkit.getPlayer(args[2]);
        if (target == null) { sender.sendMessage(Logger.color("&cPlayer not found.")); return true; }

        Relic relic = plugin.getRelicManager().getRelic(args[3]);
        if (relic == null) {
            sender.sendMessage(Logger.color(plugin.getConfigManager()
                    .getMessage("unknown-relic", "&cUnknown relic: {relic}").replace("{relic}", args[3])));
            return true;
        }

        PlayerData data = plugin.getPlayerDataManager().getPlayer(target);
        if (data == null) { sender.sendMessage(Logger.color("&cTarget player data not loaded.")); return true; }

        plugin.getPlayerDataManager().assignRelic(data, relic);
        plugin.getAbilityRegistry().applyPassive(target, relic);
        RelicItemUtil.giveRelicItem(target, relic);

        sender.sendMessage(Logger.color("&aGave " + relic.getColoredName() + " &ato " + target.getName()));
        Logger.send(target, "&aYou were granted the " + relic.getColoredName() + " &arelic!");
        return true;
    }

    private boolean adminReroll(CommandSender sender, String[] args) {
        if (args.length < 3) {
            sender.sendMessage(Logger.color("&cUsage: /relic admin reroll <player>"));
            return true;
        }
        Player target = Bukkit.getPlayer(args[2]);
        if (target == null) { sender.sendMessage(Logger.color("&cPlayer not found.")); return true; }

        PlayerData data = plugin.getPlayerDataManager().getPlayer(target);
        if (data == null) return true;

        Relic newRelic = plugin.getRelicManager().getRandomRelic();
        plugin.getPlayerDataManager().assignRelic(data, newRelic);
        plugin.getAbilityRegistry().applyPassive(target, newRelic);
        RelicItemUtil.giveRelicItem(target, newRelic);

        sender.sendMessage(Logger.color("&aRerolled " + target.getName() + " to " + newRelic.getColoredName()));
        Logger.send(target, "&eYour relic has been rerolled to " + newRelic.getColoredName() + "&e!");
        return true;
    }

    private boolean adminReload(CommandSender sender) {
        plugin.getConfigManager().load();
        plugin.getRelicManager().load();
        sender.sendMessage(Logger.color("&aRelics of Fate configuration reloaded."));
        return true;
    }

    // ── Help ──────────────────────────────────────────────────────────────────

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(Logger.color("&6&l✦ Relics of Fate Commands"));
        sender.sendMessage(Logger.color("&e/relic info &7- View your relic info"));
        sender.sendMessage(Logger.color("&e/relic ability &7- View your abilities"));
        sender.sendMessage(Logger.color("&e/relic item &7- Reissue your relic item if lost"));
    }

    private void sendAdminHelp(CommandSender sender) {
        sender.sendMessage(Logger.color("&6&l✦ Relics Admin Commands"));
        sender.sendMessage(Logger.color("&e/relic admin give <player> <relic>"));
        sender.sendMessage(Logger.color("&e/relic admin reroll <player>"));
        sender.sendMessage(Logger.color("&e/relic admin reload"));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Player requirePlayer(CommandSender sender) {
        if (sender instanceof Player p) return p;
        sender.sendMessage(Logger.color(plugin.getConfigManager()
                .getMessage("player-only", "&cOnly players can use this command.")));
        return null;
    }

    // ── Tab completion ───────────────────────────────────────────────────────

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(args[0], List.of("info", "ability", "item", "admin", "help"));
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("admin")) {
            return filter(args[1], List.of("give", "reroll", "reload"));
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("admin")
                && List.of("give", "reroll").contains(args[1].toLowerCase())) {
            return filter(args[2], Bukkit.getOnlinePlayers().stream().map(Player::getName).toList());
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("admin") && args[1].equalsIgnoreCase("give")) {
            return filter(args[3], new ArrayList<>(plugin.getRelicManager().getIds()));
        }
        return List.of();
    }

    private List<String> filter(String prefix, List<String> options) {
        return options.stream()
                .filter(o -> o.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
