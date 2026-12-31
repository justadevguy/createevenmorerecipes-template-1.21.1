package com.more_recipes.even_more_recipes.quartz.growth.client;

import com.more_recipes.even_more_recipes.supercompressed.SupercompressedMachines;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChamberBlockEntity;
import com.more_recipes.even_more_recipes.quartz.growth.GrowthChambers;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.platform.NeoForgeCatnipServices;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Client side of the Crystal Growth Chambers: the spinning shaft stub on top (a partial turned by Create's kinetic
 * renderer, or by a Flywheel {@link SingleAxisRotatingVisual} when Flywheel is on), and the vessel's contents, which
 * the renderer draws in both cases: the growth solution as a fluid box and the seed crystal, a floating item that
 * grows over the run. The visuals are registered with {@code skipVanillaRender(false)} so this renderer still runs
 * next to the visual.
 */
public final class GrowthChamberClient {

    public static final PartialModel STUB = SpinningPartRenderer.partial("crystal_growth_chamber/stub");
    public static final PartialModel COMPRESSED_STUB = SpinningPartRenderer.partial("compressed_crystal_growth_chamber/stub");
    public static final PartialModel SUPER_STUB = SpinningPartRenderer.partial("supercompressed_crystal_growth_chamber/stub");
    public static final PartialModel PARALLEL_STUB = SpinningPartRenderer.partial("parallel_crystal_growth_chamber/stub");

    /** The vessel's inside, in blocks: the fluid fills it from the floor, the seed floats in its middle. */
    private static final float FLOOR = 3 / 16f;
    private static final float TOP = 12.5f / 16f;
    private static final float WALL = 3.6f / 16f;

    private GrowthChamberClient() {}

    /** From the client mod constructor: partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GrowthChamberClient::registerRenderers);
        modEventBus.addListener(GrowthChamberClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        register(event, GrowthChambers.CHAMBER.type().get(), STUB);
        register(event, GrowthChambers.COMPRESSED_CHAMBER.type().get(), COMPRESSED_STUB);
        register(event, SupercompressedMachines.CRYSTAL_GROWTH_CHAMBER.type().get(), SUPER_STUB);
        register(event, GrowthChambers.PARALLEL_CHAMBER.type().get(), PARALLEL_STUB);
        register(event, GrowthChambers.PARALLEL_LANE.type().get(), PARALLEL_STUB);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        visual(GrowthChambers.CHAMBER.type().get(), STUB);
        visual(GrowthChambers.COMPRESSED_CHAMBER.type().get(), COMPRESSED_STUB);
        visual(SupercompressedMachines.CRYSTAL_GROWTH_CHAMBER.type().get(), SUPER_STUB);
        visual(GrowthChambers.PARALLEL_CHAMBER.type().get(), PARALLEL_STUB);
        visual(GrowthChambers.PARALLEL_LANE.type().get(), PARALLEL_STUB);
    }

    private static <BE extends GrowthChamberBlockEntity> void register(EntityRenderersEvent.RegisterRenderers event,
                                                                       BlockEntityType<BE> type, PartialModel part) {
        event.registerBlockEntityRenderer(type, context -> new Renderer<>(context, part));
    }

    private static <BE extends GrowthChamberBlockEntity> void visual(BlockEntityType<BE> type, PartialModel part) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.of(part))
            .skipVanillaRender(be -> false)
            .apply();
    }

    public static class Renderer<BE extends GrowthChamberBlockEntity> extends SpinningPartRenderer<BE> {

        public Renderer(BlockEntityRendererProvider.Context context, PartialModel part) {
            super(context, part);
        }

        @Override
        protected void renderSafe(BE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
            // The shaft stub (nothing when Flywheel draws it).
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);

            FluidStack fluid = be.inputTank == null ? FluidStack.EMPTY : be.inputTank.getFluid();
            float surface = FLOOR;
            if (!fluid.isEmpty()) {
                float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
                surface = FLOOR + Math.max(1 / 32f, level * (TOP - FLOOR));
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, surface, 1 - WALL,
                    buffer, ms, light, false, true);
            }

            ItemStack seed = be.inputInv.getStackInSlot(GrowthChamberBlockEntity.SEED_SLOT);
            if (seed.isEmpty())
                return;
            float grown = Mth.clamp(be.growth.getValue(partialTicks), 0, 1);
            float scale = 0.3f + 0.55f * grown;
            float time = AnimationTickHolder.getRenderTime(be.getLevel());
            float bob = (float) Math.sin(time / 12f) * 0.012f;
            ms.pushPose();
            ms.translate(0.5, 0.5 + bob, 0.5);
            ms.mulPose(Axis.YP.rotationDegrees(time * 2f % 360f));
            ms.scale(scale, scale, scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(seed, ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
