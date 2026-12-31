package com.more_recipes.even_more_recipes.fluids.tar;

import java.util.function.Supplier;

import com.simibubi.create.content.equipment.wrench.IWrenchable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.fluids.FluidUtil;

/** Right-click: a Creosote bucket fills it, logs or planks load it, an empty hand takes the product out. */
public class TreatingCylinderBlock extends Block implements EntityBlock, IWrenchable {

    private final Supplier<BlockEntityType<TreatingCylinderBlockEntity>> type;
    private final boolean compressed;

    public TreatingCylinderBlock(Properties properties, Supplier<BlockEntityType<TreatingCylinderBlockEntity>> type,
                                 boolean compressed) {
        super(properties);
        this.type = type;
        this.compressed = compressed;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TreatingCylinderBlockEntity(type.get(), pos, state, compressed);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return level.isClientSide || blockEntityType != type.get() ? null
            : (l, p, s, be) -> ((TreatingCylinderBlockEntity) be).serverTick();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (FluidUtil.interactWithFluidHandler(player, hand, level, pos, hit.getDirection()))
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        if (!TreatingCylinderBlockEntity.takes(stack) || !(level.getBlockEntity(pos) instanceof TreatingCylinderBlockEntity be))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide)
            player.setItemInHand(hand, be.insert(stack.copy()));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof TreatingCylinderBlockEntity be))
            return InteractionResult.PASS;
        if (!level.isClientSide)
            player.getInventory().placeItemBackInInventory(be.takeOut());
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof TreatingCylinderBlockEntity be)
            for (ItemStack stack : be.contents())
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        super.onRemove(state, level, pos, newState, moved);
    }
}
