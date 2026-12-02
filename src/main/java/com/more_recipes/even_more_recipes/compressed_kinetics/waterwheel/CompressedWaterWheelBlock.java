package com.more_recipes.even_more_recipes.compressed_kinetics.waterwheel;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlock;
import com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity;

import net.createmod.catnip.data.Iterate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's water wheel with {@value #CAPACITY_MULTIPLIER}x the stress capacity. It spins at the same speed (water flow
 * decides that); Create's WaterWheelBlockEntity does the work under our own block entity type.
 */
public class CompressedWaterWheelBlock extends WaterWheelBlock {

    /** Stress capacity per RPM compared to Create's water wheel. */
    public static final double CAPACITY_MULTIPLIER = 4;

    public CompressedWaterWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends WaterWheelBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_WATER_WHEEL_BE.get();
    }

    /** Create's rule (wheels next to each other must share an axis), for our wheels. */
    @Override
    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Axis axis = state.getValue(FACING).getAxis();
        for (Direction direction : Iterate.directions) {
            BlockState neighbour = level.getBlockState(pos.relative(direction));
            if (!neighbour.is(this))
                continue;
            if (neighbour.getValue(FACING).getAxis() != axis || axis != direction.getAxis())
                return false;
        }
        return true;
    }
}
