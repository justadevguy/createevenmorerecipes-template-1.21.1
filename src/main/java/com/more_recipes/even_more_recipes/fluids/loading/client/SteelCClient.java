package com.more_recipes.even_more_recipes.fluids.loading.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.loading.FluidLoadingArms;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of F5c: the Fluid Loading Arm's boom partial and renderer (the Rail Tanks are plain static models). */
public final class SteelCClient {

    /** The boom, pointing SOUTH from a pivot at the middle of its block. Created here so it exists before models load. */
    public static final PartialModel ARM = PartialModel.of(
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/fluids/fluid_loading_arm_boom"));

    private SteelCClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(SteelCClient::registerRenderers);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FluidLoadingArms.FLUID_LOADING_ARM_BE.get(), FluidLoadingArmRenderer::new);
    }
}
