package com.more_recipes.even_more_recipes.workshop.soil;

import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class WormBinBlock extends Block implements IBE<WormBinBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 14, 16);

    public WormBinBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        WormBinBlockEntity bin = getBlockEntity(level, pos);
        if (bin == null || stack.isEmpty())
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            ItemStack rest = ItemHandlerHelper.insertItemStacked(bin.inventory, stack.copy(), false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
        }
        return ItemInteractionResult.SUCCESS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        WormBinBlockEntity bin = getBlockEntity(level, pos);
        if (bin == null)
            return InteractionResult.PASS;
        if (!level.isClientSide)
            bin.takeInto(player);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        WormBinBlockEntity bin = getBlockEntity(level, pos);
        return bin == null ? 0 : ItemHandlerHelper.calcRedstoneFromInventory(bin.inventory);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<WormBinBlockEntity> getBlockEntityClass() {
        return WormBinBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WormBinBlockEntity> getBlockEntityType() {
        return SoilLife.WORM_BIN.type();
    }
}
