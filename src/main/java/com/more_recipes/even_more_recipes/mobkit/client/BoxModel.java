package com.more_recipes.even_more_recipes.mobkit.client;

import com.more_recipes.even_more_recipes.mobkit.BodyEntity;
import com.more_recipes.even_more_recipes.mobkit.BoxSpec;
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

import java.util.ArrayList;
import java.util.List;

/** The model of a {@link BoxSpec}: one model part per box, turning about the pivot its animation needs. */
public class BoxModel<T extends Mob> extends HierarchicalModel<T> {
    private final BoxSpec spec;
    private final ModelPart root;
    private final List<ModelPart> boxes = new ArrayList<>();

    public BoxModel(BoxSpec spec) {
        this.spec = spec;
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        for (int i = 0; i < spec.cubes().size(); i++) {
            BoxSpec.Cube c = spec.cubes().get(i);
            // model space: y down with the ground at 24, z backwards
            float x = c.x(), y = 24 - c.y() - c.h(), z = -c.z() - c.d();
            float px = x + c.w() / 2F, pz = z + c.d() / 2F;
            float py = c.anim().startsWith("leg") || c.anim().startsWith("arm") ? y : c.anim().equals("head") ? y + c.h()
                : y + c.h() / 2F;
            top.addOrReplaceChild("box" + i, CubeListBuilder.create().texOffs(c.u(), c.v())
                .addBox(x - px, y - py, z - pz, c.w(), c.h(), c.d()), PartPose.offset(px, py, pz));
        }
        root = LayerDefinition.create(mesh, spec.textureWidth(), spec.textureHeight()).bakeRoot();
        for (int i = 0; i < spec.cubes().size(); i++)
            boxes.add(root.getChild("box" + i));
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T mob, float swing, float amount, float age, float headYaw, float headPitch) {
        float step = Mth.cos(swing * 0.5F) * 0.9F * amount;
        for (int i = 0; i < boxes.size(); i++) {
            BoxSpec.Cube cube = spec.cubes().get(i);
            ModelPart box = boxes.get(i);
            box.resetPose();
            box.visible = true;
            switch (cube.anim()) {
                case "leg_l", "arm_r" -> box.xRot = step;
                case "leg_r", "arm_l" -> box.xRot = -step;
                case "head" -> {
                    box.yRot = headYaw * Mth.DEG_TO_RAD;
                    box.xRot = headPitch * Mth.DEG_TO_RAD;
                }
                case "spin" -> box.yRot = age * 1.2F;
                case "roll" -> box.zRot = age * 0.8F;
                case "bob" -> box.y += Mth.sin(age * 0.15F);
                default -> {
                }
            }
        }
        if (mob instanceof BodyEntity body)
            for (int p = 0; p < body.body.parts().size(); p++)
                if (!body.intact(p))
                    for (int i = 0; i < boxes.size(); i++)
                        if (body.body.parts().get(p).cubes().contains(spec.cubes().get(i).name()))
                            boxes.get(i).visible = false;
    }

    public static class Renderer<T extends Mob> extends MobRenderer<T, BoxModel<T>> {
        private final ResourceLocation skin;

        public Renderer(EntityRendererProvider.Context context, BoxSpec spec, ResourceLocation skin, float shadow) {
            super(context, new BoxModel<>(spec), shadow);
            this.skin = skin;
        }

        @Override
        public ResourceLocation getTextureLocation(T entity) {
            return skin;
        }
    }
}
