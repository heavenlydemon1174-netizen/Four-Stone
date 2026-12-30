package id.fourstones.client;

import id.fourstones.*;
import net.minecraft.client.model.*;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModelLayer;
import net.minecraft.client.render.entity.model.SinglePartEntityModel;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.MathHelper;
import java.util.EnumMap;
import java.util.Map;

public class BossModel extends SinglePartEntityModel<BossEntity> {
    public static final Map<Power, EntityModelLayer> LAYERS = new EnumMap<>(Power.class);
    static {
        for (Power p : Power.values()) LAYERS.put(p, new EntityModelLayer(FourStones.id(p.id + "_boss"), "main"));
    }

    private final ModelPart root, head, rightArm, leftArm, rightLeg, leftLeg;

    public BossModel(ModelPart root) {
        this.root = root;
        head = root.getChild("head");
        rightArm = root.getChild("right_arm");
        leftArm = root.getChild("left_arm");
        rightLeg = root.getChild("right_leg");
        leftLeg = root.getChild("left_leg");
    }

    private static ModelPartBuilder box(int u, int v, float x, float y, float z, float w, float h, float d) {
        return ModelPartBuilder.create().uv(u, v).cuboid(x, y, z, w, h, d);
    }

    public static TexturedModelData data(Power power) {
        ModelData md = new ModelData();
        ModelPartData r = md.getRoot();
        ModelPartData head = r.addChild("head", box(0, 0, -4, -8, -4, 8, 8, 8), ModelTransform.pivot(0, 0, 0));
        ModelPartData body = r.addChild("body", box(16, 16, -5, 0, -3, 10, 12, 6), ModelTransform.pivot(0, 0, 0));
        ModelPartData ra = r.addChild("right_arm", box(48, 16, -4, -2, -2, 4, 13, 4), ModelTransform.pivot(-5, 2, 0));
        ModelPartData la = r.addChild("left_arm", box(48, 16, 0, -2, -2, 4, 13, 4), ModelTransform.pivot(5, 2, 0));
        r.addChild("right_leg", box(0, 16, -2, 0, -2, 4, 12, 4), ModelTransform.pivot(-2.5f, 12, 0));
        r.addChild("left_leg", box(0, 16, -2, 0, -2, 4, 12, 4), ModelTransform.pivot(2.5f, 12, 0));

        switch (power) {
            case MIGHT -> {   // tanduk, bahu raksasa, sayap-jubah
                head.addChild("horn_r", box(32, 0, -1, -6, -1, 2, 6, 2), ModelTransform.of(-4, -6, 0, 0, 0, -0.6f));
                head.addChild("horn_l", box(32, 0, -1, -6, -1, 2, 6, 2), ModelTransform.of(4, -6, 0, 0, 0, 0.6f));
                ra.addChild("pad", box(0, 34, -5, -4, -3, 6, 5, 6), ModelTransform.NONE);
                la.addChild("pad", box(0, 34, -1, -4, -3, 6, 5, 6), ModelTransform.NONE);
                body.addChild("wing_r", box(24, 34, -14, 0, 0, 14, 20, 1), ModelTransform.of(-1, 1, 3, 0.2f, 0.5f, 0.15f));
                body.addChild("wing_l", box(24, 34, 0, 0, 0, 14, 20, 1), ModelTransform.of(1, 1, 3, 0.2f, -0.5f, -0.15f));
            }
            case TIME -> {    // halo jam dan busur
                head.addChild("halo_top", box(0, 34, -7, -1, 0, 14, 2, 1), ModelTransform.pivot(0, -12, 4));
                head.addChild("halo_bottom", box(0, 34, -7, -1, 0, 14, 2, 1), ModelTransform.pivot(0, 1, 4));
                head.addChild("halo_r", box(32, 34, -1, -5.5f, 0, 2, 11, 1), ModelTransform.pivot(-8, -5.5f, 4));
                head.addChild("halo_l", box(32, 34, -1, -5.5f, 0, 2, 11, 1), ModelTransform.pivot(8, -5.5f, 4));
                ModelPartData bow = la.addChild("bow", box(40, 34, -0.5f, -6, -1, 1, 12, 2), ModelTransform.pivot(2, 11, -3));
                bow.addChild("tip_top", box(48, 34, -0.5f, -7, -1, 1, 7, 2), ModelTransform.of(0, -6, 0, -0.6f, 0, 0));
                bow.addChild("tip_bottom", box(48, 34, -0.5f, 0, -1, 1, 7, 2), ModelTransform.of(0, 6, 0, 0.6f, 0, 0));
            }
            case WATER -> {   // sirip dan pedang besar
                head.addChild("fin", box(0, 34, -0.5f, -6, -3, 1, 6, 9), ModelTransform.pivot(0, -7, 0));
                body.addChild("back_fin", box(20, 34, -0.5f, 0, 0, 1, 10, 6), ModelTransform.pivot(0, 1, 3));
                ModelPartData sword = ra.addChild("sword", box(36, 34, -1.5f, -1, -22, 3, 1, 20), ModelTransform.pivot(-2, 10, 0));
                sword.addChild("guard", box(0, 50, -4, -1.5f, -3, 8, 2, 2), ModelTransform.NONE);
                sword.addChild("grip", box(20, 50, -1, -1.5f, -1, 2, 2, 5), ModelTransform.NONE);
            }
            case THORNS -> {  // duri di seluruh armor
                for (int i = 0; i < 3; i++) {
                    head.addChild("spike" + i, box(32, 0, -1, -5, -1, 2, 5, 2),
                            ModelTransform.of(-3 + 3 * i, -8, 0, 0, 0, (i - 1) * 0.4f));
                    body.addChild("back" + i, box(32, 0, -1, -1, 0, 2, 2, 6),
                            ModelTransform.of(-3 + 3 * i, 2 + 4 * i, 3, -0.3f, 0, 0));
                }
                for (int i = 0; i < 2; i++) {
                    ra.addChild("thorn" + i, box(0, 34, -5, -1, -1, 5, 2, 2), ModelTransform.of(-3, i * 6, 0, 0, 0, 0.4f));
                    la.addChild("thorn" + i, box(0, 34, 0, -1, -1, 5, 2, 2), ModelTransform.of(3, i * 6, 0, 0, 0, -0.4f));
                }
            }
        }
        return TexturedModelData.of(md, 80, 64);
    }

    @Override
    public ModelPart getPart() { return root; }

    @Override
    public void setAngles(BossEntity e, float limb, float distance, float age, float yaw, float pitch) {
        head.yaw = yaw * MathHelper.RADIANS_PER_DEGREE;
        head.pitch = pitch * MathHelper.RADIANS_PER_DEGREE;
        rightLeg.pitch = MathHelper.cos(limb * 0.66f) * 1.2f * distance;
        leftLeg.pitch = -rightLeg.pitch;
        float swing = (float) Math.sin(handSwingProgress * Math.PI);
        rightArm.pitch = -rightLeg.pitch * 0.7f - swing * 1.8f;
        leftArm.pitch = rightLeg.pitch * 0.7f;
        rightArm.roll = 0.05f + MathHelper.sin(age * 0.07f) * 0.05f;
        leftArm.roll = -rightArm.roll;
    }
}
