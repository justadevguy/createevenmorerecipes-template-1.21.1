package com.more_recipes.even_more_recipes.kinetic.actors;

import com.more_recipes.even_more_recipes.kinetic.actors.client.SteelActorsClient;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterBlock;
import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

/** The Steel Harvester: Create's harvesting for the block in front and for the two blocks beside it. */
public class SteelHarvesterMovementBehaviour extends HarvesterMovementBehaviour {

    @Override
    public void visitNewPosition(MovementContext context, BlockPos pos) {
        Level world = context.world;
        if (world.isClientSide)
            return;
        if (ActorStrip.claim(world, pos))
            super.visitNewPosition(context, pos);
        for (BlockPos side : ActorStrip.sides(context, pos, context.state.getValue(HarvesterBlock.FACING)))
            if (world.isLoaded(side) && ActorStrip.claim(world, side))
                super.visitNewPosition(context, side);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffers) {
        if (!VisualizationManager.supportsVisualization(context.world))
            SteelActorsClient.renderHarvesterInContraption(context, renderWorld, matrices, buffers);
    }

    @Nullable
    @Override
    public ActorVisual createVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld,
        MovementContext movementContext) {
        return SteelActorsClient.harvesterVisual(visualizationContext, simulationWorld, movementContext);
    }
}
