package id.fourstones.client;

import id.fourstones.FourStones;
import id.fourstones.ThornSpikeEntity;
import net.minecraft.client.model.*;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

public class ThornSpikeRenderer extends EntityRenderer<ThornSpikeEntity> {
    private static final Identifier TEXTURE = FourStones.id("textures/entity/gear_green.png");
    private final ModelPart spike;

    public ThornSpikeRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        ModelData data = new ModelData();
        data.getRoot().addChild("main", ModelPartBuilder.create().uv(0, 0)
                .cuboid(-3, 0, -3, 6, 8, 6)
                .cuboid(-2, 8, -2, 4, 8, 4)
                .cuboid(-1, 16, -1, 2, 8, 2)
                .cuboid(-0.5f, 24, -0.5f, 1, 5, 1), ModelTransform.NONE);
        spike = TexturedModelData.of(data, 64, 64).createModel();
    }

    @Override
    public void render(ThornSpikeEntity entity, float yaw, float delta, MatrixStack matrices,
                       VertexConsumerProvider consumers, int light) {
        float t = entity.age + delta;
        // naik cepat, diam, lalu masuk lagi ke tanah
        float rise = MathHelper.clamp(Math.min(t / 4f, (ThornSpikeEntity.LIFE - t) / 8f), 0, 1);
        matrices.push();
        matrices.scale(1, rise * entity.getHeightScale(), 1);
        spike.render(matrices, consumers.getBuffer(RenderLayer.getEntityCutoutNoCull(TEXTURE)),
                light, OverlayTexture.DEFAULT_UV);
        matrices.pop();
        super.render(entity, yaw, delta, matrices, consumers, light);
    }

    @Override
    public Identifier getTexture(ThornSpikeEntity entity) { return TEXTURE; }
}
