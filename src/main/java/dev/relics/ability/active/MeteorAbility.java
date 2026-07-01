package dev.relics.ability.active;

import dev.relics.RelicsOfFate;
import dev.relics.ability.ActiveAbility;
import dev.relics.util.Logger;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/** Inferno – drops a magma meteor that explodes with fire damage on impact. */
public final class MeteorAbility extends ActiveAbility {

    public MeteorAbility(RelicsOfFate plugin) { super(plugin); }

    @Override public String getId()          { return "METEOR"; }
    @Override public String getDisplayName() { return "&c☄ Meteor"; }
    @Override public String getDescription() { return "Call a fiery meteor on your target."; }

    @Override
    public void execute(Player player) {
        Location target = player.getTargetBlockExact(40) != null
                ? player.getTargetBlockExact(40).getLocation().add(0.5, 0, 0.5)
                : player.getEyeLocation().add(player.getLocation().getDirection().multiply(40));

        World world = target.getWorld();
        FallingBlock meteor = world.spawnFallingBlock(
                target.clone().add(0, 30, 0),
                Material.MAGMA_BLOCK.createBlockData());
        meteor.setVelocity(new Vector(0, -2.0, 0));
        meteor.setGravity(true);
        meteor.setDropItem(false);
        meteor.setHurtEntities(false);

        new BukkitRunnable() {
            @Override public void run() {
                if (!meteor.isValid()) {
                    impact(target, player);
                    cancel();
                    return;
                }
                meteor.getWorld().spawnParticle(Particle.FLAME, meteor.getLocation(), 8, 0.1, 0.1, 0.1, 0.05);
                meteor.getWorld().spawnParticle(Particle.LAVA,  meteor.getLocation(), 2, 0, 0, 0, 0);
            }
        }.runTaskTimer(plugin, 0L, 1L);

        world.playSound(target, Sound.ENTITY_BLAZE_SHOOT, 2f, 0.5f);
        Logger.sendActionBar(player, "&c☄ Meteor incoming!");
    }

    private void impact(Location loc, Player caster) {
        World w = loc.getWorld();
        w.spawnParticle(Particle.EXPLOSION_EMITTER, loc, 3, 1, 1, 1, 0);
        w.spawnParticle(Particle.LAVA, loc, 100, 2, 0.5, 2, 0.2);
        w.spawnParticle(Particle.FLAME, loc, 150, 3, 0.5, 3, 0.1);
        w.playSound(loc, Sound.ENTITY_GENERIC_EXPLODE, 2f, 0.7f);

        for (Entity e : w.getNearbyEntities(loc, 5, 3, 5)) {
            if (e instanceof LivingEntity le && !e.equals(caster)) {
                le.setFireTicks(100);
                le.damage(12.0, caster);
                Vector kb = le.getLocation().toVector().subtract(loc.toVector()).normalize().multiply(1.5).setY(0.5);
                le.setVelocity(kb);
            }
        }
    }
}
