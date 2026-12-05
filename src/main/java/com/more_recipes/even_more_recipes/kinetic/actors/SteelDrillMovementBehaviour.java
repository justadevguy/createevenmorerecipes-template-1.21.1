package com.more_recipes.even_more_recipes.kinetic.actors;

import com.more_recipes.even_more_recipes.kinetic.actors.client.SteelActorsClient;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.kinetics.drill.DrillMovementBehaviour;
import com.simibubi.create.foundation.utility.BlockHelper;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

/** The Steel Drill on a contraption: 3x the break speed, and the drill's enchantment decides the drops. */
public class SteelDrillMovementBehaviour extends DrillMovementBehaviour {

    @Override
    protected float getBlockBreakingSpeed(MovementContext context) {
        return super.getBlockBreakingSpeed(context) * SteelDrillBlockEntity.SPEED_MULTIPLIER;
    }

    @Override
    protected void destroyBlock(MovementContext context, BlockPos breakingPos) {
        // The enchantment rides in the block entity data the contraption captured when it was assembled.
        DrillEnchantment enchantment = DrillEnchantment.fromNbt(context.blockEntityData);
        ItemStack tool = DrillEnchantment.toolFor(enchantment, context.world.registryAccess());
        BlockHelper.destroyBlockAs(context.world, breakingPos, null, tool, 1f, stack -> collectOrDropItem(context, stack));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
        ContraptionMatrices matrices, MultiBufferSource buffer) {
        if (!VisualizationManager.supportsVisualization(context.world))
            SteelActorsClient.renderDrillInContraption(context, renderWorld, matrices, buffer);
    }

    @Nullable
    @Override
    public ActorVisual createVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld,
        MovementContext movementContext) {
        return SteelActorsClient.drillVisual(visualizationContext, simulationWorld, movementContext);
    }
}
