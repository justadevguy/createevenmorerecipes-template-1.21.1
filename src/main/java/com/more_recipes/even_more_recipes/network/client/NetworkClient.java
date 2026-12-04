package com.more_recipes.even_more_recipes.network.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.network.NetworkTier;
import com.more_recipes.even_more_recipes.network.crate.CargoCrateItem;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportRenderer;
import com.simibubi.create.content.logistics.packagePort.frogport.FrogportVisual;
import com.simibubi.create.content.logistics.packagePort.postbox.PostboxRenderer;
import com.simibubi.create.content.logistics.packager.PackagerRenderer;
import com.simibubi.create.content.logistics.packager.PackagerVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client hooks of the Network tier, called from CreateEvenMoreRecipesClient. */
public final class NetworkClient {

    /** Client mod construction, before models load. */
    public static void init() {
        CargoFrogportPartials.init();
        // Create draws packages (on chains, held by frogports, as entities) with partials looked up by item id, and
        // only registers its own styles. Add the crate's box and Create's matching 12x12 rigging.
        ResourceLocation crate = ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "cargo_crate");
        AllPartialModels.PACKAGES.put(crate,
            PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "item/cargo_crate")));
        // Create's own 12x12 cardboard entry (Create's client constructor runs before ours, as we depend on it).
        PartialModel rigging = AllPartialModels.PACKAGE_RIGGING.get(Create.asResource("cardboard_package_12x12"));
        AllPartialModels.PACKAGE_RIGGING.put(crate, rigging != null ? rigging : PartialModel.of(CargoCrateItem.STYLE.getRiggingModel()));
    }

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(NetworkTier.CARGO_PACKAGER_BE.get(), PackagerRenderer::new);
        // Frog, tongue and package (FrogportRendererMixin picks the teal parts) and the address nameplate.
        event.registerBlockEntityRenderer(NetworkTier.CARGO_FROGPORT_BE.get(), FrogportRenderer::new);
        // The flag, raised while the postbox holds packages.
        event.registerBlockEntityRenderer(NetworkTier.CARGO_POSTBOX_BE.get(), PostboxRenderer::new);
        // Also draws the product filter and value boxes (a SmartBlockEntityRenderer).
        event.registerBlockEntityRenderer(NetworkTier.PRODUCTION_PORT_BE.get(), PackagerRenderer::new);
    }

    public static void registerVisuals() {
        SimpleBlockEntityVisualizer.builder(NetworkTier.CARGO_PACKAGER_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        SimpleBlockEntityVisualizer.builder(NetworkTier.PRODUCTION_PORT_BE.get())
            .factory(PackagerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
        // Like Create, keep the vanilla renderer on: it draws the address nameplate.
        SimpleBlockEntityVisualizer.builder(NetworkTier.CARGO_FROGPORT_BE.get())
            .factory(FrogportVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }

    private NetworkClient() {}
}
