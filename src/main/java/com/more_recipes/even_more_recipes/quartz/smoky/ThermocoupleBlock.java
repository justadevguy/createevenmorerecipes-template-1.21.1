package com.more_recipes.even_more_recipes.quartz.smoky;

import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Thermocouple: a full block pressed against a {@link TemperatureSource} (Blast Furnace part, Hot Blast Stove, Bessemer
 * Converter). FACING is the way it looks, towards the host; the shaft comes out of the opposite face. It only places
 * against a source; if the source goes away later it just stops generating.
 */
public class ThermocoupleBlock extends DirectionalKineticBlock implements IBE<ThermocoupleBlockEntity> {

    public ThermocoupleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        LevelReader level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        Direction towardsClicked = context.getClickedFace().getOpposite();
        if (isSource(level, pos.relative(towardsClicked)))
            return defaultBlockState().setValue(FACING, towardsClicked);
        for (Direction direction : context.getNearestLookingDirections())
            if (isSource(level, pos.relative(direction)))
                return defaultBlockState().setValue(FACING, direction);
        return null;
    }

    private static boolean isSource(LevelReader level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TemperatureSource;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<ThermocoupleBlockEntity> getBlockEntityClass() {
        return ThermocoupleBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ThermocoupleBlockEntity> getBlockEntityType() {
        return SmokyQuartz.THERMOCOUPLE.type().get();
    }
}
