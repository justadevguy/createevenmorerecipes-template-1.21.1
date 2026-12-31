package com.more_recipes.even_more_recipes.culinary.parlour;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * The Dessert Display Case (eight desserts, one per slot) and the Candy Jar (four stacks of one sweet): right click puts in, an
 * empty hand takes out. The Sundae Counter extends it with its own order of parts.
 */
public class ShelfBlock extends Block implements EntityBlock, ShelfKind {

    /** What a shelf takes: decided per block. */
    public interface Filter {
        boolean test(IItemHandler inv, ItemStack stack);
    }

    private final int slots;
    private final int slotLimit;
    private final Filter filter;
    private final VoxelShape shape;

    public ShelfBlock(Properties properties, int slots, int slotLimit, VoxelShape shape, Filter filter) {
        super(properties);
        this.slots = slots;
        this.slotLimit = slotLimit;
        this.filter = filter;
        this.shape = shape;
    }

    @Override
    public int slots() {
        return slots;
    }

    @Override
    public int slotLimit() {
        return slotLimit;
    }

    @Override
    public boolean accepts(IItemHandler inv, int slot, ItemStack stack) {
        return filter.test(inv, stack);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shape;
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShelfBlockEntity(pos, state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity be) || !filter.test(be.handler(), stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide) {
            int offered = Math.min(stack.getCount(), slotLimit);
            ItemStack left = ItemHandlerHelper.insertItemStacked(be.handler(), stack.copyWithCount(offered), false);
            if (!player.getAbilities().instabuild)
                stack.shrink(offered - left.getCount());
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    /** An empty hand takes the last item (a whole stack while sneaking). */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide)
            return InteractionResult.SUCCESS;
        if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity be))
            return InteractionResult.PASS;
        takeLast(be, player, player.isSecondaryUseActive() ? 64 : 1);
        return InteractionResult.CONSUME;
    }

    protected static void takeLast(ShelfBlockEntity be, Player player, int amount) {
        IItemHandler inv = be.handler();
        for (int slot = inv.getSlots() - 1; slot >= 0; slot--) {
            ItemStack out = inv.extractItem(slot, amount, false);
            if (!out.isEmpty()) {
                ItemHandlerHelper.giveItemToPlayer(player, out);
                return;
            }
        }
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        if (!(level.getBlockEntity(pos) instanceof ShelfBlockEntity be))
            return 0;
        IItemHandler inv = be.handler();
        int filled = 0;
        for (int i = 0; i < inv.getSlots(); i++)
            if (!inv.getStackInSlot(i).isEmpty())
                filled++;
        return (filled * 15 + inv.getSlots() - 1) / inv.getSlots();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ShelfBlockEntity be) {
            IItemHandler inv = be.handler();
            for (int i = 0; i < inv.getSlots(); i++)
                Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, inv.getStackInSlot(i));
            level.updateNeighbourForOutputSignal(pos, this);
        }
        super.onRemove(state, level, pos, newState, moving);
    }
}
