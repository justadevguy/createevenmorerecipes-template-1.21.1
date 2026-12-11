package com.more_recipes.even_more_recipes.utility_alloys.heater;

import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * Kinetic Induction Heater: converts rotational SU into heat without fuel.
 * Uses Create's {@link BlazeBurnerBlock#HEAT_LEVEL} so Basins, Boilers, and Stills recognize it automatically.
 */
public class InductionHeaterBlock extends HorizontalAxisKineticBlock implements IBE<InductionHeaterBlockEntity> {

    private final boolean compressed;

    public InductionHeaterBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_AXIS);
    }

    @Override
    public Class<InductionHeaterBlockEntity> getBlockEntityClass() {
        return InductionHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends InductionHeaterBlockEntity> getBlockEntityType() {
        return compressed
            ? InductionHeaters.COMPRESSED_INDUCTION_HEATER_BE.get()
            : InductionHeaters.INDUCTION_HEATER_BE.get();
    }
}
