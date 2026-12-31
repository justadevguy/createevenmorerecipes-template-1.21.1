package com.more_recipes.even_more_recipes.arsenal.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.arsenal.Arsenal;
import com.more_recipes.even_more_recipes.arsenal.ScoutDrone;
import com.more_recipes.even_more_recipes.mobkit.client.MobKitClient;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.client.renderer.entity.MobRenderer;

public final class ArsenalClient {
    private ArsenalClient() {
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "textures/entity/arsenal/" + name + ".png");
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(Arsenal.SHELL.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(Arsenal.COMPANION.get(),
            context -> MobKitClient.walker(context, texture("walker_companion"), 0.55F));
        event.registerEntityRenderer(Arsenal.DRONE.get(), DroneRenderer::new);
    }

    private static class DroneRenderer extends MobRenderer<ScoutDrone, DroneModel> {
        DroneRenderer(EntityRendererProvider.Context context) {
            super(context, new DroneModel(), 0.25F);
        }

        @Override
        public ResourceLocation getTextureLocation(ScoutDrone entity) {
            return texture("scout_drone");
        }
    }

    private static class DroneModel extends HierarchicalModel<ScoutDrone> {
        private final ModelPart root;

        DroneModel() {
            MeshDefinition mesh = new MeshDefinition();
            PartDefinition parts = mesh.getRoot();
            parts.addOrReplaceChild("body", box(0, 16, -4, 17, -4, 8, 5, 8), PartPose.ZERO);
            parts.addOrReplaceChild("eye", box(32, 0, -2, 18, -5, 4, 2, 1), PartPose.ZERO);
            parts.addOrReplaceChild("arms", box(0, 34, -9, 18, -1, 18, 1, 2).texOffs(0, 34).addBox(-1, 18, -9, 2, 1, 18), PartPose.ZERO);
            String[] names = {"a", "b", "c", "d"};
            float[][] at = {{-9, 0}, {9, 0}, {0, -9}, {0, 9}};
            for (int i = 0; i < 4; i++)
                parts.addOrReplaceChild(names[i], box(32, 40, -4, 0, -0.5F, 8, 1, 1), PartPose.offset(at[i][0], 16, at[i][1]));
            root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        }

        private static CubeListBuilder box(int u, int v, float x, float y, float z, int w, int h, int d) {
            return CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d);
        }

        @Override
        public ModelPart root() {
            return root;
        }

        @Override
        public void setupAnim(ScoutDrone drone, float swing, float amount, float age, float headYaw, float headPitch) {
            for (String name : new String[] {"a", "b", "c", "d"})
                root.getChild(name).yRot = age * 1.9F;
        }
    }
}
