package com.more_recipes.even_more_recipes.quartz.rose;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;

/**
 * A 16-step redstone sequencer (see {@link QuartzSequencerBlockEntity}). Like a repeater, FACING points to the back
 * (the input); the output is on the opposite side and carries the strength of the current step. {@code POWERED} is
 * the state of the back input, kept to find rising edges. The pattern is edited in a menu (right click).
 */
public class QuartzSequencerBlock extends DiodeBlock implements IBE<QuartzSequencerBlockEntity>, IWrenchable {

    public static final MapCodec<QuartzSequencerBlock> CODEC = simpleCodec(QuartzSequencerBlock::new);

    public QuartzSequencerBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends DiodeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        // Start with the input as it is, so a signal already there is not a rising edge.
        return state.setValue(POWERED, getInputSignal(context.getLevel(), context.getClickedPos(), state) > 0);
    }

    @Override
    protected int getDelay(BlockState state) {
        return 2;
    }

    /** The current step's strength (the block entity answers on both sides). */
    @Override
    protected int getOutputSignal(BlockGetter level, BlockPos pos, BlockState state) {
        return level.getBlockEntity(pos) instanceof QuartzSequencerBlockEntity be ? be.strength() : 0;
    }

    @Override
    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return state.getValue(FACING) == side ? getOutputSignal(level, pos, state) : 0;
    }

    @Override
    public boolean isSignalSource(BlockState state) {
        return true;
    }

    /** Rising edge on the back: one step on. */
    @Override
    protected void checkTickOnNeighbor(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide)
            return;
        boolean input = getInputSignal(level, pos, state) > 0;
        if (input == state.getValue(POWERED))
            return;
        level.setBlock(pos, state.setValue(POWERED, input), Block.UPDATE_CLIENTS);
        if (input)
            withBlockEntityDo(level, pos, QuartzSequencerBlockEntity::advance);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {}

    /** The output or the step index changed: tell the block in front and any comparator. */
    public void outputChanged(Level level, BlockPos pos, BlockState state) {
        updateNeighborsInFront(level, pos, state);
        level.updateNeighbourForOutputSignal(pos, this);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown() || AllItems.WRENCH.isIn(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof QuartzSequencerBlockEntity be)
            player.openMenu(be, pos);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    /** The step index, 0-15. */
    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof QuartzSequencerBlockEntity be ? be.step() : 0;
    }

    @Override
    public Class<QuartzSequencerBlockEntity> getBlockEntityClass() {
        return QuartzSequencerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends QuartzSequencerBlockEntity> getBlockEntityType() {
        return RoseQuartzBlocks.SEQUENCER_BE.get();
    }
}
