package com.more_recipes.even_more_recipes.parallel.press;

import java.util.List;
import java.util.Optional;

import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.simibubi.create.content.kinetics.press.MechanicalPressBlockEntity;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * Create's press acting on three lanes per stroke: belts and depots under the side lanes reach it through the side
 * parts, items on the ground under any lane are pressed by {@link ParallelPressingBehaviour}, and three basins each
 * compact their own recipe ({@link LaneBasins}).
 */
public class ParallelPressBlockEntity extends MechanicalPressBlockEntity {

    private LaneBasins lanes;

    public ParallelPressBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    private LaneBasins lanes() {
        if (lanes == null)
            lanes = new LaneBasins(this);
        return lanes;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        behaviours.remove(pressingBehaviour);
        pressingBehaviour = new ParallelPressingBehaviour(this);
        behaviours.add(pressingBehaviour);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return super.createRenderBoundingBox().inflate(1, 0, 1);
    }

    @Override
    protected Optional<BasinBlockEntity> getBasin() {
        return lanes().activeBasin();
    }

    @Override
    protected boolean updateBasin() {
        if (!isSpeedRequirementFulfilled() || getSpeed() == 0 || isRunning() || level == null || level.isClientSide)
            return true;
        if (!lanes().refresh(this::getMatchingRecipes))
            return true;
        currentRecipe = lanes().representative();
        startProcessingBasin();
        sendData();
        return true;
    }

    @Override
    protected void applyBasinRecipe() {
        lanes().applyAll();
    }

    @Override
    public void onPressingCompleted() {
        if (pressingBehaviour.onBasin() && lanes().refresh(this::getMatchingRecipes)) {
            currentRecipe = lanes().representative();
            startProcessingBasin();
        } else
            basinChecker.scheduleUpdate();
    }
}
