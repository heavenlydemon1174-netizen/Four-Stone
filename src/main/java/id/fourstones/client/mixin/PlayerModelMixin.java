package id.fourstones.client.mixin;

import id.fourstones.client.FlightAnim;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pose terbang: tangan ke depan saat melaju, merentang saat melayang. */
@Mixin(PlayerEntityModel.class)
public class PlayerModelMixin {
    @Inject(method = "setAngles(Lnet/minecraft/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void fourstones$flightPose(LivingEntity entity, float limb, float distance, float age,
                                       float yaw, float pitch, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayerEntity player)) return;
        float tickDelta = age - player.age;
        float fly = FlightAnim.amount(player, tickDelta);
        if (fly <= 0.01f) return;
        float fast = FlightAnim.speed(player, tickDelta);
        PlayerEntityModel<?> m = (PlayerEntityModel<?>) (Object) this;
        float bob = MathHelper.sin(age * 0.15f) * 0.06f;

        // tangan yang sedang menyerang atau memakai item tidak diubah
        if (m.handSwingProgress <= 0 && !player.isUsingItem()) {
            m.rightArm.pitch = MathHelper.lerp(fly, m.rightArm.pitch, MathHelper.lerp(fast, bob, -2.9f));
            m.rightArm.roll = MathHelper.lerp(fly, m.rightArm.roll, MathHelper.lerp(fast, 0.55f + bob, 0.08f));
            m.leftArm.pitch = MathHelper.lerp(fly, m.leftArm.pitch, MathHelper.lerp(fast, bob, 0.25f));
            m.leftArm.roll = MathHelper.lerp(fly, m.leftArm.roll, MathHelper.lerp(fast, -0.55f - bob, -0.15f));
        }
        m.rightLeg.pitch = MathHelper.lerp(fly, m.rightLeg.pitch, 0.12f + bob);
        m.leftLeg.pitch = MathHelper.lerp(fly, m.leftLeg.pitch, MathHelper.lerp(fast, 0.45f, 0.05f) - bob);
        m.head.pitch -= fly * fast * 0.9f;

        m.hat.copyTransform(m.head);
        m.rightSleeve.copyTransform(m.rightArm);
        m.leftSleeve.copyTransform(m.leftArm);
        m.rightPants.copyTransform(m.rightLeg);
        m.leftPants.copyTransform(m.leftLeg);
    }
}
