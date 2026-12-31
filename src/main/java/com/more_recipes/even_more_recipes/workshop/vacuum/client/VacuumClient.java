package com.more_recipes.even_more_recipes.workshop.vacuum.client;

import com.more_recipes.even_more_recipes.workshop.client.SpinningPartRenderer;
import com.more_recipes.even_more_recipes.workshop.vacuum.ItemVacuums;
import com.more_recipes.even_more_recipes.workshop.vacuum.VacuumTier;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The Item Vacuums' fan: a partial spinning with the shaft below (placed), or at the constant moving RPM on a
 * contraption ({@link #renderFanInContraption}, {@link #fanVisual}).
 */
public final class VacuumClient {

    public static final PartialModel ANDESITE_FAN = SpinningPartRenderer.partial("andesite_item_vacuum/fan");
    public static final PartialModel BRASS_FAN = SpinningPartRenderer.partial("brass_item_vacuum/fan");
    public static final PartialModel CALLOY_FAN = SpinningPartRenderer.partial("calloy_item_vacuum/fan");
    public static final PartialModel GALVANIZED_FAN = SpinningPartRenderer.partial("galvanized_item_vacuum/fan");
    public static final PartialModel COMPRESSED_FAN = SpinningPartRenderer.partial("compressed_item_vacuum/fan");
    public static final PartialModel SUPER_FAN = SpinningPartRenderer.partial("supercompressed_item_vacuum/fan");

    private VacuumClient() {}

    public static PartialModel fan(VacuumTier tier) {
        return switch (tier) {
            case ANDESITE -> ANDESITE_FAN;
            case BRASS -> BRASS_FAN;
            case CALLOY -> CALLOY_FAN;
            case GALVANIZED -> GALVANIZED_FAN;
            case COMPRESSED -> COMPRESSED_FAN;
            case SUPER -> SUPER_FAN;
        };
    }

    /** Must run during client mod construction, before models load. */
    public static void init() {}

    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (VacuumTier tier : VacuumTier.values())
            SpinningPartRenderer.register(event, ItemVacuums.machine(tier).type().get(), fan(tier));
    }

    public static void registerVisuals() {
        for (VacuumTier tier : VacuumTier.values())
            SpinningPartRenderer.visual(ItemVacuums.machine(tier).type().get(), fan(tier));
    }

    /** Degrees per second of the fan on a contraption: the moving RPM (6 degrees per RPM per second). */
    public static final float MOVING_DEGREES_PER_SECOND = VacuumTier.MOVING_RPM * 6;

    /** The fan on a contraption without Flywheel. */
    public static void renderFanInContraption(VacuumTier tier, MovementContext context, VirtualRenderWorld renderWorld,
                                              ContraptionMatrices matrices, MultiBufferSource buffer) {
        SuperByteBuffer fan = CachedBuffers.partial(fan(tier), context.state);
        float speed = context.disabled ? 0 : MOVING_DEGREES_PER_SECOND;
        float angle = (AnimationTickHolder.getRenderTime() / 20 * speed) % 360;
        fan.transform(matrices.getModel())
            .center()
            .rotateYDegrees(angle)
            .uncenter()
            .light(LevelRenderer.getLightColor(renderWorld, context.localPos))
            .useLevelLight(context.world, matrices.getWorld())
            .renderInto(matrices.getViewProjection(), buffer.getBuffer(RenderType.solid()));
    }

    /** The fan on a contraption with Flywheel. */
    public static ActorVisual fanVisual(VacuumTier tier, VisualizationContext visualizationContext,
                                        VirtualRenderWorld world, MovementContext context) {
        return new VacuumFanActorVisual(visualizationContext, world, context, fan(tier));
    }
}
