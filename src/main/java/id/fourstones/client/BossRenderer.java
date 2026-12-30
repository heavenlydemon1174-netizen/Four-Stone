package id.fourstones.client;

import id.fourstones.*;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.MobEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class BossRenderer extends MobEntityRenderer<BossEntity, BossModel> {
    private final Identifier texture;

    public BossRenderer(EntityRendererFactory.Context ctx, Power power) {
        super(ctx, new BossModel(ctx.getPart(BossModel.LAYERS.get(power))), 0.9f);
        texture = FourStones.id("textures/entity/" + power.id + "_boss.png");
    }

    @Override
    public Identifier getTexture(BossEntity entity) { return texture; }

    @Override
    protected void scale(BossEntity entity, MatrixStack matrices, float amount) {
        matrices.scale(1.5f, 1.5f, 1.5f);
    }
}
