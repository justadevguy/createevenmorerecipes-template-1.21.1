package com.more_recipes.even_more_recipes.kinetic.bearing;

import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

import com.mojang.math.Axis;
import com.more_recipes.even_more_recipes.kinetic.bearing.client.SteelBearingVisual;
import com.more_recipes.even_more_recipes.kinetic.bearing.client.SteelStabilizedBearingVisual;
import com.more_recipes.even_more_recipes.kinetic.heat.client.KineticHeatClient;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.simibubi.create.content.contraptions.ControlledContraptionEntity;
import com.simibubi.create.content.contraptions.OrientedContraptionEntity;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;

import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.api.visualization.VisualizationManager;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * Create's {@code StabilizedBearingMovementBehaviour} for a Steel Mechanical Bearing carried on another contraption:
 * the top plate counter-rotates against the parent so the sub-contraption stays still. Create's is hard-wired to its
 * own top plate model, so this is a copy that draws the steel one (its counter-rotation helper is package-private).
 */
public class SteelBearingMovementBehaviour implements MovementBehaviour {

    @Override
    public ItemStack canBeDisabledVia(MovementContext context) {
        return null;
    }

    @Override
    public boolean disableBlockEntityRendering() {
        return true;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld,
                                    ContraptionMatrices matrices, MultiBufferSource buffer) {
        if (VisualizationManager.supportsVisualization(context.world))
            return;

        Direction facing = context.state.getValue(BlockStateProperties.FACING);
        SuperByteBuffer superBuffer = CachedBuffers.partial(KineticHeatClient.STEEL_BEARING_TOP, context.state);
        float partialTicks = AnimationTickHolder.getPartialTicks();

        Quaternionf orientation = SteelBearingVisual.blockOrientation(facing);
        float angle = counterRotationAngle(context, facing, partialTicks) * facing.getAxisDirection().getStep();
        Quaternionf rotation = Axis.of(facing.step()).rotationDegrees(angle);
        rotation.mul(orientation);

        superBuffer.transform(matrices.getModel());
        superBuffer.rotateCentered(rotation);
        superBuffer.light(LevelRenderer.getLightColor(renderWorld, context.localPos))
            .useLevelLight(context.world, matrices.getWorld())
            .renderInto(matrices.getViewProjection(), buffer.getBuffer(RenderType.solid()));
    }

    @Nullable
    @Override
    public ActorVisual createVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld,
                                    MovementContext movementContext) {
        return new SteelStabilizedBearingVisual(visualizationContext, simulationWorld, movementContext);
    }

    /** How far to turn the top plate against the parent contraption's rotation, in degrees. */
    public static float counterRotationAngle(MovementContext context, Direction facing, float partialTicks) {
        if (!context.contraption.canBeStabilized(facing, context.localPos))
            return 0;

        float offset = 0;
        Direction.Axis axis = facing.getAxis();
        AbstractContraptionEntity entity = context.contraption.entity;
        if (entity instanceof ControlledContraptionEntity controlled) {
            offset = -controlled.getAngle(partialTicks);
        } else if (entity instanceof OrientedContraptionEntity oriented) {
            if (axis.isVertical())
                offset = -oriented.getViewYRot(partialTicks);
            else if (oriented.isInitialOrientationPresent() && oriented.getInitialOrientation().getAxis() == axis)
                offset = -oriented.getViewXRot(partialTicks);
        }
        return offset;
    }
}
