package dev.relics.ability;

import dev.relics.RelicsOfFate;
import dev.relics.ability.active.*;
import dev.relics.ability.passive.*;
import dev.relics.ability.ultimate.*;
import dev.relics.model.PlayerData;
import dev.relics.model.Relic;
import dev.relics.util.Logger;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitTask;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registers every ability implementation and routes calls from listeners.
 *
 * <p>To add a new ability: create a class in the active/passive/ultimate
 * sub-package, register it below, and reference the ID in relics.yml.
 */
public final class AbilityRegistry {

    private final RelicsOfFate plugin;

    private final Map<String, ActiveAbility>  actives   = new LinkedHashMap<>();
    private final Map<String, PassiveAbility> passives  = new LinkedHashMap<>();
    private final Map<String, ActiveAbility>  ultimates = new LinkedHashMap<>();

    /** Ambient passive "aura" particle tasks, one per online player with a relic. */
    private final Map<UUID, BukkitTask> auraTasks = new ConcurrentHashMap<>();

    public AbilityRegistry(RelicsOfFate plugin) {
        this.plugin = plugin;
        registerAll();
    }

    private void registerAll() {
        // Actives
        reg(new LightningStrikeAbility(plugin));
        reg(new BlinkAbility(plugin));
        reg(new MeteorAbility(plugin));
        reg(new IceSpikeAbility(plugin));
        reg(new ShadowStepAbility(plugin));
        reg(new EntangleAbility(plugin));
        reg(new BloodSurgeAbility(plugin));
        reg(new EarthquakeAbility(plugin));
        reg(new RebirthFlameAbility(plugin));
        reg(new TornadoAbility(plugin));

        // Passives
        regP(new LightningImmunityPassive(plugin));
        regP(new NightVisionPassive(plugin));
        regP(new FireResistancePassive(plugin));
        regP(new FreezeImmunityPassive(plugin));
        regP(new LifestealPassive(plugin));
        regP(new FasterCropsPassive(plugin));
        regP(new ReducedKnockbackPassive(plugin));
        regP(new SlowFallingPassive(plugin));
        regP(new SpeedBoostPassive(plugin));
        regP(new JumpBoostPassive(plugin));
        regP(new ResistanceBoostPassive(plugin));
        regP(new SaturationPassive(plugin));

        // Ultimates (always usable, just long cooldown)
        regU(new LightningStormUltimate(plugin));
        regU(new BlackHoleUltimate(plugin));
        regU(new InfernoWaveUltimate(plugin));
        regU(new AbsoluteZeroUltimate(plugin));
        regU(new ShadowRealmUltimate(plugin));
        regU(new ForestGuardianUltimate(plugin));
        regU(new BloodFrenzyUltimate(plugin));
        regU(new TectonicShiftUltimate(plugin));
        regU(new ResurrectionUltimate(plugin));
        regU(new HurricaneUltimate(plugin));

        Logger.info("&aAbilities: &e" + actives.size() + " &aactive, &e"
                + passives.size() + " &apassive, &e" + ultimates.size() + " &aultimate.");
    }

    private void reg(ActiveAbility a)   { actives.put(a.getId(), a); }
    private void regP(PassiveAbility p) { passives.put(p.getId(), p); }
    private void regU(ActiveAbility u)  { ultimates.put(u.getId(), u); }

    // ── Public API ────────────────────────────────────────────────────────────

    public ActiveAbility  getActive(String id)   { return actives.get(id); }
    public PassiveAbility getPassive(String id)  { return passives.get(id); }
    public ActiveAbility  getUltimate(String id) { return ultimates.get(id); }

    /** All registered passives, for listing purposes (e.g. /relic ability). */
    public Map<String, PassiveAbility> getAllPassives() { return passives; }

    /** Apply every passive granted by the relic to the player. Clears old effects first. */
    public void applyPassive(Player player, Relic relic) {
        removePassive(player);
        for (String id : relic.getPassiveIds()) {
            PassiveAbility pa = passives.get(id);
            if (pa != null) {
                pa.apply(player);
                Logger.debug("Applied passive " + id + " to " + player.getName());
            }
        }
        startAura(player, relic);
    }

    /** The only PotionEffectTypes any passive in this plugin ever grants. */
    private static final PotionEffectType[] PASSIVE_EFFECT_TYPES = {
            PotionEffectType.HASTE,
            PotionEffectType.FIRE_RESISTANCE,
            PotionEffectType.NIGHT_VISION,
            PotionEffectType.SLOW_FALLING,
            PotionEffectType.SPEED,
            PotionEffectType.JUMP_BOOST,
            PotionEffectType.RESISTANCE
    };

    /** Strip all passive-granted potion effects from the player and stop their aura. */
    public void removePassive(Player player) {
        for (PotionEffectType t : PASSIVE_EFFECT_TYPES) {
            if (player.hasPotionEffect(t)) {
                player.removePotionEffect(t);
            }
        }
        stopAura(player.getUniqueId());
    }

    // ── Passive ambient aura animation ──────────────────────────────────────

    /** Maps a relic's particle theme to the ambient particle used for its passive aura. */
    private Particle themeParticle(String theme) {
        if (theme == null) return Particle.CLOUD;
        return switch (theme.toUpperCase()) {
            case "ELECTRIC" -> Particle.ELECTRIC_SPARK;
            case "VOID"     -> Particle.PORTAL;
            case "FIRE"     -> Particle.FLAME;
            case "FROST"    -> Particle.SNOWFLAKE;
            case "SHADOW"   -> Particle.SMOKE;
            case "NATURE"   -> Particle.HAPPY_VILLAGER;
            case "BLOOD"    -> Particle.CRIT;
            case "EARTH"    -> Particle.COMPOSTER;
            case "WIND"     -> Particle.CLOUD;
            default         -> Particle.CLOUD;
        };
    }

    /** Starts (or restarts) the low-frequency ambient particle aura for a player's relic. */
    private void startAura(Player player, Relic relic) {
        stopAura(player.getUniqueId());

        Particle particle = themeParticle(relic.getParticleTheme());
        UUID uuid = player.getUniqueId();

        BukkitTask task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            Player p = Bukkit.getPlayer(uuid);
            if (p == null || !p.isOnline()) {
                stopAura(uuid);
                return;
            }
            Location loc = p.getLocation();
            p.getWorld().spawnParticle(particle, loc.clone().add(0, 0.1, 0), 3, 0.3, 0.05, 0.3, 0.01);
        }, 40L, 50L);

        auraTasks.put(uuid, task);
    }

    private void stopAura(UUID uuid) {
        BukkitTask task = auraTasks.remove(uuid);
        if (task != null) task.cancel();
    }

    // ── Execution ─────────────────────────────────────────────────────────────

    /** Execute the active ability for the player's relic (cooldown already checked). */
    public boolean executeActive(Player player, PlayerData data) {
        Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
        if (relic == null) return false;

        ActiveAbility ab = actives.get(relic.getActiveId());
        if (ab == null) return false;

        ab.execute(player);
        data.setCooldown("active", plugin.getConfigManager().getActiveCooldownSec() * 1000L);
        return true;
    }

    /** Execute the ultimate ability (cooldown already checked, always usable). */
    public boolean executeUltimate(Player player, PlayerData data) {
        Relic relic = plugin.getRelicManager().getRelic(data.getRelicId());
        if (relic == null) return false;

        ActiveAbility ult = ultimates.get(relic.getUltimateId());
        if (ult == null) return false;

        ult.execute(player);
        data.setCooldown("ultimate", plugin.getConfigManager().getUltimateCooldownSec() * 1000L);
        return true;
    }
}
