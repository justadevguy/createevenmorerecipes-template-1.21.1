package com.more_recipes.even_more_recipes.util;

import java.util.List;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.CreateClient;
import com.simibubi.create.content.decoration.encasing.EncasedCTBehaviour;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.simpleRelays.SimpleKineticBlockEntity;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Client side of a metal casing with encased shaft / cogwheel / large cogwheel (Fortified, Titanium, Carbon Steel, Cast
 * Iron, Calloy, Galvanized, Bronze): connected textures, model swaps, renderers, Flywheel visuals and casing connectivity.
 * Each metal's own {@code ...Client.init} only names its blocks and texture prefix; the textures live at
 * {@code textures/block/<prefix>_casing(_connected)} and {@code <prefix>_encased_cogwheel_side(_connected)}.
 */
public final class EncasedCasingClient {

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    /** Call from the client mod constructor (sprite shifts must exist before the atlases load). */
    public static void init(IEventBus modEventBus, String texPrefix,
                            DeferredBlock<?> casingBlock, DeferredBlock<?> shaftBlock,
                            DeferredBlock<?> cogwheelBlock, DeferredBlock<?> largeCogwheelBlock,
                            DeferredHolder<BlockEntityType<?>, BlockEntityType<KineticBlockEntity>> shaftBe,
                            DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> cogwheelBe,
                            DeferredHolder<BlockEntityType<?>, BlockEntityType<SimpleKineticBlockEntity>> largeCogwheelBe) {
        CTSpriteShiftEntry casing = CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
            tex(texPrefix + "_casing"), tex(texPrefix + "_casing_connected"));
        CTSpriteShiftEntry cogSide = CTSpriteShifter.getCT(AllCTTypes.VERTICAL,
            tex(texPrefix + "_encased_cogwheel_side"), tex(texPrefix + "_encased_cogwheel_side_connected"));
        CTSpriteShiftEntry cogOtherSide = CTSpriteShifter.getCT(AllCTTypes.HORIZONTAL,
            tex(texPrefix + "_encased_cogwheel_side"), tex(texPrefix + "_encased_cogwheel_side_connected"));

        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        models.register(casingBlock.getId(), model -> new CTModel(model, new EncasedCTBehaviour(casing)));
        models.register(shaftBlock.getId(), model -> new CTModel(model, new EncasedCTBehaviour(casing)));
        models.register(cogwheelBlock.getId(), model -> new CTModel(model,
            new EncasedCogCTBehaviour(casing, Couple.create(cogSide, cogOtherSide))));
        models.register(largeCogwheelBlock.getId(), model -> new CTModel(model, new EncasedCogCTBehaviour(casing)));

        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerBlockEntityRenderer(shaftBe.get(), ShaftRenderer::new);
            event.registerBlockEntityRenderer(cogwheelBe.get(), EncasedCogRenderer::small);
            event.registerBlockEntityRenderer(largeCogwheelBe.get(), EncasedCogRenderer::large);
        });

        modEventBus.addListener((FMLClientSetupEvent event) -> {
            SimpleBlockEntityVisualizer.builder(shaftBe.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(cogwheelBe.get())
                .factory(EncasedCogVisual::small)
                .skipVanillaRender(be -> true)
                .apply();
            SimpleBlockEntityVisualizer.builder(largeCogwheelBe.get())
                .factory(EncasedCogVisual::large)
                .skipVanillaRender(be -> true)
                .apply();

            event.enqueueWork(() -> {
                // The slot in the side texture, through which the cog shows (Create does the same for its own).
                for (var cog : List.of(cogwheelBlock, largeCogwheelBlock))
                    ItemBlockRenderTypes.setRenderLayer(cog.get(), RenderType.cutoutMipped());
                var connectivity = CreateClient.CASING_CONNECTIVITY;
                connectivity.makeCasing(casingBlock.get(), casing);
                connectivity.make(shaftBlock.get(), casing,
                    (state, face) -> face.getAxis() != state.getValue(EncasedShaftBlock.AXIS));
                for (var cog : List.of(cogwheelBlock, largeCogwheelBlock))
                    connectivity.make(cog.get(), casing, (state, face) -> face.getAxis() == state.getValue(EncasedCogwheelBlock.AXIS)
                        && !state.getValue(face.getAxisDirection() == AxisDirection.POSITIVE
                            ? EncasedCogwheelBlock.TOP_SHAFT : EncasedCogwheelBlock.BOTTOM_SHAFT));
            });
        });
    }

    private EncasedCasingClient() {}
}
