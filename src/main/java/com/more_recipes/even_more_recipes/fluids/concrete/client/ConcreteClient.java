package com.more_recipes.even_more_recipes.fluids.concrete.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.fluids.concrete.ConcreteWorks;
import com.more_recipes.even_more_recipes.fluids.concrete.FormworkBlockEntity;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** The Concrete Mixer's spinning drum (partial with the shaft below) and the Formwork's wet concrete level. */
public final class ConcreteClient {

    public static final PartialModel DRUM = SpinningPartRenderer.partial("cast_iron_b/concrete_mixer/drum");

    private ConcreteClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(ConcreteClient::registerRenderers);
        modEventBus.addListener(ConcreteClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        SpinningPartRenderer.register(event, ConcreteWorks.MIXER.type().get(), DRUM);
        event.registerBlockEntityRenderer(ConcreteWorks.FORMWORK_BE.get(), FormworkRenderer::new);
    }

    /** Moving part when Flywheel is on (Create's renderer stops drawing then). */
    private static void registerVisuals(FMLClientSetupEvent event) {
        SpinningPartRenderer.visual(ConcreteWorks.MIXER.type().get(), DRUM);
    }

    /** The wet concrete in the mould: a box rising from the floor (1/16) to the rim (7/16). */
    public static class FormworkRenderer extends SafeBlockEntityRenderer<FormworkBlockEntity> {

        private static final float FLOOR = 2 / 16f;
        private static final float TOP = 7 / 16f;
        private static final float WALL = 1 / 16f + 1 / 256f;

        public FormworkRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(FormworkBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidStack fluid = be.tank.getFluid();
            if (fluid.isEmpty())
                return;
            float level = fluid.getAmount() / (float) FormworkBlockEntity.CAPACITY;
            float height = Math.max(1 / 32f, level * (TOP - FLOOR));
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, FLOOR + height, 1 - WALL,
                buffer, ms, light, false, true);
        }
    }
}
