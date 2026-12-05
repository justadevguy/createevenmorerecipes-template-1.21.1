package com.more_recipes.even_more_recipes.workshop.trip_hammer.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripAnvils;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.simibubi.create.content.kinetics.belt.BeltBlock;
import com.simibubi.create.content.kinetics.belt.BeltBlockEntity;
import com.simibubi.create.content.logistics.depot.DepotRenderer;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Client side of the Trip Anvil and Trip Hammer: the hammer head partial, the anvil inside a belt, renderers. */
public final class TripHammerClient {

    /** The hammer head (pole and head), dropped by {@link TripHammerRenderer} / {@link TripHammerVisual}. */
    public static final PartialModel HEAD = SpinningPartRenderer.partial("trip_hammer/head");
    /** The small anvil drawn inside a belt segment, modelled along Z (belt facing north). */
    public static final PartialModel BELT_ANVIL = SpinningPartRenderer.partial("trip_anvil/belt_insert");

    private TripHammerClient() {}

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(TripHammers.TRIP_ANVIL_BE.get(), DepotRenderer::new);
        event.registerBlockEntityRenderer(TripHammers.TRIP_HAMMER_BE.get(), TripHammerRenderer::new);
    }

    public static void registerVisuals() {
        // The renderer keeps running with Flywheel on: it draws the filter slot (the head is the visual's).
        SimpleBlockEntityVisualizer.builder(TripHammers.TRIP_HAMMER_BE.get())
            .factory(TripHammerVisual::new)
            .skipVanillaRender(be -> false)
            .apply();
    }

    /** From the belt renderer mixin: the anvil of a belt segment that has one. */
    public static void renderBeltAnvil(BeltBlockEntity be, PoseStack ms, MultiBufferSource buffer, int light) {
        if (!TripAnvils.hasAnvil(be))
            return;
        BlockState state = be.getBlockState();
        if (!state.hasProperty(BeltBlock.HORIZONTAL_FACING))
            return;
        CachedBuffers.partialFacing(BELT_ANVIL, state, state.getValue(BeltBlock.HORIZONTAL_FACING))
            .light(light)
            .renderInto(ms, buffer.getBuffer(RenderType.solid()));
    }
}
