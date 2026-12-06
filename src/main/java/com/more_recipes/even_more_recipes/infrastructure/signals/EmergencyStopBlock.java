package com.more_recipes.even_more_recipes.infrastructure.signals;

import com.mojang.serialization.MapCodec;

import net.createmod.catnip.math.VoxelShaper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A big red mushroom button. Pressing toggles a latch (STOPPED). Latched it emits redstone 15 and is in the
 * {@link EStopRegistry}, which stops every Create generator within 16 blocks (through the Infrastructure mixin). Breaking or
 * moving a latched one unlatches it. Nothing is stored in a block entity: the registry is saved level data.
 */
public class EmergencyStopBlock extends FaceAttachedHorizontalDirectionalBlock {

    public static final MapCodec<EmergencyStopBlock> CODEC = simpleCodec(EmergencyStopBlock::new);
    public static final BooleanProperty STOPPED = BooleanProperty.create("stopped");

    private static final VoxelShaper SHAPE = VoxelShaper.forDirectional(Block.box(3, 0, 3, 13, 5, 13), Direction.UP);

    public EmergencyStopBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(FACE, AttachFace.WALL)
            .setValue(STOPPED, false));
    }

    @Override
    protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, FACE, STOPPED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE.get(getConnectedDirection(state));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level instanceof ServerLevel server) {
            boolean stopped = !state.getValue(STOPPED);
            level.setBlock(pos, state.setValue(STOPPED, stopped), Block.UPDATE_ALL);
            level.playSound(null, pos, stopped ? SoundEvents.IRON_TRAPDOOR_CLOSE : SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundSource.BLOCKS, .8f, stopped ? .7f : 1.1f);
            notifyNeighbours(level, pos, state);
            EStopRegistry.setLatched(server, pos, stopped);
            if (stopped && player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)
                com.more_recipes.even_more_recipes.infrastructure.InfrastructureAdvancements.ALL_HANDS.get().trigger(serverPlayer);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void notifyNeighbours(Level level, BlockPos pos, BlockState state) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(STOPPED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && state.getValue(STOPPED)) {
            notifyNeighbours(level, pos, state);
            if (level instanceof ServerLevel server)
                EStopRegistry.setLatched(server, pos, false);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
