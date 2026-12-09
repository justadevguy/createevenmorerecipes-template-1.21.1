package com.more_recipes.even_more_recipes.fluids.reactor;

import com.simibubi.create.content.kinetics.base.KineticBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Chemical Reactor: powered by a shaft from the top, because the burner that heats it sits below. A click with a
 * catalyst or an ingredient puts it in its slot; an empty-handed click takes the output buffer (or, when it is empty,
 * the catalyst and the inputs).
 */
public class ReactorBlock extends KineticBlock implements IBE<ReactorBlockEntity> {

    private final boolean compressed;

    public ReactorBlock(Properties properties, boolean compressed) {
        super(properties);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == Direction.UP;
    }

    @Override
    public Axis getRotationAxis(BlockState state) {
        return Axis.Y;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                                              InteractionHand hand, BlockHitResult hitResult) {
        if (stack.isEmpty()) {
            if (level.isClientSide)
                return ItemInteractionResult.SUCCESS;
            withBlockEntityDo(level, pos, reactor -> {
                if (!takeAll(reactor.outputInv, player)) {
                    takeAll(reactor.catalystInv, player);
                    takeAll(reactor.inputInv, player);
                }
                reactor.notifyUpdate();
            });
            return ItemInteractionResult.SUCCESS;
        }
        ReactorBlockEntity reactor = getBlockEntity(level, pos);
        if (reactor == null || !reactor.acceptsByHand(stack))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (level.isClientSide)
            return ItemInteractionResult.SUCCESS;
        ItemStack remainder = reactor.insertByHand(stack.copy());
        if (remainder.getCount() != stack.getCount() && !player.getAbilities().instabuild)
            player.setItemInHand(hand, remainder);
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

    /** The burner below may have changed its heat: look again on the next tick. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide)
            withBlockEntityDo(level, pos, ReactorBlockEntity::requestHeatScan);
    }

    @Override
    public Class<ReactorBlockEntity> getBlockEntityClass() {
        return ReactorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ReactorBlockEntity> getBlockEntityType() {
        return compressed ? Reactors.COMPRESSED_REACTOR_BE.get() : Reactors.REACTOR_BE.get();
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }
}
