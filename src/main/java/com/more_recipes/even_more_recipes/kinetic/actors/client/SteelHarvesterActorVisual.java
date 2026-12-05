package com.more_recipes.even_more_recipes.kinetic.actors.client;

import com.simibubi.create.content.contraptions.actors.harvester.HarvesterActorVisual;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;

/** Create's harvester actor visual, rolling the steel blade. */
public class SteelHarvesterActorVisual extends HarvesterActorVisual {

    public SteelHarvesterActorVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld,
        MovementContext movementContext) {
        super(visualizationContext, simulationWorld, movementContext);
    }

    @Override
    protected PartialModel getRollingPartial() {
        return SteelActorsClient.HARVESTER_BLADE;
    }
}
