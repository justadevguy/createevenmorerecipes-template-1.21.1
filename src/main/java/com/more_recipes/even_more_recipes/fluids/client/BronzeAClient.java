package com.more_recipes.even_more_recipes.fluids.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPanBlockEntity;
import com.more_recipes.even_more_recipes.fluids.evaporation.EvaporationPans;
import com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakeBlockEntity;
import com.more_recipes.even_more_recipes.fluids.intake.SeawaterIntakes;
import com.more_recipes.even_more_recipes.util.BackShaftRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Client side of the Fluid Expansion's first Bronze stage (F3a): the Evaporation Pan's fluid surface and the Seawater
 * Intake's shaft stub (a renderer without Flywheel, a visual with it).
 */
public final class BronzeAClient {

    private BronzeAClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(BronzeAClient::registerRenderers);
        modEventBus.addListener(BronzeAClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(EvaporationPans.PAN.type().get(), PanRenderer::new);
        event.registerBlockEntityRenderer(SeawaterIntakes.INTAKE.type().get(), BackShaftRenderer<SeawaterIntakeBlockEntity>::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        event.enqueueWork(() -> SimpleBlockEntityVisualizer.builder(SeawaterIntakes.INTAKE.type().get())
            .factory(BackShaftRenderer.<SeawaterIntakeBlockEntity>visual())
            .skipVanillaRender(be -> true)
            .apply());
    }

    /** The Pan's fluid: a flat surface inside the rim, from the floor (2/16) up to 4.8/16 when the tank is full. */
    public static class PanRenderer extends SafeBlockEntityRenderer<EvaporationPanBlockEntity> {

        private static final float FLOOR = 2 / 16f;
        private static final float TOP = 4.8f / 16f;
        private static final float WALL = 1 / 16f + 1 / 256f;

        public PanRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(EvaporationPanBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidStack fluid = be.input.getFluid();
            if (fluid.isEmpty())
                return;
            float level = Mth.clamp(fluid.getAmount() / (float) EvaporationPanBlockEntity.INPUT_CAPACITY, 0, 1);
            float surface = FLOOR + Math.max(1 / 32f, level * (TOP - FLOOR));
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, surface, 1 - WALL,
                buffer, ms, light, false, true);
        }
    }
}
