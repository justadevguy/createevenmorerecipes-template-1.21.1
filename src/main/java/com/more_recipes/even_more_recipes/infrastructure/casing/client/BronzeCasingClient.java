package com.more_recipes.even_more_recipes.infrastructure.casing.client;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.infrastructure.casing.BronzeCasing;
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
 * Client side of I1: the Bronze Casing's connected textures (the same layout as the Steel Casing's), the model
 * swaps, and the renderers and Flywheel visuals of the encased blocks.
 */
public final class BronzeCasingClient {

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    public static final CTSpriteShiftEntry BRONZE_CASING = CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
        tex("infrastructure/bronze_casing"), tex("infrastructure/bronze_casing_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_SIDE = CTSpriteShifter.getCT(AllCTTypes.VERTICAL,
        tex("infrastructure/bronze_encased_cogwheel_side"), tex("infrastructure/bronze_encased_cogwheel_side_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_OTHERSIDE = CTSpriteShifter.getCT(AllCTTypes.HORIZONTAL,
        tex("infrastructure/bronze_encased_cogwheel_side"), tex("infrastructure/bronze_encased_cogwheel_side_connected"));

    private BronzeCasingClient() {}

    /** From the client mod constructor (sprite shifts exist before the atlases load): model swaps and event listeners. */
    public static void init(IEventBus modEventBus) {
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        models.register(BronzeCasing.BRONZE_CASING.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(BRONZE_CASING)));
        models.register(BronzeCasing.BRONZE_ENCASED_SHAFT.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(BRONZE_CASING)));
        models.register(BronzeCasing.BRONZE_ENCASED_COGWHEEL.getId(), model -> new CTModel(model,
            new EncasedCogCTBehaviour(BRONZE_CASING, Couple.create(ENCASED_COGWHEEL_SIDE, ENCASED_COGWHEEL_OTHERSIDE))));
        models.register(BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL.getId(),
            model -> new CTModel(model, new EncasedCogCTBehaviour(BRONZE_CASING)));
        modEventBus.addListener(BronzeCasingClient::registerRenderers);
        modEventBus.addListener(BronzeCasingClient::registerVisuals);
    }

    /** Fallback rendering, used when Flywheel instancing is turned off. */
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BronzeCasing.BRONZE_ENCASED_SHAFT_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(BronzeCasing.BRONZE_ENCASED_COGWHEEL_BE.get(), EncasedCogRenderer::small);
        event.registerBlockEntityRenderer(BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL_BE.get(), EncasedCogRenderer::large);
    }

    /** Flywheel visuals (the normal path), and which casing sides join up with their neighbours. */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(BronzeCasing.BRONZE_ENCASED_SHAFT_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(BronzeCasing.BRONZE_ENCASED_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::small)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::large)
            .skipVanillaRender(be -> true)
            .apply();

        event.enqueueWork(() -> {
            var connectivity = CreateClient.CASING_CONNECTIVITY;
            connectivity.makeCasing(BronzeCasing.BRONZE_CASING.get(), BRONZE_CASING);
            // The shaft's casing joins on every side except its two open ends.
            connectivity.make(BronzeCasing.BRONZE_ENCASED_SHAFT.get(), BRONZE_CASING,
                (state, face) -> face.getAxis() != state.getValue(EncasedShaftBlock.AXIS));
            // A cogwheel's casing joins on its two ends, unless a shaft comes out of that end.
            for (var cog : List.of(BronzeCasing.BRONZE_ENCASED_COGWHEEL, BronzeCasing.BRONZE_ENCASED_LARGE_COGWHEEL))
                connectivity.make(cog.get(), BRONZE_CASING, (state, face) -> face.getAxis() == state.getValue(EncasedCogwheelBlock.AXIS)
                    && !state.getValue(face.getAxisDirection() == AxisDirection.POSITIVE
                        ? EncasedCogwheelBlock.TOP_SHAFT : EncasedCogwheelBlock.BOTTOM_SHAFT));
        });
    }
}
