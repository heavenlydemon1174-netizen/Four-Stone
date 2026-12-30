package id.fourstones.client;

import id.fourstones.FourStones;
import id.fourstones.Power;
import net.minecraft.client.model.*;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;

/** Jubah sayap merah dan armor duri hijau. Hanya visual, armor asli tidak diganti. */
public class PowerGear extends FeatureRenderer<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> {
    private final ModelPart wings = wings();
    private final ModelPart helmet = build(new float[][]{
            {-4.5f, -8.5f, -4.5f, 9, 3, 9}, {-4.5f, -5.5f, 2.5f, 9, 6, 2},
            {-1, -12, -1, 2, 4, 2}, {-4, -11, -1, 1, 3, 1}, {3, -11, -1, 1, 3, 1}});
    private final ModelPart chest = build(new float[][]{
            {-4.5f, -0.5f, -2.5f, 9, 11, 5}, {-3, 2, 2, 1, 1, 5}, {2, 2, 2, 1, 1, 5}, {-0.5f, 6, 2, 1, 1, 5}});
    private final ModelPart rightArm = build(new float[][]{
            {-3.5f, -2.5f, -2.5f, 5, 6, 5}, {-7, -1, -0.5f, 4, 1, 1}, {-2, -5, -0.5f, 1, 3, 1}});
    private final ModelPart leftArm = build(new float[][]{
            {-1.5f, -2.5f, -2.5f, 5, 6, 5}, {3, -1, -0.5f, 4, 1, 1}, {1, -5, -0.5f, 1, 3, 1}});
    private final ModelPart leg = build(new float[][]{
            {-2.5f, 6, -2.5f, 5, 6.5f, 5}, {-0.5f, 7, -5, 1, 1, 3}});

    public PowerGear(FeatureRendererContext<AbstractClientPlayerEntity, PlayerEntityModel<AbstractClientPlayerEntity>> ctx) {
        super(ctx);
    }

    private static ModelPart build(float[][] boxes) {
        ModelData data = new ModelData();
        ModelPartBuilder b = ModelPartBuilder.create().uv(0, 0);
        for (float[] c : boxes) b.cuboid(c[0], c[1], c[2], c[3], c[4], c[5]);
        data.getRoot().addChild("main", b, ModelTransform.NONE);
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    private static ModelPart wings() {
        ModelData data = new ModelData();
        ModelPartData r = data.getRoot().addChild("right",
                ModelPartBuilder.create().uv(0, 0).cuboid(-9, -1, 0, 9, 18, 1), ModelTransform.pivot(-0.5f, 1, 2.5f));
        r.addChild("tip", ModelPartBuilder.create().uv(24, 0).cuboid(-11, -1, 0, 11, 15, 1),
                ModelTransform.pivot(-9, 0, 0));
        ModelPartData l = data.getRoot().addChild("left",
                ModelPartBuilder.create().uv(0, 24).cuboid(0, -1, 0, 9, 18, 1), ModelTransform.pivot(0.5f, 1, 2.5f));
        l.addChild("tip", ModelPartBuilder.create().uv(24, 24).cuboid(0, -1, 0, 11, 15, 1),
                ModelTransform.pivot(9, 0, 0));
        return TexturedModelData.of(data, 64, 64).createModel();
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider consumers, int light,
                       AbstractClientPlayerEntity player, float limb, float distance, float delta,
                       float age, float yaw, float pitch) {
        ClientState.Info info = ClientState.PLAYERS.get(player.getUuid());
        if (info == null || info.power() == null || player.isInvisible()) return;
        var model = getContextModel();
        if (info.power() == Power.MIGHT) {
            VertexConsumer vc = consumer(consumers, "red");
            float fly = FlightAnim.amount(player, delta), fast = FlightAnim.speed(player, delta);
            float beat = FlightAnim.flap(player, delta);
            float wave = MathHelper.sin(beat);
            // terlipat di punggung, terbentang saat melayang, tersapu ke belakang saat melaju
            float open = MathHelper.lerp(fly, 1.25f, MathHelper.lerp(fast, 0.35f, 0.75f));
            float stroke = wave * MathHelper.lerp(fly, 0.05f, MathHelper.lerp(fast, 0.55f, 0.2f));
            float fold = MathHelper.lerp(fly, 1.5f, 0.15f + Math.max(0, MathHelper.cos(beat)) * 0.45f);
            ModelPart r = wings.getChild("right"), l = wings.getChild("left");
            r.yaw = open + stroke;
            l.yaw = -r.yaw;
            r.roll = fly * wave * 0.15f;
            l.roll = -r.roll;
            r.getChild("tip").yaw = fold;
            l.getChild("tip").yaw = -fold;
            matrices.push();
            model.body.rotate(matrices);
            wings.render(matrices, vc, LightmapTextureManager.MAX_LIGHT_COORDINATE, OverlayTexture.DEFAULT_UV);
            matrices.pop();
        } else if (info.power() == Power.THORNS) {
            VertexConsumer vc = consumer(consumers, "green");
            attach(matrices, vc, light, model.head, helmet);
            attach(matrices, vc, light, model.body, chest);
            attach(matrices, vc, light, model.rightArm, rightArm);
            attach(matrices, vc, light, model.leftArm, leftArm);
            attach(matrices, vc, light, model.rightLeg, leg);
            attach(matrices, vc, light, model.leftLeg, leg);
        }
    }

    private static VertexConsumer consumer(VertexConsumerProvider consumers, String name) {
        return consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(
                FourStones.id("textures/entity/gear_" + name + ".png")));
    }

    private static void attach(MatrixStack matrices, VertexConsumer vc, int light, ModelPart bone, ModelPart gear) {
        matrices.push();
        bone.rotate(matrices);
        gear.render(matrices, vc, light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
    }
}
