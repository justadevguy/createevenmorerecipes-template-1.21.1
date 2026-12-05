package com.more_recipes.even_more_recipes.kinetic.actors;

import com.more_recipes.even_more_recipes.kinetic.actors.client.SteelActorsClient;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.kinetics.saw.SawMovementBehaviour;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** The Steel Saw on a contraption: 3x the break speed (so 3x the tree-felling pace), Create's saw otherwise. */
public class SteelSawMovementBehaviour extends SawMovementBehaviour {

    @Override
    protected float getBlockBreakingSpeed(MovementContext context) {
        return super.getBlockBreakingSpeed(context) * SteelSawBlockEntity.SPEED_MULTIPLIER;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        SteelActorsClient.renderSawInContraption(context, renderWorld, matrices, buffer);
    }
}
