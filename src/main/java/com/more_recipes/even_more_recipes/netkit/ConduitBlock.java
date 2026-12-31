package com.more_recipes.even_more_recipes.netkit;

import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticBlock;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;

/** One piece of a network: joins the same conduit and the ports of its network. */
public class ConduitBlock extends Block implements IWrenchable {

    private static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);

    public ConduitBlock(Properties properties) {
        super(properties);
        BlockState state = stateDefinition.any();
        for (BooleanProperty side : PneumaticBlock.CONNECTION)
            state = state.setValue(side, false);
        registerDefaultState(state);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.connections(state, PneumaticBlock.CONNECTION, rotation::rotate);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.connections(state, PneumaticBlock.CONNECTION, mirror::mirror);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        for (BooleanProperty side : PneumaticBlock.CONNECTION)
            builder.add(side);
    }

    /** Whether `neighbour`, on the `side` of this conduit, belongs to the network. */
    protected boolean joins(BlockState neighbour, Direction side) {
        return neighbour.is(this) || neighbour.getBlock() instanceof PortBlock port && port.conduit() == this
            && neighbour.getValue(PortBlock.FACING) != side.getOpposite();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = defaultBlockState();
        for (Direction side : Direction.values())
            state = state.setValue(PneumaticBlock.CONNECTION[side.get3DDataValue()],
                joins(context.getLevel().getBlockState(context.getClickedPos().relative(side)), side));
        return state;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction side, BlockState neighbour, LevelAccessor level, BlockPos pos,
                                     BlockPos neighbourPos) {
        return state.setValue(PneumaticBlock.CONNECTION[side.get3DDataValue()], joins(neighbour, side));
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        if (!old.is(this))
            NetKit.changed();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState now, boolean moving) {
        if (!now.is(this))
            NetKit.changed();
        super.onRemove(state, level, pos, now, moving);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        VoxelShape shape = CORE;
        for (Direction side : Direction.values())
            if (PneumaticBlock.connected(state, side))
                shape = Shapes.or(shape, arm(side));
        return shape;
    }

    static VoxelShape arm(Direction side) {
        double[] from = { 5, 5, 5 };
        double[] to = { 11, 11, 11 };
        int axis = side.getAxis().ordinal();
        from[axis] = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 11 : 0;
        to[axis] = side.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 16 : 5;
        return Block.box(from[0], from[1], from[2], to[0], to[1], to[2]);
    }
}
