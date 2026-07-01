package dev.relics.util;

import dev.relics.RelicsOfFate;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/** Centralised logging and player-messaging helper. */
public final class Logger {

    private static final String PREFIX = "[RelicsOfFate] ";

    private Logger() {}

    public static void info(String msg) {
        Bukkit.getConsoleSender().sendMessage(color(PREFIX + msg));
    }

    public static void warn(String msg) {
        RelicsOfFate.getInstance().getLogger().warning(strip(msg));
    }

    public static void severe(String msg) {
        RelicsOfFate.getInstance().getLogger().severe(strip(msg));
    }

    public static void debug(String msg) {
        if (RelicsOfFate.getInstance().getConfigManager().isDebug())
            info("&7[DEBUG] " + msg);
    }

    public static void send(Player p, String msg) {
        String pfx = RelicsOfFate.getInstance().getConfigManager().getPrefix();
        p.sendMessage(color(pfx + msg));
    }

    public static void sendRaw(Player p, String msg) {
        p.sendMessage(color(msg));
    }

    public static void sendTitle(Player p, String title, String sub, int in, int stay, int out) {
        p.sendTitle(color(title), color(sub), in, stay, out);
    }

    public static void sendActionBar(Player p, String msg) {
        p.sendActionBar(color(msg));
    }

    public static void broadcast(String msg) {
        Bukkit.broadcastMessage(color(msg));
    }

    public static String color(String s) {
        return ChatColor.translateAlternateColorCodes('&', s);
    }

    public static String strip(String s) {
        return ChatColor.stripColor(color(s));
    }
}
