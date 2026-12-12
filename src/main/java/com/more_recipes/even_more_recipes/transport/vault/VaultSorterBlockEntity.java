package com.more_recipes.even_more_recipes.transport.vault;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

public class VaultSorterBlockEntity extends SmartBlockEntity {

    /** Ticks between transfers and items per transfer (so 40 items a second). */
    public static final int PERIOD = 8;
    public static final int AMOUNT = 16;

    private FilteringBehaviour filtering;
    private int cooldown;

    public VaultSorterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> {
            if (!state.hasProperty(VaultSorterBlock.FACING))
                return false;
            Direction facing = state.getValue(VaultSorterBlock.FACING);
            return side == (facing.getAxis() == Direction.Axis.Y ? Direction.NORTH : Direction.UP);
        }));
        behaviours.add(filtering);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --cooldown > 0)
            return;
        cooldown = PERIOD;
        BlockState state = getBlockState();
        if (state.getValue(VaultSorterBlock.POWERED))
            return;
        Direction out = state.getValue(VaultSorterBlock.FACING);
        IItemHandler from = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(out.getOpposite()), out);
        IItemHandler to = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(out), out.getOpposite());
        if (from == null || to == null)
            return;
        int left = AMOUNT;
        for (int slot = 0; slot < from.getSlots() && left > 0; slot++) {
            ItemStack seen = from.getStackInSlot(slot);
            if (seen.isEmpty() || !(filtering.getFilter().isEmpty() || filtering.test(seen)))
                continue;
            ItemStack taken = from.extractItem(slot, left, true);
            if (taken.isEmpty())
                continue;
            ItemStack rest = ItemHandlerHelper.insertItem(to, taken.copy(), true);
            int moved = taken.getCount() - rest.getCount();
            if (moved <= 0)
                continue;
            ItemStack real = from.extractItem(slot, moved, false);
            ItemStack leftover = ItemHandlerHelper.insertItem(to, real, false);
            if (!leftover.isEmpty())
                ItemHandlerHelper.insertItem(from, leftover, false);
            left -= moved;
        }
    }
}
