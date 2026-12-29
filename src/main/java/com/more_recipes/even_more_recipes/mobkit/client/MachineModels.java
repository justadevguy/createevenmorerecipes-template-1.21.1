package com.more_recipes.even_more_recipes.mobkit.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import com.mojang.blaze3d.vertex.PoseStack;

/**
 * The two machine bases, the walker and the turret. Textures are 128x64; the glowing core is always the box at (0, 0)
 * and the sensor the box at (32, 0), which gen_enemies.py paints.
 */
final class MachineModels {
    private MachineModels() {
    }

    static final class Renderer extends MobRenderer<Mob, Model> {
        private final ResourceLocation skin;
        float scale = 1;

        Renderer(EntityRendererProvider.Context context, boolean walker, ResourceLocation skin) {
            super(context, new Model(walker ? walker() : turret(), walker), walker ? 1.1F : 0.6F);
            this.skin = skin;
        }

        @Override
        public ResourceLocation getTextureLocation(Mob entity) {
            return skin;
        }

        @Override
        protected void scale(Mob entity, PoseStack pose, float partialTick) {
            pose.scale(scale, scale, scale);
        }
    }

    static final class Model extends HierarchicalModel<Mob> {
        private final ModelPart root;
        private final boolean walker;

        Model(ModelPart root, boolean walker) {
            this.root = root;
            this.walker = walker;
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(Mob mob, float swing, float amount, float age, float headYaw, float headPitch) {
            if (walker) {
                root.getChild("left_leg").xRot = Mth.cos(swing * 0.5F) * 0.9F * amount;
                root.getChild("right_leg").xRot = -Mth.cos(swing * 0.5F) * 0.9F * amount;
                root.getChild("guns").xRot = headPitch * Mth.DEG_TO_RAD * 0.5F;
            } else {
                ModelPart head = root.getChild("head");
                head.yRot = headYaw * Mth.DEG_TO_RAD;
                head.xRot = headPitch * Mth.DEG_TO_RAD;
            }
        }
    }

    private static CubeListBuilder box(int u, int v, float x, float y, float z, int w, int h, int d) {
        return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
    }

    /** The front is -z and the ground is y = 24. */
    private static ModelPart walker() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("torso", box(0, 16, -11, -10, -8, 22, 16, 16), PartPose.ZERO);
        root.addOrReplaceChild("cockpit", box(76, 16, -6, -18, -9, 12, 8, 10), PartPose.ZERO);
        root.addOrReplaceChild("eye", box(32, 0, -3, -16, -10, 6, 2, 1), PartPose.ZERO);
        root.addOrReplaceChild("core", box(0, 0, -4, -6, 8, 8, 8, 4), PartPose.ZERO);
        root.addOrReplaceChild("left_leg", box(76, 34, -3, 0, -4, 6, 18, 8), PartPose.offset(7, 6, 0));
        root.addOrReplaceChild("right_leg", box(76, 34, -3, 0, -4, 6, 18, 8), PartPose.offset(-7, 6, 0));
        root.addOrReplaceChild("guns", box(0, 46, 11, -2, -13, 4, 4, 14).texOffs(0, 46).addBox(-15, -2, -13, 4, 4, 14),
            PartPose.offset(0, -4, 0));
        return LayerDefinition.create(mesh, 128, 64).bakeRoot();
    }

    private static ModelPart turret() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("plate", box(0, 16, -7, 21, -7, 14, 3, 14), PartPose.ZERO);
        root.addOrReplaceChild("post", box(56, 16, -2, 13, -2, 4, 8, 4), PartPose.ZERO);
        PartDefinition head = root.addOrReplaceChild("head", box(0, 34, -5, -4, -5, 10, 8, 10), PartPose.offset(0, 9, 0));
        head.addOrReplaceChild("barrel", box(40, 34, -2, -1, -17, 4, 4, 12), PartPose.ZERO);
        head.addOrReplaceChild("eye", box(32, 0, -3, -3, -6, 6, 2, 1), PartPose.ZERO);
        head.addOrReplaceChild("core", box(0, 0, -4, -3, 5, 8, 6, 2), PartPose.ZERO);
        return LayerDefinition.create(mesh, 128, 64).bakeRoot();
    }
}
