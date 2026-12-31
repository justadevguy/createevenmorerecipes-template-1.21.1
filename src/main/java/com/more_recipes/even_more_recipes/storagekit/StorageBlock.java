package com.more_recipes.even_more_recipes.storagekit;

import java.util.function.Supplier;

import com.more_recipes.even_more_recipes.util.HorizontalFacingBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/** Block of a {@link StorageBlockEntity}; the front turns to the player. */
public class StorageBlock extends HorizontalFacingBlock implements IBE<StorageBlockEntity> {

    private final StorageSpec spec;
    private final Supplier<BlockEntityType<StorageBlockEntity>> type;

    public StorageBlock(Properties properties, StorageSpec spec, Supplier<BlockEntityType<StorageBlockEntity>> type) {
        super(properties);
        this.spec = spec;
        this.type = type;
    }

    public StorageSpec spec() {
        return spec;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                              BlockHitResult hit) {
        if (spec.window() || stack.isEmpty() || !spec.accepts(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        return level.isClientSide || level.getBlockEntity(pos) instanceof StorageBlockEntity store && store.click(player, hand)
            ? ItemInteractionResult.sidedSuccess(level.isClientSide) : ItemInteractionResult.CONSUME;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof StorageBlockEntity store) {
            if (spec.window())
                player.openMenu(store);
            else if (player.getMainHandItem().isEmpty())
                store.click(player, InteractionHand.MAIN_HAND);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        Containers.dropContentsOnDestroy(state, newState, level, pos);
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    public Class<StorageBlockEntity> getBlockEntityClass() {
        return StorageBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StorageBlockEntity> getBlockEntityType() {
        return type.get();
    }
}
