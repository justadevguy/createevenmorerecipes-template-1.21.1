package com.more_recipes.even_more_recipes.oilworks.pig;

import com.more_recipes.even_more_recipes.util.Rotations;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import com.mojang.serialization.MapCodec;

/**
 * Pig Launcher: holds up to {@value #MAX_PIGS} Pipeline Pigs (right-click with pigs to load, empty hand to take one
 * back; no block entity, the count is the {@link #PIGS} property) and sends one down the pipe it faces on every rising
 * redstone edge ({@link PigScrub}).
 */
public class PigLauncherBlock extends DirectionalBlock {
    public static final MapCodec<PigLauncherBlock> CODEC = simpleCodec(PigLauncherBlock::new);
    public static final int MAX_PIGS = 8;
    public static final IntegerProperty PIGS = IntegerProperty.create("pigs", 0, MAX_PIGS);
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;

    public PigLauncherBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PIGS, 0)
            .setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PIGS, POWERED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return Rotations.facing(state, FACING, rotation);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return Rotations.facing(state, FACING, mirror);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hit) {
        int pigs = state.getValue(PIGS);
        if (stack.is(PipelinePigs.PIG.get())) {
            if (pigs >= MAX_PIGS)
                return ItemInteractionResult.CONSUME;
            if (!level.isClientSide) {
                int add = Math.min(stack.getCount(), MAX_PIGS - pigs);
                if (!player.getAbilities().instabuild)
                    stack.shrink(add);
                level.setBlock(pos, state.setValue(PIGS, pigs + add), 3);
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8f, 1f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.isEmpty() && pigs > 0) {
            if (!level.isClientSide) {
                player.getInventory().placeItemBackInInventory(new ItemStack(PipelinePigs.PIG.get()));
                level.setBlock(pos, state.setValue(PIGS, pigs - 1), 3);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos,
                                   boolean movedByPiston) {
        if (level.isClientSide)
            return;
        boolean powered = level.hasNeighborSignal(pos);
        if (powered == state.getValue(POWERED))
            return;
        state = state.setValue(POWERED, powered);
        int pigs = state.getValue(PIGS);
        if (powered && pigs > 0 && level instanceof ServerLevel server) {
            int scrubbed = PigScrub.run(server, pos.relative(state.getValue(FACING)));
            if (scrubbed > 0) {
                state = state.setValue(PIGS, pigs - 1);
                level.playSound(null, pos, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.6f, 1.6f);
            }
        }
        level.setBlock(pos, state, 3);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && !level.isClientSide && state.getValue(PIGS) > 0)
            Block.popResource(level, pos, new ItemStack(PipelinePigs.PIG.get(), state.getValue(PIGS)));
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}
