package id.fourstones;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import java.util.List;

/** Dipakai bersama oleh pemain dan boss. */
public final class Abilities {
    public static boolean isEnemy(LivingEntity owner, LivingEntity other) {
        if (other == owner || !other.isAlive() || other.isTeammate(owner)) return false;
        if (owner instanceof BossEntity boss) {
            if (other instanceof PlayerEntity p) return !p.isCreative() && !p.isSpectator();
            return boss.getTarget() == other;
        }
        if (other instanceof PlayerEntity p) {
            return owner instanceof ServerPlayerEntity sp && !p.isCreative() && !p.isSpectator()
                    && sp.server.isPvpEnabled() && sp.shouldDamagePlayer(p);
        }
        return other instanceof Monster || other instanceof MobEntity m && m.getTarget() == owner;
    }

    public static List<LivingEntity> enemies(LivingEntity owner, double radius) {
        return owner.getWorld().getEntitiesByClass(LivingEntity.class, owner.getBoundingBox().expand(radius),
                e -> isEnemy(owner, e) && owner.squaredDistanceTo(e) <= radius * radius);
    }

    private static void hit(LivingEntity owner, LivingEntity target, float amount) {
        var sources = owner.getDamageSources();
        target.damage(owner instanceof PlayerEntity p ? sources.playerAttack(p) : sources.mobAttack(owner), amount);
    }

    private static void push(LivingEntity target, Vec3d direction, double strength, double lift) {
        Vec3d v = new Vec3d(direction.x, 0, direction.z).normalize().multiply(strength);
        target.addVelocity(v.x, lift, v.z);
        target.velocityModified = true;
    }

    public static void ultimate(LivingEntity owner, Power power) {
        ServerWorld w = (ServerWorld) owner.getWorld();
        switch (power) {
            case MIGHT -> {
                for (double r = 2; r <= 8; r += 2) Fx.ring(w, power, owner.getPos(), r);
                w.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, owner.getX(), owner.getY(), owner.getZ(), 1, 0, 0, 0, 0);
                Fx.sound(owner, SoundEvents.ENTITY_GENERIC_EXPLODE, 1.5f, 0.8f);
                for (LivingEntity e : enemies(owner, 8)) {
                    hit(owner, e, 14);
                    push(e, e.getPos().subtract(owner.getPos()), 1.4, 0.7);
                }
            }
            case TIME -> {
                Fx.ring(w, power, owner.getPos(), 12);
                Fx.sound(owner, SoundEvents.BLOCK_BEACON_DEACTIVATE, 2f, 0.5f);
                for (LivingEntity e : enemies(owner, 12)) {
                    Freeze.apply(e, 100);
                    Fx.burst(w, power, e.getPos().add(0, 1, 0), 30, 0.5);
                }
            }
            case WATER -> {
                Vec3d look = owner.getRotationVec(1f);
                Vec3d flat = new Vec3d(look.x, 0, look.z).normalize();
                Vec3d side = new Vec3d(-flat.z, 0, flat.x);
                for (double d = 1; d <= 12; d++) {
                    for (double s = -d / 3; s <= d / 3; s += 0.7) {
                        Vec3d at = owner.getPos().add(flat.multiply(d)).add(side.multiply(s));
                        w.spawnParticles(ParticleTypes.SPLASH, at.x, at.y + 1, at.z, 15, 0.3, 0.8, 0.3, 0.2);
                        Fx.burst(w, power, at.add(0, 0.8, 0), 4, 0.4);
                    }
                }
                Fx.sound(owner, SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED, 2f, 0.6f);
                for (LivingEntity e : enemies(owner, 12)) {
                    Vec3d to = e.getPos().subtract(owner.getPos()).normalize();
                    if (to.dotProduct(flat) > 0.7) {
                        hit(owner, e, 12);
                        push(e, flat, 2.0, 0.5);
                    }
                }
            }
            case THORNS -> {
                for (double r = 2; r <= 9; r += 2.3) {
                    for (int i = 0; i < 12; i++) {
                        double a = Math.PI * 2 * i / 12 + r;
                        Fx.spike(w, owner.getPos().add(Math.cos(a) * r, 0, Math.sin(a) * r), 2.5);
                    }
                }
                Fx.sound(owner, SoundEvents.BLOCK_GRASS_BREAK, 2f, 0.5f);
                for (LivingEntity e : enemies(owner, 9)) {
                    Fx.spike(w, e.getPos(), 3);
                    hit(owner, e, 12);
                    push(e, e.getPos().subtract(owner.getPos()), 0.3, 0.6);
                }
            }
        }
    }

    public static void waterBolt(LivingEntity owner) {
        ServerWorld w = (ServerWorld) owner.getWorld();
        Vec3d at = owner.getEyePos();
        Vec3d step = owner.getRotationVec(1f).multiply(0.6);
        Fx.sound(owner, SoundEvents.ENTITY_PLAYER_SPLASH, 1f, 1.5f);
        for (int i = 0; i < 32; i++) {
            at = at.add(step);
            if (!w.getBlockState(net.minecraft.util.math.BlockPos.ofFloored(at)).getCollisionShape(w,
                    net.minecraft.util.math.BlockPos.ofFloored(at)).isEmpty()) return;
            Fx.burst(w, Power.WATER, at, 4, 0.1);
            for (LivingEntity e : enemies(owner, 22)) {
                if (e.getBoundingBox().expand(0.4).contains(at)) {
                    hit(owner, e, 7);
                    push(e, step, 0.8, 0.3);
                    return;
                }
            }
        }
    }

    public static void whirlpool(LivingEntity owner) {
        ServerWorld w = (ServerWorld) owner.getWorld();
        Vec3d center = owner.getPos().add(owner.getRotationVec(1f).multiply(5));
        for (int i = 0; i < 60; i++) {
            double a = i * 0.5, r = 0.3 + i * 0.05;
            Fx.burst(w, Power.WATER, center.add(Math.cos(a) * r, i * 0.04, Math.sin(a) * r), 3, 0.1);
        }
        Fx.sound(owner, SoundEvents.ENTITY_PLAYER_SPLASH, 1.5f, 0.7f);
        for (LivingEntity e : enemies(owner, 10)) {
            if (e.getPos().distanceTo(center) < 5) {
                push(e, center.subtract(e.getPos()), 0.8, 0.4);
                hit(owner, e, 5);
            }
        }
    }

    public static void thornBurst(LivingEntity owner) {
        ServerWorld w = (ServerWorld) owner.getWorld();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8;
            Fx.spike(w, owner.getPos().add(Math.cos(a) * 1.5, 0, Math.sin(a) * 1.5), 1.2);
        }
        for (LivingEntity e : enemies(owner, 4)) hit(owner, e, 4);
    }
}
