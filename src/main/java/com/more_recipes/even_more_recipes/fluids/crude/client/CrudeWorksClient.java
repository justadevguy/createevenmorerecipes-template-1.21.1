package com.more_recipes.even_more_recipes.fluids.crude.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.fluids.crude.CrudeWorks;
import com.more_recipes.even_more_recipes.fluids.crude.MudPumpBlockEntity;
import com.more_recipes.even_more_recipes.fluids.crude.PumpjackBlockEntity;
import com.simibubi.create.content.kinetics.base.ShaftRenderer;
import com.simibubi.create.content.kinetics.base.ShaftVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client side of F2: the Pumpjacks' rocking walking beam and the spinning shafts of the Pumpjacks and the Mud Pump.
 * The beam is a partial model drawn by the Pumpjack's block entity renderer in the upper block, so the renderer stays
 * on under Flywheel (the shaft itself is drawn by a Flywheel visual then).
 */
public final class CrudeWorksClient {

    private static ResourceLocation model(String path) {
        return ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path);
    }

    /** The beam, written for a Pumpjack whose head points south. */
    public static final PartialModel BEAM = PartialModel.of(model("pumpjack/beam"));
    public static final PartialModel STEEL_BEAM = PartialModel.of(model("steel_pumpjack/beam"));

    /** Beam swing in degrees either side of level. */
    private static final float SWING = 16f;

    private CrudeWorksClient() {}

    public static void init(IEventBus modEventBus) {
        modEventBus.addListener(CrudeWorksClient::registerRenderers);
        modEventBus.addListener(CrudeWorksClient::registerVisuals);
    }

    private static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(CrudeWorks.PUMPJACK_BE.get(), c -> new PumpjackRenderer(c, BEAM));
        event.registerBlockEntityRenderer(CrudeWorks.STEEL_PUMPJACK_BE.get(), c -> new PumpjackRenderer(c, STEEL_BEAM));
        event.registerBlockEntityRenderer(CrudeWorks.MUD_PUMP.type().get(), ShaftRenderer<MudPumpBlockEntity>::new);
    }

    private static void registerVisuals(FMLClientSetupEvent event) {
        // Keep the vanilla renderer on: it draws the beam.
        SimpleBlockEntityVisualizer.builder(CrudeWorks.PUMPJACK_BE.get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> false).apply();
        SimpleBlockEntityVisualizer.builder(CrudeWorks.STEEL_PUMPJACK_BE.get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> false).apply();
        SimpleBlockEntityVisualizer.builder(CrudeWorks.MUD_PUMP.type().get())
            .factory((context, be, partialTick) -> new ShaftVisual<>(context, be, partialTick)).skipVanillaRender(be -> true).apply();
    }

    /** The shaft (unless Flywheel draws it) and the walking beam, which rocks with the shaft's speed. */
    private static class PumpjackRenderer extends ShaftRenderer<PumpjackBlockEntity> {
        private final PartialModel beam;

        PumpjackRenderer(BlockEntityRendererProvider.Context context, PartialModel beam) {
            super(context);
            this.beam = beam;
        }

        @Override
        protected void renderSafe(PumpjackBlockEntity be, float partialTicks, PoseStack ms, MultiBufferSource buffer, int light,
                                  int overlay) {
            super.renderSafe(be, partialTicks, ms, buffer, light, overlay);
            BlockState state = be.getBlockState();
            Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
            float time = AnimationTickHolder.getRenderTime(be.getLevel());
            float phase = (time * be.getSpeed() * 3f / 10f) % 360f;
            float tilt = SWING * (float) Math.sin(Math.toRadians(phase));
            CachedBuffers.partialFacing(beam, state, facing).translate(0, 1, 0).center().rotateXDegrees(tilt).uncenter()
                .light(light).renderInto(ms, buffer.getBuffer(RenderType.cutout()));
        }

        @Override
        public boolean shouldRenderOffScreen(PumpjackBlockEntity be) {
            return false;
        }

        @Override
        public AABB getRenderBoundingBox(PumpjackBlockEntity be) {
            return new AABB(be.getBlockPos()).inflate(2).expandTowards(0, 2, 0);
        }
    }
}
