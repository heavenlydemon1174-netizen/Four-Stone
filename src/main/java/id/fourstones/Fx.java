package id.fourstones;

import net.minecraft.entity.Entity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class Fx {
    public static DustParticleEffect dust(Power p, float size) {
        return new DustParticleEffect(new Vector3f(
                (p.color >> 16 & 255) / 255f, (p.color >> 8 & 255) / 255f, (p.color & 255) / 255f), size);
    }

    public static void burst(ServerWorld w, Power p, Vec3d at, int count, double spread) {
        w.spawnParticles(dust(p, 1.5f), at.x, at.y, at.z, count, spread, spread / 2, spread, 0.1);
    }

    public static void ring(ServerWorld w, Power p, Vec3d center, double radius) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48;
            w.spawnParticles(dust(p, 2f), center.x + Math.cos(a) * radius, center.y + 0.2,
                    center.z + Math.sin(a) * radius, 2, 0.1, 0.1, 0.1, 0);
        }
    }

    public static void spike(ServerWorld w, Vec3d base, double height) {
        ThornSpikeEntity spike = Content.THORN_SPIKE.create(w);
        if (spike == null) return;
        spike.refreshPositionAndAngles(base.x, base.y, base.z, 0, 0);
        spike.setHeightScale((float) (height / 1.8));
        w.spawnEntity(spike);
        burst(w, Power.THORNS, base.add(0, 0.2, 0), 8, 0.3);
    }

    public static void sound(Entity e, SoundEvent s, float volume, float pitch) {
        e.getWorld().playSound(null, e.getX(), e.getY(), e.getZ(), s, SoundCategory.PLAYERS, volume, pitch);
    }
}
