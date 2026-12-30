package id.fourstones.client;

import id.fourstones.Fx;
import id.fourstones.Power;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import java.util.*;

/** Status animasi per pemain, dihitung di client setiap tick. */
public final class FlightAnim {
    private static final class State {
        float fly, prevFly, speed, prevSpeed, flap, prevFlap;
        int airTicks, transform;
        Power last;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    public static void clear() { STATES.clear(); }

    public static float amount(AbstractClientPlayerEntity p, float delta) {
        State s = STATES.get(p.getUuid());
        return s == null ? 0 : MathHelper.lerp(MathHelper.clamp(delta, 0, 1), s.prevFly, s.fly);
    }

    public static float speed(AbstractClientPlayerEntity p, float delta) {
        State s = STATES.get(p.getUuid());
        return s == null ? 0 : MathHelper.lerp(MathHelper.clamp(delta, 0, 1), s.prevSpeed, s.speed);
    }

    public static float flap(AbstractClientPlayerEntity p, float delta) {
        State s = STATES.get(p.getUuid());
        return s == null ? 0 : MathHelper.lerp(MathHelper.clamp(delta, 0, 1), s.prevFlap, s.flap);
    }

    public static void tick(MinecraftClient client) {
        ClientWorld world = client.world;
        if (world == null || client.isPaused()) return;
        for (AbstractClientPlayerEntity p : world.getPlayers()) {
            ClientState.Info info = ClientState.PLAYERS.get(p.getUuid());
            Power power = info == null ? null : info.power();
            State s = STATES.computeIfAbsent(p.getUuid(), k -> new State());

            if (power != null && s.last != power) s.transform = 30;
            s.last = power;
            if (s.transform > 0 && power != null) transformation(world, p, power, --s.transform);

            s.prevFly = s.fly;
            s.prevSpeed = s.speed;
            s.prevFlap = s.flap;
            s.airTicks = p.isOnGround() ? 0 : s.airTicks + 1;
            boolean flying = power == Power.MIGHT && s.airTicks > 4 && !p.hasVehicle()
                    && !p.isTouchingWater() && !p.isFallFlying();
            double dx = p.getX() - p.prevX, dz = p.getZ() - p.prevZ;
            float speed = flying ? (float) MathHelper.clamp((Math.sqrt(dx * dx + dz * dz) - 0.1) / 0.4, 0, 1) : 0;
            s.fly += ((flying ? 1 : 0) - s.fly) * 0.2f;
            s.speed += (speed - s.speed) * 0.15f;

            float before = s.flap;
            // kepakan lambat saat melayang, cepat tapi pendek saat melaju
            s.flap += flying ? 0.28f + s.speed * 0.2f : 0.08f;

            if (flying) {
                if (Math.floor(before / MathHelper.TAU) != Math.floor(s.flap / MathHelper.TAU)) {
                    world.playSound(p.getX(), p.getY(), p.getZ(), SoundEvents.ENTITY_ENDER_DRAGON_FLAP,
                            SoundCategory.PLAYERS, 0.25f, 1.4f, false);
                }
                trail(world, p, s);
            }
            // gelombang saat mendarat
            if (power == Power.MIGHT && p.isOnGround() && s.prevFly > 0.6f) {
                for (int i = 0; i < 32; i++) {
                    double a = MathHelper.TAU * i / 32;
                    world.addParticle(ParticleTypes.CLOUD, p.getX(), p.getY() + 0.1, p.getZ(),
                            Math.cos(a) * 0.3, 0.02, Math.sin(a) * 0.3);
                    world.addParticle(Fx.dust(power, 1.8f), p.getX() + Math.cos(a) * 1.5, p.getY() + 0.1,
                            p.getZ() + Math.sin(a) * 1.5, 0, 0, 0);
                }
                s.fly = 0;
            }
        }
    }

    private static void trail(ClientWorld world, AbstractClientPlayerEntity p, State s) {
        double yaw = Math.toRadians(p.bodyYaw);
        Vec3d side = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
        Vec3d back = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw));
        for (int dir = -1; dir <= 1; dir += 2) {
            Vec3d tip = p.getPos().add(side.multiply(dir * 1.3)).add(back.multiply(0.4 + s.speed)).add(0, 1.1, 0);
            world.addParticle(Fx.dust(Power.MIGHT, 1.2f), tip.x, tip.y, tip.z, 0, 0, 0);
            if (s.speed > 0.6f) world.addParticle(ParticleTypes.FLAME, tip.x, tip.y, tip.z, 0, -0.02, 0);
        }
    }

    private static void transformation(ClientWorld world, AbstractClientPlayerEntity p, Power power, int left) {
        double height = (30 - left) / 30.0 * 2.2;
        for (int i = 0; i < 3; i++) {
            double a = left * 0.5 + i * MathHelper.TAU / 3;
            double r = 0.5 + left / 40.0;
            world.addParticle(Fx.dust(power, 1.5f), p.getX() + Math.cos(a) * r, p.getY() + height,
                    p.getZ() + Math.sin(a) * r, 0, 0, 0);
            world.addParticle(ParticleTypes.END_ROD, p.getX() + Math.cos(a) * r, p.getY() + height,
                    p.getZ() + Math.sin(a) * r, 0, 0.03, 0);
        }
    }
}
