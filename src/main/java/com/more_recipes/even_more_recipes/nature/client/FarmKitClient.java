package com.more_recipes.even_more_recipes.nature.client;

import com.more_recipes.even_more_recipes.nature.farm.FarmKit;
import com.more_recipes.even_more_recipes.util.BottomShaftRenderer;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** The shaft below every table-made farm machine. */
public final class FarmKitClient {

    private FarmKitClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> FarmKit.all().forEach(tiers ->
            tiers.machines().forEach(machine -> event.registerBlockEntityRenderer(machine.type().get(), BottomShaftRenderer::new))));
        modEventBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> FarmKit.all().forEach(tiers ->
            tiers.machines().forEach(machine -> SimpleBlockEntityVisualizer
                .builder((BlockEntityType<KineticBlockEntity>) (BlockEntityType<?>) machine.type().get())
                .factory(BottomShaftRenderer.visual())
                .skipVanillaRender(be -> true)
                .apply()))));
    }
}
