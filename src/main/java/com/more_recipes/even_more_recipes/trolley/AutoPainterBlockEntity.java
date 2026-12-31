package com.more_recipes.even_more_recipes.trolley;

import java.util.List;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;

/**
 * The Auto Painter: a station in the middle of a line against an inventory of dyes. In the Load state it paints a passing
 * trolley (the filter slot picks the dye, else the first dye found); in the Unload state it scrapes paint off.
 */
public class AutoPainterBlockEntity extends LoadingStationBlockEntity {

    private FilteringBehaviour filtering;

    public AutoPainterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform(
            (state, side) -> side == (state.getValue(LoadingStationBlock.FACING) == Direction.UP ? Direction.NORTH : Direction.UP)));
        behaviours.add(filtering);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    /** The slot of the dye that would repaint this trolley, or -1. */
    private int dyeSlot(ItemStack trolley, IItemHandler inventory) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.extractItem(slot, 1, true);
            if (stack.getItem() instanceof DyeItem dye && (filtering.getFilter().isEmpty() || filtering.test(stack))) {
                DyeColor now = TrolleyPaint.dyeOf(trolley);
                return now == dye.getDyeColor() ? -1 : slot;
            }
        }
        return -1;
    }

    private boolean needsWork(ItemStack trolley) {
        if (mode() == StationMode.UNLOAD)
            return TrolleyPaint.dyeOf(trolley) != null;
        IItemHandler inventory = inventory();
        return inventory != null && dyeSlot(trolley, inventory) >= 0;
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || holdsTrolley() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        return route > 0 || needsWork(stack) ? 1 : 0;
    }

    @Override
    protected void work() {
        if (needsWork(held)) {
            if (mode() == StationMode.UNLOAD) {
                TrolleyPaint.clear(held);
                moved++;
                notifyChange();
            } else {
                IItemHandler inventory = inventory();
                ItemStack dye = inventory.extractItem(dyeSlot(held, inventory), 1, false);
                if (dye.getItem() instanceof DyeItem item) {
                    TrolleyPaint.paint(held, item.getDyeColor());
                    moved++;
                    notifyChange();
                }
            }
        }
        dispatch();
    }
}
