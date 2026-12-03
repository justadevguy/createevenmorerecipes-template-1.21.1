package com.more_recipes.even_more_recipes.parallel;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;

/**
 * A side lane of a {@link ParallelRow} machine. It has no item and drops nothing: breaking it breaks the master
 * (which drops itself and removes the other part), and it disappears if its master goes.
 */
public class ParallelPartBlock extends Block implements IBE<ParallelPartBlockEntity> {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;
    /** True when this part is on the positive side of its master along {@link #AXIS}. */
    public static final BooleanProperty POSITIVE = BooleanProperty.create("positive");

    public ParallelPartBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(AXIS, Direction.Axis.X).setValue(POSITIVE, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(AXIS, POSITIVE));
    }

    public static BlockPos masterPos(BlockState state, BlockPos pos) {
        return pos.relative(state.getValue(AXIS), state.getValue(POSITIVE) ? -1 : 1);
    }

    private static boolean hasMaster(LevelReader level, BlockState state, BlockPos pos) {
        return level.getBlockState(masterPos(state, pos)).getBlock() instanceof ParallelRow;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level,
                                     BlockPos pos, BlockPos neighborPos) {
        if (neighborPos.equals(masterPos(state, pos)) && !(neighborState.getBlock() instanceof ParallelRow))
            return Blocks.AIR.defaultBlockState();
        return state;
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && hasMaster(level, state, pos)) {
            BlockPos master = masterPos(state, pos);
            if (player.isCreative())
                level.removeBlock(master, false);
            else
                level.destroyBlock(master, true, player);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(level.getBlockState(masterPos(state, pos)).getBlock());
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<ParallelPartBlockEntity> getBlockEntityClass() {
        return ParallelPartBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ParallelPartBlockEntity> getBlockEntityType() {
        return ParallelMachines.PART_BE.get();
    }
}
