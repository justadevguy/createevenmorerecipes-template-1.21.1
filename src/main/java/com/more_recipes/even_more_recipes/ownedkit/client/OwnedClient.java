package com.more_recipes.even_more_recipes.ownedkit.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.mobkit.client.BoxModel;
import com.more_recipes.even_more_recipes.ownedkit.GeneratedOwned;
import com.more_recipes.even_more_recipes.ownedkit.OwnedKit;
import com.more_recipes.even_more_recipes.ownedkit.OwnedSpec;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Renderers of owned_table.py. */
public final class OwnedClient {
    private OwnedClient() {
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(OwnedKit.SHELL.get(), ThrownItemRenderer::new);
        for (OwnedSpec spec : GeneratedOwned.OWNED) {
            if (spec.gun())
                continue;
            ResourceLocation skin = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID,
                "textures/entity/owned/" + spec.id() + ".png");
            event.registerEntityRenderer(OwnedKit.MACHINES.get(spec.id()).get(),
                context -> new BoxModel.Renderer<>(context, spec.model(), skin, spec.width() / 2));
        }
    }
}
