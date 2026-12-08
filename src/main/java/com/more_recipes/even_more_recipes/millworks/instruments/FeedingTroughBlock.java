package com.more_recipes.even_more_recipes.millworks.instruments;

import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Feeding Trough: a half-height Cast Iron box of 9 slots that puts animals in love. */
public class FeedingTroughBlock extends Block implements IBE<FeedingTroughBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 8, 16);

    public FeedingTroughBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (player.isSpectator())
            return InteractionResult.PASS;
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, be -> player.openMenu(be));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FeedingTroughBlockEntity be)
            net.minecraft.world.Containers.dropContents(level, pos, be.container());
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof FeedingTroughBlockEntity be
            ? net.minecraft.world.inventory.AbstractContainerMenu.getRedstoneSignalFromContainer(be.container()) : 0;
    }

    @Override
    public Class<FeedingTroughBlockEntity> getBlockEntityClass() {
        return FeedingTroughBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FeedingTroughBlockEntity> getBlockEntityType() {
        return MillInstruments.FEEDING_TROUGH_BE.get();
    }
}
