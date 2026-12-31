package com.more_recipes.even_more_recipes.kinetic.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.kinetic.KineticTier;
import com.more_recipes.even_more_recipes.kinetic.actors.client.SteelActorsClient;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionEngineBlock;
import com.more_recipes.even_more_recipes.kinetic.combustion.CombustionEngineBlockEntity;
import com.more_recipes.even_more_recipes.kinetic.goggles.client.KineticGogglesClient;
import com.more_recipes.even_more_recipes.kinetic.heat.client.KineticHeatClient;
import com.more_recipes.even_more_recipes.kinetic.movers.client.SteelMoversClient;
import com.more_recipes.even_more_recipes.kinetic.wireless.client.KineticWirelessClient;
import com.more_recipes.even_more_recipes.kinetic.ponder.KineticPonder;
import com.more_recipes.even_more_recipes.kinetic.treadwheel.TreadwheelBlockEntity;
import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.transmission.SplitShaftRenderer;
import com.simibubi.create.content.kinetics.transmission.SplitShaftVisual;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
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
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;

import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.block.state.BlockState;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/** Client hooks of the Kinetic tier, called from CreateEvenMoreRecipesClient. */
public final class KineticClient {

    private static ResourceLocation tex(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    // Steel Casing: Create's casing layout, an omnidirectional sheet (block/steel_casing_connected).
    public static final CTSpriteShiftEntry STEEL_CASING = CTSpriteShifter.getCT(AllCTTypes.OMNIDIRECTIONAL,
        tex("steel_casing"), tex("steel_casing_connected"));
    // The small encased cogwheel's sides join up vertically or horizontally, depending on its axis.
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_SIDE = CTSpriteShifter.getCT(AllCTTypes.VERTICAL,
        tex("steel_encased_cogwheel_side"), tex("steel_encased_cogwheel_side_connected"));
    public static final CTSpriteShiftEntry ENCASED_COGWHEEL_OTHERSIDE = CTSpriteShifter.getCT(AllCTTypes.HORIZONTAL,
        tex("steel_encased_cogwheel_side"), tex("steel_encased_cogwheel_side_connected"));

    /** The Treadwheel's spinning drum, one model per shaft axis (the fallback renderer can't re-orient a partial). */
    public static final PartialModel TREADWHEEL_DRUM_Z = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/treadwheel/drum_z"));
    public static final PartialModel TREADWHEEL_DRUM_X = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/treadwheel/drum_x"));

    /** Stress storage's spinning parts, modelled along Y with the shaft through them (turned to the block's axis). */
    public static final PartialModel ACCUMULATOR_WHEEL = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/flywheel_accumulator/wheel"));
    public static final PartialModel COMPRESSED_ACCUMULATOR_WHEEL = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/compressed_flywheel_accumulator/wheel"));
    public static final PartialModel SPRING_DRUM = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/clockwork_spring/drum"));

    private KineticClient() {}

    /** Client mod construction, before models and atlases load: the sprite shifts above exist, model swaps register. */
    public static void init() {
        KineticPonder.register();
        KineticHeatClient.init();
        SteelActorsClient.init();
        KineticGogglesClient.init();
        SteelMoversClient.init();
        KineticWirelessClient.init();
        var models = CreateClient.MODEL_SWAPPER.getCustomBlockModels();
        models.register(KineticTier.STEEL_CASING.getId(), model -> new CTModel(model, new EncasedCTBehaviour(STEEL_CASING)));
        models.register(KineticTier.STEEL_ENCASED_SHAFT.getId(),
            model -> new CTModel(model, new EncasedCTBehaviour(STEEL_CASING)));
        models.register(KineticTier.STEEL_ENCASED_COGWHEEL.getId(), model -> new CTModel(model,
            new EncasedCogCTBehaviour(STEEL_CASING, Couple.create(ENCASED_COGWHEEL_SIDE, ENCASED_COGWHEEL_OTHERSIDE))));
        models.register(KineticTier.STEEL_ENCASED_LARGE_COGWHEEL.getId(),
            model -> new CTModel(model, new EncasedCogCTBehaviour(STEEL_CASING)));
    }

    /** Gear Oil's tinted fluid textures. */
    public static void register(IEventBus modEventBus) {
        KineticGogglesClient.register(modEventBus);
        modEventBus.addListener((RegisterClientExtensionsEvent event) ->
            OreProcessingClient.registerTinted(event, KineticTier.GEAR_OIL));
    }

    /** Fallback rendering, used when Flywheel instancing is turned off. */
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SteelActorsClient.registerRenderers(event);
        event.registerBlockEntityRenderer(KineticTier.STEEL_ENCASED_SHAFT_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticTier.STEEL_ENCASED_COGWHEEL_BE.get(), EncasedCogRenderer::small);
        event.registerBlockEntityRenderer(KineticTier.STEEL_ENCASED_LARGE_COGWHEEL_BE.get(), EncasedCogRenderer::large);
        event.registerBlockEntityRenderer(KineticTier.COMBUSTION_ENGINE_BE.get(), EngineShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticTier.COMPRESSED_COMBUSTION_ENGINE_BE.get(), EngineShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticTier.TREADWHEEL_BE.get(), TreadwheelRenderer::new);
        // The transmission blocks reuse Create's split shaft renderer: it reads each block entity's speed modifier.
        event.registerBlockEntityRenderer(KineticTier.RATIO_GEARBOX_BE.get(), SplitShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticTier.KINETIC_GOVERNOR_BE.get(), SplitShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticTier.OVERLOAD_BREAKER_BE.get(), SplitShaftRenderer::new);
        // Stress storage: the flywheel or spring drum; Lubricator and Kinetic Monitor: the shaft through the casing.
        event.registerBlockEntityRenderer(KineticTier.FLYWHEEL_ACCUMULATOR_BE.get(), c -> new AxisPartialRenderer<>(c, ACCUMULATOR_WHEEL));
        event.registerBlockEntityRenderer(KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR_BE.get(),
            c -> new AxisPartialRenderer<>(c, COMPRESSED_ACCUMULATOR_WHEEL));
        event.registerBlockEntityRenderer(KineticTier.CLOCKWORK_SPRING_BE.get(), c -> new AxisPartialRenderer<>(c, SPRING_DRUM));
        event.registerBlockEntityRenderer(KineticTier.PUMPED_STORAGE_BE.get(), c -> new AxisPartialRenderer<>(c, ACCUMULATOR_WHEEL));
        event.registerBlockEntityRenderer(KineticTier.LUBRICATOR_BE.get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(KineticTier.KINETIC_MONITOR_BE.get(), ShaftRenderer::new);
        KineticHeatClient.registerRenderers(event);
        SteelMoversClient.registerRenderers(event);
        KineticWirelessClient.registerRenderers(event);
    }

    /** A Y-aligned partial turned to the block's rotation axis and spun with it (Flywheel off). */
    public static class AxisPartialRenderer<T extends KineticBlockEntity> extends KineticBlockEntityRenderer<T> {

        private final PartialModel partial;

        public AxisPartialRenderer(BlockEntityRendererProvider.Context context, PartialModel partial) {
            super(context);
            this.partial = partial;
        }

        @Override
        protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
            Axis axis = ((IRotate) state.getBlock()).getRotationAxis(state);
            return CachedBuffers.partialFacingVertical(partial, state, Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE));
        }
    }

    /** The half shaft out of a Combustion Engine's back (Flywheel off). */
    public static class EngineShaftRenderer extends KineticBlockEntityRenderer<CombustionEngineBlockEntity> {

        public EngineShaftRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(CombustionEngineBlockEntity be, BlockState state) {
            // Create's SHAFT_HALF model points south; turn it to the back face.
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state,
                state.getValue(CombustionEngineBlock.FACING).getOpposite());
        }
    }

    /** The Treadwheel's drum (Flywheel off). */
    public static class TreadwheelRenderer extends KineticBlockEntityRenderer<TreadwheelBlockEntity> {

        public TreadwheelRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(TreadwheelBlockEntity be, BlockState state) {
            Axis axis = state.getValue(HorizontalAxisKineticBlock.HORIZONTAL_AXIS);
            return CachedBuffers.partial(axis == Axis.X ? TREADWHEEL_DRUM_X : TREADWHEEL_DRUM_Z, state);
        }
    }

    private static <T extends KineticBlockEntity> void storageVisual(net.minecraft.world.level.block.entity.BlockEntityType<T> type,
                                                                     PartialModel partial) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory((context, be, partialTick) -> new SingleAxisRotatingVisual<>(context, be, partialTick,
                Direction.UP, Models.partial(partial)))
            .skipVanillaRender(be -> true)
            .apply();
    }

    /** Flywheel visuals (the normal path), and which casing sides join up with their neighbours. */
    public static void registerVisuals(FMLClientSetupEvent event) {
        SteelActorsClient.registerVisuals(event);
        // Like Create's own encased blocks, Flywheel draws the moving parts and the vanilla renderer stays off.
        SimpleBlockEntityVisualizer.builder(KineticTier.STEEL_ENCASED_SHAFT_BE.get())
            .factory(SingleAxisRotatingVisual::shaft)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(KineticTier.STEEL_ENCASED_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::small)
            .skipVanillaRender(be -> true)
            .apply();
        SimpleBlockEntityVisualizer.builder(KineticTier.STEEL_ENCASED_LARGE_COGWHEEL_BE.get())
            .factory(EncasedCogVisual::large)
            .skipVanillaRender(be -> true)
            .apply();

        // Combustion Engines: the half shaft out of the back, turned from Create's south-pointing model.
        for (var type : java.util.List.of(KineticTier.COMBUSTION_ENGINE_BE, KineticTier.COMPRESSED_COMBUSTION_ENGINE_BE))
            SimpleBlockEntityVisualizer.builder(type.get())
                .factory(OrientedRotatingVisual.backHorizontal(AllPartialModels.SHAFT_HALF))
                .skipVanillaRender(be -> true)
                .apply();
        // Treadwheel: the Z-aligned drum model, turned to the block's axis.
        SimpleBlockEntityVisualizer.builder(KineticTier.TREADWHEEL_BE.get())
            .factory((context, be, partialTick) -> new SingleAxisRotatingVisual<>(context, be, partialTick,
                Direction.SOUTH, Models.partial(TREADWHEEL_DRUM_Z)))
            .skipVanillaRender(be -> true)
            .apply();

        // Stress storage: the Y-aligned flywheel / spring drum, turned to the block's axis.
        storageVisual(KineticTier.FLYWHEEL_ACCUMULATOR_BE.get(), ACCUMULATOR_WHEEL);
        storageVisual(KineticTier.COMPRESSED_FLYWHEEL_ACCUMULATOR_BE.get(), COMPRESSED_ACCUMULATOR_WHEEL);
        storageVisual(KineticTier.CLOCKWORK_SPRING_BE.get(), SPRING_DRUM);
        storageVisual(KineticTier.PUMPED_STORAGE_BE.get(), ACCUMULATOR_WHEEL);
        // Lubricator and Kinetic Monitor: Create's shaft through an encased-shaft casing.
        for (var type : java.util.List.of(KineticTier.LUBRICATOR_BE, KineticTier.KINETIC_MONITOR_BE))
            SimpleBlockEntityVisualizer.builder(type.get())
                .factory(SingleAxisRotatingVisual::shaft)
                .skipVanillaRender(be -> true)
                .apply();

        // Transmission blocks: Create's split shaft visual, whose halves turn at getRotationSpeedModifier.
        for (var type : java.util.List.of(KineticTier.RATIO_GEARBOX_BE, KineticTier.KINETIC_GOVERNOR_BE, KineticTier.OVERLOAD_BREAKER_BE))
            SimpleBlockEntityVisualizer.builder(type.get())
                .factory(SplitShaftVisual::new)
                .skipVanillaRender(be -> true)
                .apply();

        KineticHeatClient.registerVisuals();
        SteelMoversClient.registerVisuals();
        KineticWirelessClient.registerVisuals();

        event.enqueueWork(() -> {
            // The slot in the side texture, through which the cog shows (the other casings: EncasedCasingClient).
            for (var cog : java.util.List.of(KineticTier.STEEL_ENCASED_COGWHEEL, KineticTier.STEEL_ENCASED_LARGE_COGWHEEL))
                net.minecraft.client.renderer.ItemBlockRenderTypes.setRenderLayer(cog.get(),
                    net.minecraft.client.renderer.RenderType.cutoutMipped());
            var connectivity = CreateClient.CASING_CONNECTIVITY;
            connectivity.makeCasing(KineticTier.STEEL_CASING.get(), STEEL_CASING);
            // The shaft's casing joins on every side except its two open ends.
            connectivity.make(KineticTier.STEEL_ENCASED_SHAFT.get(), STEEL_CASING,
                (state, face) -> face.getAxis() != state.getValue(EncasedShaftBlock.AXIS));
            // A cogwheel's casing joins on its two ends, unless a shaft comes out of that end.
            for (var cog : java.util.List.of(KineticTier.STEEL_ENCASED_COGWHEEL, KineticTier.STEEL_ENCASED_LARGE_COGWHEEL))
                connectivity.make(cog.get(), STEEL_CASING, (state, face) -> face.getAxis() == state.getValue(EncasedCogwheelBlock.AXIS)
                    && !state.getValue(face.getAxisDirection() == AxisDirection.POSITIVE
                        ? EncasedCogwheelBlock.TOP_SHAFT : EncasedCogwheelBlock.BOTTOM_SHAFT));
        });
    }
}
