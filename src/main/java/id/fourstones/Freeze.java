package id.fourstones;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.util.math.Vec3d;
import java.util.*;

/** Membekukan waktu: AI mob dimatikan sementara lalu dipulihkan. */
public final class Freeze {
    private static final String TAG = "fourstones_frozen";
    private static final Map<MobEntity, Integer> FROZEN = new HashMap<>();

    public static void apply(LivingEntity target, int ticks) {
        if (target instanceof MobEntity mob && !(mob instanceof BossEntity)
                && (!mob.isAiDisabled() || mob.getCommandTags().contains(TAG))) {
            mob.addCommandTag(TAG);
            mob.setAiDisabled(true);
            mob.setVelocity(Vec3d.ZERO);
            FROZEN.merge(mob, ticks, Math::max);
        } else {
            // pemain dan boss tidak dibekukan penuh, hanya sangat diperlambat
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, ticks, 3));
            target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, ticks, 0));
        }
    }

    private static void thaw(MobEntity mob) {
        mob.setAiDisabled(false);
        mob.removeScoreboardTag(TAG);
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server ->
            FROZEN.entrySet().removeIf(e -> {
                e.setValue(e.getValue() - 1);
                if (e.getValue() > 0 && e.getKey().isAlive()) return false;
                thaw(e.getKey());
                return true;
            }));
        // pengaman jika chunk di-unload atau server mati saat mob masih beku
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof MobEntity mob && mob.getCommandTags().contains(TAG)) thaw(mob);
        });
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            FROZEN.keySet().forEach(Freeze::thaw);
            FROZEN.clear();
        });
    }
}
