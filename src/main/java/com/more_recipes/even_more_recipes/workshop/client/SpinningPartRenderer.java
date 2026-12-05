package com.more_recipes.even_more_recipes.workshop.client;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * The usual moving part of a Workshop machine: one partial model spinning about the block's rotation axis at the
 * machine's speed, drawn by Create's kinetic renderer when Flywheel is off and by a {@link SingleAxisRotatingVisual}
 * when it is on (Create's renderer stops drawing then, so both are needed). One call each per block entity type:
 * <pre>{@code
 * SpinningPartRenderer.register(event, OilPresses.PRESS.type().get(), SCREW);   // registerRenderers
 * SpinningPartRenderer.visual(OilPresses.PRESS.type().get(), SCREW);            // registerVisuals
 * }</pre>
 * Partials must be created during client mod construction ({@link #partial}, in a static field of a class that
 * {@code WorkshopClient.init()} loads).
 */
public class SpinningPartRenderer<BE extends KineticBlockEntity> extends KineticBlockEntityRenderer<BE> {

    private final PartialModel part;

    public SpinningPartRenderer(BlockEntityRendererProvider.Context context, PartialModel part) {
        super(context);
        this.part = part;
    }

    @Override
    protected SuperByteBuffer getRotatedModel(BE be, BlockState state) {
        return CachedBuffers.partial(part, state);
    }

    /** A partial model at {@code createevenmorerecipes:block/<path>}. */
    public static PartialModel partial(String path) {
        return PartialModel.of(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "block/" + path));
    }

    public static <BE extends KineticBlockEntity> void register(EntityRenderersEvent.RegisterRenderers event,
                                                                BlockEntityType<BE> type, PartialModel part) {
        event.registerBlockEntityRenderer(type, context -> new SpinningPartRenderer<>(context, part));
    }

    public static <BE extends KineticBlockEntity> void visual(BlockEntityType<BE> type, PartialModel part) {
        SimpleBlockEntityVisualizer.builder(type)
            .factory(SingleAxisRotatingVisual.of(part))
            .skipVanillaRender(be -> true)
            .apply();
    }
}
