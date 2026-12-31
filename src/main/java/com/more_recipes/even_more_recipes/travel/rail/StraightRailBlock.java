package com.more_recipes.even_more_recipes.travel.rail;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RailBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.minecraft.world.phys.Vec3;

/** A straight-only rail that reads redstone itself and, unlike Powered or Activator Rails, never boosts, brakes or ejects. */
public abstract class StraightRailBlock extends BaseRailBlock {

    public static final EnumProperty<RailShape> SHAPE = BlockStateProperties.RAIL_SHAPE_STRAIGHT;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    protected StraightRailBlock(Properties properties) {
        super(true, properties);
        registerDefaultState(stateDefinition.any().setValue(SHAPE, RailShape.NORTH_SOUTH).setValue(POWERED, false)
            .setValue(WATERLOGGED, false));
    }

    @Override
    public Property<RailShape> getShapeProperty() {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(SHAPE, POWERED, WATERLOGGED);
    }

    @Override
    protected void updateState(BlockState state, Level level, BlockPos pos, Block neighbor) {
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, powered), UPDATE_ALL);
        if (powered)
            onPowered(level, pos);
    }

    /** Server side, on the rising redstone edge. */
    protected void onPowered(Level level, BlockPos pos) {}

    /** Stops the cart in the middle of this block. */
    protected static void hold(BlockPos pos, AbstractMinecart cart) {
        cart.setDeltaMovement(Vec3.ZERO);
        cart.setPos(pos.getX() + 0.5, cart.getY(), pos.getZ() + 0.5);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        RailShape shape = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, state.getValue(SHAPE))
            .rotate(rotation).getValue(RailBlock.SHAPE);
        return state.setValue(SHAPE, shape);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        RailShape shape = Blocks.RAIL.defaultBlockState().setValue(RailBlock.SHAPE, state.getValue(SHAPE))
            .mirror(mirror).getValue(RailBlock.SHAPE);
        return state.setValue(SHAPE, shape);
    }
}
