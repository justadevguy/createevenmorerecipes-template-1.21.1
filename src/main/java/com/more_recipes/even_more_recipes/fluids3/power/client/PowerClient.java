package com.more_recipes.even_more_recipes.fluids3.power.client;

import com.more_recipes.even_more_recipes.fluids3.power.Power;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlock;
import com.more_recipes.even_more_recipes.fluids3.power.TankGeneratorBlockEntity;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.OrientedRotatingVisual;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of Power and Thermal: a half shaft out of the back of the three generators, a full shaft through the Redox Charger and the Heat Pump. */
public final class PowerClient {
    private PowerClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(PowerClient::registerRenderers);
        modEventBus.addListener(PowerClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Power.HYDRO_TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(Power.BINARY_TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(Power.REDOX_DISCHARGER.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(Power.REDOX_CHARGER.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Power.HEAT_PUMP.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Power.COMPRESSED_HYDRO_TURBINE.type().get(), GeneratorRenderer::new);
        // Deep Freeze chat 5: the Boil-Off Turbine pair is a TankGenerator too
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.deepfreeze.BoilOff.TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.deepfreeze.BoilOff.COMPRESSED_TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.water.WaterPower5.SALINITY_UNIT.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.water.WaterPower5.COMPRESSED_SALINITY_UNIT.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(Power.COMPRESSED_BINARY_TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(Power.COMPRESSED_REDOX_DISCHARGER.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(Power.COMPRESSED_REDOX_CHARGER.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(Power.COMPRESSED_HEAT_PUMP.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.HYDRO_TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.BINARY_CYCLE_TURBINE.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.REDOX_DISCHARGER.type().get(), GeneratorRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.REDOX_CHARGER.type().get(), ShaftRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.HEAT_PUMP.type().get(), ShaftRenderer::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            for (BlockEntityType<? extends TankGeneratorBlockEntity> type : java.util.List.of(
                Power.HYDRO_TURBINE.type().get(), Power.BINARY_TURBINE.type().get(), Power.REDOX_DISCHARGER.type().get(),
                Power.COMPRESSED_HYDRO_TURBINE.type().get(), Power.COMPRESSED_BINARY_TURBINE.type().get(),
                Power.COMPRESSED_REDOX_DISCHARGER.type().get(),
                com.more_recipes.even_more_recipes.water.WaterPower5.SALINITY_UNIT.type().get(), com.more_recipes.even_more_recipes.water.WaterPower5.COMPRESSED_SALINITY_UNIT.type().get(),
                com.more_recipes.even_more_recipes.deepfreeze.BoilOff.TURBINE.type().get(),
                com.more_recipes.even_more_recipes.deepfreeze.BoilOff.COMPRESSED_TURBINE.type().get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.HYDRO_TURBINE.type().get(),
                com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.BINARY_CYCLE_TURBINE.type().get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.REDOX_DISCHARGER.type().get()))
                visualizeGenerator(type);
            for (BlockEntityType<? extends net.minecraft.world.level.block.entity.BlockEntity> type : java.util.List.of(
                Power.REDOX_CHARGER.type().get(), Power.HEAT_PUMP.type().get(),
                Power.COMPRESSED_REDOX_CHARGER.type().get(), Power.COMPRESSED_HEAT_PUMP.type().get(),
                com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.REDOX_CHARGER.type().get(), com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines4b.HEAT_PUMP.type().get()))
                visualizeShaft(type);
        });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void visualizeShaft(BlockEntityType type) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, (com.simibubi.create.content.kinetics.base.KineticBlockEntity) be, partialTick))
            .skipVanillaRender(be -> true).apply();
    }

    private static <T extends TankGeneratorBlockEntity> void visualizeGenerator(BlockEntityType<T> type) {
        SimpleBlockEntityVisualizer.builder(type).factory(OrientedRotatingVisual.backHorizontal(AllPartialModels.SHAFT_HALF))
            .skipVanillaRender(be -> true).apply();
    }

    private static final class GeneratorRenderer<T extends TankGeneratorBlockEntity> extends KineticBlockEntityRenderer<T> {

        GeneratorRenderer(BlockEntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        protected SuperByteBuffer getRotatedModel(T be, BlockState state) {
            return CachedBuffers.partialFacing(AllPartialModels.SHAFT_HALF, state, state.getValue(TankGeneratorBlock.FACING).getOpposite());
        }
    }
}
