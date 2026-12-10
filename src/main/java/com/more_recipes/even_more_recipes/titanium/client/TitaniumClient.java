package com.more_recipes.even_more_recipes.titanium.client;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.titanium.decor.TitaniumDecor;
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
 * Client side of Titanium: connected textures for Titanium Casing and encased shaft/cogwheels, plus their
 * renderers and Flywheel visuals.
 */
public final class TitaniumClient {

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    public static final CTSpriteShiftEntry TITANIUM_CASING = CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
        tex("titanium_casing"), tex("titanium_casing_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_SIDE = CTSpriteShifter.getCT(AllCTTypes.VERTICAL,
        tex("titanium_encased_cogwheel_side"), tex("titanium_encased_cogwheel_side_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_OTHERSIDE = CTSpriteShifter.getCT(AllCTTypes.HORIZONTAL,
        tex("titanium_encased_cogwheel_side"), tex("titanium_encased_cogwheel_side_connected"));

    private TitaniumClient() {}

    public static void init(IEventBus modEventBus) {
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        models.register(TitaniumDecor.TITANIUM_CASING.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(TITANIUM_CASING)));
        models.register(TitaniumDecor.TITANIUM_ENCASED_SHAFT.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(TITANIUM_CASING)));
        models.register(TitaniumDecor.TITANIUM_ENCASED_COGWHEEL.getId(), model -> new CTModel(model,
            new EncasedCogCTBehaviour(TITANIUM_CASING, Couple.create(ENCASED_COGWHEEL_SIDE, ENCASED_COGWHEEL_OTHERSIDE))));
        models.register(TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL.getId(),
            model -> new CTModel(model, new EncasedCogCTBehaviour(TITANIUM_CASING)));
        modEventBus.addListener(TitaniumClient::registerRenderers);
        modEventBus.addListener(TitaniumClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TitaniumDecor.TITANIUM_ENCASED_SHAFT_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(TitaniumDecor.TITANIUM_ENCASED_COGWHEEL_BE.get(), EncasedCogRenderer::small);
        event.registerBlockEntityRenderer(TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL_BE.get(), EncasedCogRenderer::large);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        SimpleBlockEntityVisualizer.builder(TitaniumDecor.TITANIUM_ENCASED_SHAFT_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(TitaniumDecor.TITANIUM_ENCASED_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::small)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::large)
            .skipVanillaRender(be -> true)
            .apply();

        event.enqueueWork(() -> {
            var connectivity = CreateClient.CASING_CONNECTIVITY;
            connectivity.makeCasing(TitaniumDecor.TITANIUM_CASING.get(), TITANIUM_CASING);
            connectivity.make(TitaniumDecor.TITANIUM_ENCASED_SHAFT.get(), TITANIUM_CASING,
                (state, face) -> face.getAxis() != state.getValue(EncasedShaftBlock.AXIS));
            for (var cog : List.of(TitaniumDecor.TITANIUM_ENCASED_COGWHEEL, TitaniumDecor.TITANIUM_ENCASED_LARGE_COGWHEEL))
                connectivity.make(cog.get(), TITANIUM_CASING, (state, face) -> face.getAxis() == state.getValue(EncasedCogwheelBlock.AXIS)
                    && !state.getValue(face.getAxisDirection() == AxisDirection.POSITIVE
                        ? EncasedCogwheelBlock.TOP_SHAFT : EncasedCogwheelBlock.BOTTOM_SHAFT));
        });
    }
}
