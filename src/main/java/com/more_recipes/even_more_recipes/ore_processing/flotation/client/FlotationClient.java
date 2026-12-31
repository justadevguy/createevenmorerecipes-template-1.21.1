package com.more_recipes.even_more_recipes.ore_processing.flotation.client;

import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCellBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.flotation.FlotationCells;
import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.foundation.blockEntity.renderer.SafeBlockEntityRenderer;

import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/** The Flotation Cell's input fluid, drawn inside its glass windows. Nothing here is kinetic, so no Flywheel visual. */
public final class FlotationClient {

    private FlotationClient() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(FlotationCells.FLOTATION_CELL_BE.get(), FlotationCellRenderer::new);
        event.registerBlockEntityRenderer(FlotationCells.COMPRESSED_FLOTATION_CELL_BE.get(), FlotationCellRenderer::new);
        event.registerBlockEntityRenderer(com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines3.FLOTATION_CELL.type().get(), FlotationCellRenderer::new);
    }

    public static class FlotationCellRenderer extends SafeBlockEntityRenderer<FlotationCellBlockEntity> {

        /** The vat is hollow from y = 3/16 (floor) to 12/16 (under the froth layer) and 3/16 to 13/16 on x and z. */
        private static final float FLOOR = 3 / 16f;
        private static final float TOP = 12 / 16f;
        private static final float WALL = 3 / 16f + 1 / 256f;

        public FlotationCellRenderer(BlockEntityRendererProvider.Context context) {}

        @Override
        protected void renderSafe(FlotationCellBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer,
                                  int light, int overlay) {
            FluidStack fluid = be.input.getFluid();
            if (fluid.isEmpty())
                return;
            float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
            // A thin puddle is always visible while there is something in the tank.
            float height = Math.max(1 / 32f, level * (TOP - FLOOR));
            boolean gas = fluid.getFluid().getFluidType().isLighterThanAir();
            float yMin = gas ? TOP - height : FLOOR;
            float yMax = gas ? TOP : FLOOR + height;
            NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, yMin, WALL, 1 - WALL, yMax, 1 - WALL,
                buffer, ms, light, false, true);
        }
    }
}
