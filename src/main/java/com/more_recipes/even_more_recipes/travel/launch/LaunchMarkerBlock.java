package com.more_recipes.even_more_recipes.travel.launch;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A flat target a Launch Cannon aims at; it gives a redstone pulse when someone lands on it from a cannon. */
public class LaunchMarkerBlock extends Block {

    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final double HEIGHT = 3 / 16.0;
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 3, 16);
    private static final String PICKED = "cemr_launch_marker";

    public LaunchMarkerBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    /** Remembers the marker for the next cannon the player clicks. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hit) {
        if (!level.isClientSide) {
            CompoundTag tag = new CompoundTag();
            tag.putLong("Pos", pos.asLong());
            tag.putString("Dimension", level.dimension().location().toString());
            player.getPersistentData().put(PICKED, tag);
            player.displayClientMessage(Component.translatable(Launchers.TEXT + "picked"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    static BlockPos picked(Player player) {
        CompoundTag tag = player.getPersistentData().getCompound(PICKED);
        return tag.getString("Dimension").equals(player.level().dimension().location().toString())
            ? BlockPos.of(tag.getLong("Pos")) : null;
    }

    static void forget(Player player) {
        player.getPersistentData().remove(PICKED);
    }

    static void pulse(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof LaunchMarkerBlock block))
            return;
        level.setBlock(pos, state.setValue(POWERED, true), Block.UPDATE_ALL);
        level.updateNeighborsAt(pos.below(), block);
        level.scheduleTick(pos, block, 10);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        level.setBlock(pos, state.setValue(POWERED, false), Block.UPDATE_ALL);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return side == Direction.UP ? getSignal(state, level, pos, side) : 0;
    }
}
