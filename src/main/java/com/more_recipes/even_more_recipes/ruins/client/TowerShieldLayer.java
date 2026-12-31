package com.more_recipes.even_more_recipes.ruins.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.ruins.ShieldBearer;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vindicator;

/** A tall plate held in front of the Bulwark; it hangs low while the guard is open. */
public class TowerShieldLayer extends RenderLayer<Vindicator, IllagerModel<Vindicator>> {
    private final ResourceLocation texture;
    private final ModelPart shield;

    public TowerShieldLayer(RenderLayerParent<Vindicator, IllagerModel<Vindicator>> parent, ResourceLocation texture) {
        super(parent);
        this.texture = texture;
        MeshDefinition mesh = new MeshDefinition();
        mesh.getRoot().addOrReplaceChild("shield",
            CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, 0.0F, -8.0F, 14.0F, 22.0F, 2.0F), PartPose.ZERO);
        this.shield = LayerDefinition.create(mesh, 64, 32).bakeRoot();
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffer, int light, Vindicator entity, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        boolean down = entity instanceof ShieldBearer bearer && bearer.isShieldDown();
        pose.pushPose();
        if (down)
            pose.translate(0.45F, 0.45F, 0.1F);
        else
            pose.translate(0.0F, 0.05F, 0.0F);
        shield.render(pose, buffer.getBuffer(RenderType.entityCutout(texture)), light,
            LivingEntityRenderer.getOverlayCoords(entity, 0.0F));
        pose.popPose();
    }
}
