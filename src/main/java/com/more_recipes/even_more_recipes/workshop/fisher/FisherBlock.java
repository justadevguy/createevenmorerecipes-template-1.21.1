package com.more_recipes.even_more_recipes.workshop.fisher;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Mechanical Fisher. It hangs above a pool, so its shaft comes in from the top or a side, never from below:
 * FACING is the direction away from the shaft (as with the Bellows), so FACING = DOWN means a shaft on top. Placing it
 * against a shaft (or a Create block with a shaft on that face) turns the input towards it, otherwise it takes the
 * shaft on top. A hand holding a bait puts it in the bait slot; an empty hand takes the catch (else the bait back).
 */
public class FisherBlock extends DirectionalKineticBlock implements IBE<FisherBlockEntity> {

    private final boolean compressed;

    public FisherBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = getPreferredFacing(context);
        // The shaft side: next to a powered shaft if there is one (never below), else on top.
        Direction shaft = preferred != null && preferred != Direction.DOWN ? preferred : Direction.UP;
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown() && preferred == null) {
            Direction look = context.getHorizontalDirection();
            shaft = look.getOpposite();
        }
        return defaultBlockState().setValue(FACING, shaft.getOpposite());
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING).getOpposite();
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty())
            return takeContents(level, pos, player);
        if (FisherLoot.baitFor(stack) == null)
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, fisher -> {
            ItemStack rest = fisher.itemHandler().insertItem(0, stack.copy(), false);
            if (!player.isCreative())
                player.setItemInHand(hand, rest);
            fisher.notifyUpdate();
        });
        return ItemInteractionResult.SUCCESS;
    }

    private ItemInteractionResult takeContents(Level level, BlockPos pos, Player player) {
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        withBlockEntityDo(level, pos, fisher -> {
            if (!takeAll(fisher.outputInv, player))
                takeAll(fisher.baitInv, player);
            fisher.notifyUpdate();
        });
        return ItemInteractionResult.SUCCESS;
    }

    private static boolean takeAll(ItemStackHandler inv, Player player) {
        boolean any = false;
        for (int slot = 0; slot < inv.getSlots(); slot++) {
            ItemStack inSlot = inv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            any = true;
            player.getInventory().placeItemBackInInventory(inSlot.copy());
            inv.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return any;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    public Class<FisherBlockEntity> getBlockEntityClass() {
        return FisherBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FisherBlockEntity> getBlockEntityType() {
        return compressed ? Fishers.COMPRESSED_FISHER.type().get() : Fishers.FISHER.type().get();
    }
}
