package id.fourstones.client.mixin;

import id.fourstones.client.FlightAnim;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Memiringkan badan ke depan sesuai kecepatan terbang. */
@Mixin(PlayerEntityRenderer.class)
public class PlayerRendererMixin {
    @Inject(method = "setupTransforms(Lnet/minecraft/client/network/AbstractClientPlayerEntity;Lnet/minecraft/client/util/math/MatrixStack;FFF)V",
            at = @At("TAIL"))
    private void fourstones$tilt(AbstractClientPlayerEntity player, MatrixStack matrices, float age,
                                 float bodyYaw, float tickDelta, CallbackInfo ci) {
        float tilt = FlightAnim.amount(player, tickDelta) * FlightAnim.speed(player, tickDelta);
        if (tilt <= 0.01f) return;
        matrices.translate(0, 0.9, 0);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-70f * tilt));
        matrices.translate(0, -0.9, 0);
    }
}
