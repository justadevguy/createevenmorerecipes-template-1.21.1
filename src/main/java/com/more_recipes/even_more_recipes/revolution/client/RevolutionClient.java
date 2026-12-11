package com.more_recipes.even_more_recipes.revolution.client;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.ore_processing.OreProcessing;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;
import com.more_recipes.even_more_recipes.revolution.RevolutionFluids;
import com.more_recipes.even_more_recipes.revolution.bronze.BronzeMachines;
import com.more_recipes.even_more_recipes.revolution.cast_iron.CastIronMachines;
import com.more_recipes.even_more_recipes.revolution.power.SteelPower;
import com.more_recipes.even_more_recipes.revolution.steel.SteelManufacturing;
import com.more_recipes.even_more_recipes.revolution.tiers.RevolutionTiers;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Client side of the Industrial Revolution update.
 */
public final class RevolutionClient {

    private RevolutionClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(RevolutionClient::registerFluids);
        modEventBus.addListener(RevolutionClient::registerRenderers);
        modEventBus.addListener(RevolutionClient::registerVisuals);
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        for (OreProcessing.Slurry fluid : RevolutionFluids.all()) {
            OreProcessingClient.registerTinted(event, fluid);
        }
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        shaftRenderer(event, BronzeMachines.CONE_CRUSHER.type());
        shaftRenderer(event, BronzeMachines.VIBRATORY_CLASSIFIER.type());
        shaftRenderer(event, BronzeMachines.INDEXING_TABLE.type());
        shaftRenderer(event, BronzeMachines.ROLLING_MILL.type());
        shaftRenderer(event, CastIronMachines.ROTARY_KILN.type());
        shaftRenderer(event, CastIronMachines.BALL_MILL.type());
        shaftRenderer(event, CastIronMachines.FILTER_PRESS.type());
        shaftRenderer(event, CastIronMachines.HYDRAULIC_HAMMER.type());
        shaftRenderer(event, CastIronMachines.PARTS_TUMBLER.type());
        shaftRenderer(event, CastIronMachines.CAM_SEQUENCER.type());
        shaftRenderer(event, SteelManufacturing.CONTINUOUS_CASTER.type());
        shaftRenderer(event, SteelManufacturing.CNC_MILL.type());
        shaftRenderer(event, SteelManufacturing.PLASMA_CUTTER.type());
        shaftRenderer(event, SteelManufacturing.WELDING_STATION.type());
        shaftRenderer(event, SteelPower.COMPOUND_TURBINE.type());
        shaftRenderer(event, SteelPower.INDUCTION_FURNACE.type());
        shaftRenderer(event, RevolutionTiers.COMPRESSED_CONE_CRUSHER.type());
        shaftRenderer(event, RevolutionTiers.COMPRESSED_ROTARY_KILN.type());
        shaftRenderer(event, RevolutionTiers.COMPRESSED_BALL_MILL.type());
        shaftRenderer(event, RevolutionTiers.COMPRESSED_ROLLING_MILL.type());
        shaftRenderer(event, RevolutionTiers.COMPRESSED_CNC_MILL.type());
        shaftRenderer(event, RevolutionTiers.PARALLEL_ROLLING_MILL.type());
        shaftRenderer(event, RevolutionTiers.PARALLEL_CNC_MILL.type());
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            shaftVisual(BronzeMachines.CONE_CRUSHER.type());
            shaftVisual(BronzeMachines.VIBRATORY_CLASSIFIER.type());
            shaftVisual(BronzeMachines.INDEXING_TABLE.type());
            shaftVisual(BronzeMachines.ROLLING_MILL.type());
            shaftVisual(CastIronMachines.ROTARY_KILN.type());
            shaftVisual(CastIronMachines.BALL_MILL.type());
            shaftVisual(CastIronMachines.FILTER_PRESS.type());
            shaftVisual(CastIronMachines.HYDRAULIC_HAMMER.type());
            shaftVisual(CastIronMachines.PARTS_TUMBLER.type());
            shaftVisual(CastIronMachines.CAM_SEQUENCER.type());
            shaftVisual(SteelManufacturing.CONTINUOUS_CASTER.type());
            shaftVisual(SteelManufacturing.CNC_MILL.type());
            shaftVisual(SteelManufacturing.PLASMA_CUTTER.type());
            shaftVisual(SteelManufacturing.WELDING_STATION.type());
            shaftVisual(SteelPower.COMPOUND_TURBINE.type());
            shaftVisual(SteelPower.INDUCTION_FURNACE.type());
            shaftVisual(RevolutionTiers.COMPRESSED_CONE_CRUSHER.type());
            shaftVisual(RevolutionTiers.COMPRESSED_ROTARY_KILN.type());
            shaftVisual(RevolutionTiers.COMPRESSED_BALL_MILL.type());
            shaftVisual(RevolutionTiers.COMPRESSED_ROLLING_MILL.type());
            shaftVisual(RevolutionTiers.COMPRESSED_CNC_MILL.type());
            shaftVisual(RevolutionTiers.PARALLEL_ROLLING_MILL.type());
            shaftVisual(RevolutionTiers.PARALLEL_CNC_MILL.type());
        });
    }

    public static <T extends KineticBlockEntity> void shaftRenderer(
            EntityRenderersEvent.RegisterRenderers event, Supplier<BlockEntityType<T>> type) {
        event.registerBlockEntityRenderer(type.get(), ShaftRenderer::new);
    }

    public static <T extends KineticBlockEntity> void shaftVisual(Supplier<BlockEntityType<T>> type) {
        SimpleBlockEntityVisualizer.builder(type.get())
            .factory(ShaftVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }
}
