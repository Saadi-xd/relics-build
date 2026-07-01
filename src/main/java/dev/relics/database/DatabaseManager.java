package dev.relics.database;

import dev.relics.RelicsOfFate;
import dev.relics.model.PlayerData;
import dev.relics.util.Logger;

import java.io.File;
import java.sql.*;
import java.util.Map;
import java.util.UUID;

/**
 * Simple SQLite-backed persistence for player relic assignments and cooldowns.
 * A single connection is used since SQLite only supports one writer at a time;
 * all access goes through synchronized methods to keep it thread-safe.
 */
public final class DatabaseManager {

    private final RelicsOfFate plugin;
    private Connection         connection;

    public DatabaseManager(RelicsOfFate plugin) { this.plugin = plugin; }

    // ── Connection lifecycle ──────────────────────────────────────────────────

    public boolean connect() {
        try {
            // Note: no explicit Class.forName("org.sqlite.JDBC") here. The sqlite-jdbc
            // driver is JDBC4+, so it self-registers via META-INF/services/java.sql.Driver.
            // A hardcoded literal class name would break once maven-shade relocates
            // org.sqlite -> dev.relics.libs.sqlite, since string literals aren't rewritten
            // by relocation, only actual class/type references are.
            File dbFile = new File(plugin.getDataFolder(), plugin.getConfigManager().getDatabaseFile());
            plugin.getDataFolder().mkdirs();
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile.getAbsolutePath());
            Logger.info("&aConnected to SQLite: &e" + dbFile.getPath());
            return true;
        } catch (Exception e) {
            Logger.severe("DB connection failed: " + e.getMessage());
            return false;
        }
    }

    public synchronized void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                Logger.info("Database connection closed.");
            }
        } catch (SQLException e) {
            Logger.severe("Error closing DB: " + e.getMessage());
        }
    }

    // ── DDL ───────────────────────────────────────────────────────────────────

    public synchronized void createTables() {
        String playersSql = """
                CREATE TABLE IF NOT EXISTS players (
                    uuid     TEXT PRIMARY KEY,
                    name     TEXT NOT NULL,
                    relic_id TEXT
                )
                """;
        String cooldownsSql = """
                CREATE TABLE IF NOT EXISTS cooldowns (
                    uuid       TEXT NOT NULL,
                    ability_id TEXT NOT NULL,
                    expiry_ms  INTEGER NOT NULL,
                    PRIMARY KEY (uuid, ability_id)
                )
                """;
        try (Statement st = connection.createStatement()) {
            st.execute(playersSql);
            st.execute(cooldownsSql);
            Logger.info("&aDatabase tables verified.");
        } catch (SQLException e) {
            Logger.severe("Table creation failed: " + e.getMessage());
        }
    }

    // ── Player CRUD ───────────────────────────────────────────────────────────

    public synchronized boolean playerExists(UUID uuid) {
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT 1 FROM players WHERE uuid=? LIMIT 1")) {
            ps.setString(1, uuid.toString());
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        } catch (SQLException e) {
            Logger.severe("playerExists error: " + e.getMessage());
            return false;
        }
    }

    public synchronized PlayerData loadPlayer(UUID uuid) {
        String id = uuid.toString();
        try {
            PlayerData data = null;
            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT * FROM players WHERE uuid=?")) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        data = new PlayerData(uuid, rs.getString("name"));
                        data.setRelicId(rs.getString("relic_id"));
                    }
                }
            }
            if (data == null) return null;

            try (PreparedStatement ps = connection.prepareStatement(
                    "SELECT ability_id, expiry_ms FROM cooldowns WHERE uuid=?")) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        data.getCooldowns().put(rs.getString("ability_id"), rs.getLong("expiry_ms"));
                    }
                }
            }
            return data;
        } catch (SQLException e) {
            Logger.severe("loadPlayer error: " + e.getMessage());
            return null;
        }
    }

    public synchronized void savePlayer(PlayerData data) {
        String id = data.getUuid().toString();
        try {
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO players (uuid, name, relic_id) VALUES (?, ?, ?)
                    ON CONFLICT(uuid) DO UPDATE SET name=excluded.name, relic_id=excluded.relic_id
                    """)) {
                ps.setString(1, id);
                ps.setString(2, data.getPlayerName());
                ps.setString(3, data.getRelicId());
                ps.executeUpdate();
            }

            try (PreparedStatement del = connection.prepareStatement(
                    "DELETE FROM cooldowns WHERE uuid=?")) {
                del.setString(1, id);
                del.executeUpdate();
            }
            if (!data.getCooldowns().isEmpty()) {
                try (PreparedStatement ins = connection.prepareStatement(
                        "INSERT INTO cooldowns (uuid, ability_id, expiry_ms) VALUES (?, ?, ?)")) {
                    for (Map.Entry<String, Long> e : data.getCooldowns().entrySet()) {
                        ins.setString(1, id);
                        ins.setString(2, e.getKey());
                        ins.setLong(3, e.getValue());
                        ins.addBatch();
                    }
                    ins.executeBatch();
                }
            }
        } catch (SQLException e) {
            Logger.severe("savePlayer error: " + e.getMessage());
        }
    }
}
