package com.more_recipes.even_more_recipes.frontier.galvanized.client;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.frontier.galvanized.GalvanizedCasing;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogCTBehaviour;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogRenderer;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogVisual;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedCogwheelBlock;
import com.simibubi.create.content.kinetics.simpleRelays.encased.EncasedShaftBlock;
import com.simibubi.create.foundation.block.connected.AllCTTypes;
import com.simibubi.create.foundation.block.connected.CTModel;
import com.simibubi.create.foundation.block.connected.CTSpriteShiftEntry;
import com.simibubi.create.foundation.block.connected.CTSpriteShifter;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of FR11: the Galvanized Casing's connected textures (the same layout as the Steel Casing's), the model
 * swaps, and the renderers and Flywheel visuals of the encased blocks.
 */
public final class GalvanizedCasingClient {

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    public static final CTSpriteShiftEntry GALVANIZED_CASING = CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
        tex("galvanized_casing"), tex("galvanized_casing_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_SIDE = CTSpriteShifter.getCT(AllCTTypes.VERTICAL,
        tex("galvanized_encased_cogwheel_side"), tex("galvanized_encased_cogwheel_side_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_OTHERSIDE = CTSpriteShifter.getCT(AllCTTypes.HORIZONTAL,
        tex("galvanized_encased_cogwheel_side"), tex("galvanized_encased_cogwheel_side_connected"));

    private GalvanizedCasingClient() {}

    /** From the client mod constructor (sprite shifts exist before the atlases load): model swaps and event listeners. */
    public static void init(IEventBus modEventBus) {
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        models.register(GalvanizedCasing.GALVANIZED_CASING.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(GALVANIZED_CASING)));
        models.register(GalvanizedCasing.GALVANIZED_ENCASED_SHAFT.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(GALVANIZED_CASING)));
        models.register(GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL.getId(), model -> new CTModel(model,
            new EncasedCogCTBehaviour(GALVANIZED_CASING, Couple.create(ENCASED_COGWHEEL_SIDE, ENCASED_COGWHEEL_OTHERSIDE))));
        models.register(GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL.getId(),
            model -> new CTModel(model, new EncasedCogCTBehaviour(GALVANIZED_CASING)));
        modEventBus.addListener(GalvanizedCasingClient::registerRenderers);
        modEventBus.addListener(GalvanizedCasingClient::registerVisuals);
    }

    /** Fallback rendering, used when Flywheel instancing is turned off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(GalvanizedCasing.GALVANIZED_ENCASED_SHAFT_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL_BE.get(), EncasedCogRenderer::small);
        event.registerBlockEntityRenderer(GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL_BE.get(), EncasedCogRenderer::large);
    }

    /** Flywheel visuals (the normal path), and which casing sides join up with their neighbours. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(GalvanizedCasing.GALVANIZED_ENCASED_SHAFT_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::small)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::large)
            .skipVanillaRender(be -> true)
            .apply();

        event.enqueueWork(() -> {
            var connectivity = CreateClient.CASING_CONNECTIVITY;
            connectivity.makeCasing(GalvanizedCasing.GALVANIZED_CASING.get(), GALVANIZED_CASING);
            // The shaft's casing joins on every side except its two open ends.
            connectivity.make(GalvanizedCasing.GALVANIZED_ENCASED_SHAFT.get(), GALVANIZED_CASING,
                (state, face) -> face.getAxis() != state.getValue(EncasedShaftBlock.AXIS));
            // A cogwheel's casing joins on its two ends, unless a shaft comes out of that end.
            for (var cog : List.of(GalvanizedCasing.GALVANIZED_ENCASED_COGWHEEL, GalvanizedCasing.GALVANIZED_ENCASED_LARGE_COGWHEEL))
                connectivity.make(cog.get(), GALVANIZED_CASING, (state, face) -> face.getAxis() == state.getValue(EncasedCogwheelBlock.AXIS)
                    && !state.getValue(face.getAxisDirection() == AxisDirection.POSITIVE
                        ? EncasedCogwheelBlock.TOP_SHAFT : EncasedCogwheelBlock.BOTTOM_SHAFT));
        });
    }
}
