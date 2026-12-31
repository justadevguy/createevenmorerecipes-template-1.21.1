package com.more_recipes.even_more_recipes.gemworks.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.gemworks.GemMachineBlockEntity;
import com.more_recipes.even_more_recipes.gemworks.GemTiers;
import com.more_recipes.even_more_recipes.gemworks.Gemworks;
import com.more_recipes.even_more_recipes.gemworks.cvd.CvdReactorBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.client.OreProcessingClient;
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
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * Client side of Gemworks: the spinning shaft stub on top of both machines (a partial turned by Create's kinetic
 * renderer, or by a Flywheel {@link SingleAxisRotatingVisual} when Flywheel is on), the CVD Reactor's contents (the feed
 * gas as a fluid box and the seed plate, a floating item that glows as the run goes), and the CVD Feed Gas tint.
 */
public final class GemworksClient {

    public static final PartialModel HPHT_STUB = SpinningPartRenderer.partial("hpht_press/stub");
    public static final PartialModel CVD_STUB = SpinningPartRenderer.partial("cvd_reactor/stub");
    public static final PartialModel VERNEUIL_STUB = SpinningPartRenderer.partial("verneuil_furnace/stub");
    public static final PartialModel LAPIDARY_STUB = SpinningPartRenderer.partial("lapidary_bench/stub");

    /** The shaft stub of every twin (the same name under the twin's own model folder). */
    private static final java.util.Map<String, PartialModel> TWIN_STUBS = new java.util.HashMap<>();

    static {
        for (GemTiers.Twin twin : GemTiers.TWINS)
            TWIN_STUBS.put(twin.id(), SpinningPartRenderer.partial(twin.id() + "/stub"));
    }

    /** The CVD vessel's inside, in blocks: the gas fills it from the floor, the plate floats in its middle. */
    private static final float FLOOR = 3 / 16f;
    private static final float TOP = 12.5f / 16f;
    private static final float WALL = 3.6f / 16f;

    private GemworksClient() {}

    /** From the client mod constructor: partials must exist before models load. */
    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(GemworksClient::registerRenderers);
        modEventBus.addListener(GemworksClient::registerVisuals);
        modEventBus.addListener(GemworksClient::registerFluids);
    }

    private static void registerFluids(RegisterClientExtensionsEvent event) {
        OreProcessingClient.registerTinted(event, Gemworks.CVD_FEED_GAS);
        OreProcessingClient.registerTinted(event, Gemworks.FLUOROSILICATE_SOLUTION);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Gemworks.HPHT_PRESS.type().get(), context -> new Renderer<>(context, HPHT_STUB));
        event.registerBlockEntityRenderer(Gemworks.CVD_REACTOR.type().get(), context -> new Renderer<>(context, CVD_STUB));
        event.registerBlockEntityRenderer(Gemworks.VERNEUIL_FURNACE.type().get(), context -> new Renderer<>(context, VERNEUIL_STUB));
        event.registerBlockEntityRenderer(Gemworks.LAPIDARY_BENCH.type().get(), context -> new Renderer<>(context, LAPIDARY_STUB));
        for (GemTiers.Twin twin : GemTiers.TWINS)
            event.registerBlockEntityRenderer((BlockEntityType) twin.machine().type().get(),
                context -> new Renderer<>(context, TWIN_STUBS.get(twin.id())));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerVisuals(FMLClientSetupEvent event) {
        visual(Gemworks.HPHT_PRESS.type().get(), HPHT_STUB);
        visual(Gemworks.CVD_REACTOR.type().get(), CVD_STUB);
        visual(Gemworks.VERNEUIL_FURNACE.type().get(), VERNEUIL_STUB);
        visual(Gemworks.LAPIDARY_BENCH.type().get(), LAPIDARY_STUB);
        for (GemTiers.Twin twin : GemTiers.TWINS)
            visual((BlockEntityType) twin.machine().type().get(), TWIN_STUBS.get(twin.id()));
    }

    private static <BE extends GemMachineBlockEntity<?>> void visual(BlockEntityType<BE> type, PartialModel part) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.of(part))
            .skipVanillaRender(be -> false)
            .apply();
    }

    public static class Renderer<BE extends GemMachineBlockEntity<?>> extends SpinningPartRenderer<BE> {

        public Renderer(BlockEntityRendererProvider.Context context, PartialModel part) {
            super(context, part);
        }

        @Override
        protected void renderSafe(BE be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
            // The shaft stub (nothing when Flywheel draws it).
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
            if (!(be instanceof CvdReactorBlockEntity))
                return;

            FluidStack fluid = be.inputTank == null ? FluidStack.EMPTY : be.inputTank.getFluid();
            if (!fluid.isEmpty()) {
                float level = Mth.clamp(be.fluidLevel.getValue(partialTicks), 0, 1);
                float surface = FLOOR + Math.max(1 / 32f, level * (TOP - FLOOR));
                NeoForgeCatnipServices.FLUID_RENDERER.renderFluidBox(fluid, WALL, FLOOR, WALL, 1 - WALL, surface, 1 - WALL,
                    buffer, ms, light, false, true);
            }

            ItemStack seed = be.inputInv.getStackInSlot(CvdReactorBlockEntity.SEED_SLOT);
            if (seed.isEmpty())
                return;
            float grown = Mth.clamp(be.growth.getValue(partialTicks), 0, 1);
            float scale = 0.35f + 0.4f * grown;
            float time = AnimationTickHolder.getRenderTime(be.getLevel());
            float bob = (float) Math.sin(time / 12f) * 0.012f;
            ms.pushPose();
            ms.translate(0.5, 0.4 + bob, 0.5);
            ms.mulPose(Axis.YP.rotationDegrees(time * 2f % 360f));
            ms.scale(scale, scale, scale);
            Minecraft.getInstance().getItemRenderer().renderStatic(seed, ItemDisplayContext.FIXED, light,
                OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), 0);
            ms.popPose();
        }
    }
}
