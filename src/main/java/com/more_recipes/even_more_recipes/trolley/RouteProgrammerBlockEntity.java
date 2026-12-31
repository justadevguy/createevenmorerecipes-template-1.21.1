package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Route Programmer: a station in the middle of a line against an inventory holding a Route Card (never used up). In
 * the Load state it writes that route onto passing trolleys that carry another one; in the Unload state it removes routes.
 */
public class RouteProgrammerBlockEntity extends LoadingStationBlockEntity {

    public RouteProgrammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected boolean passThrough() {
        return true;
    }

    @Override
    protected boolean cargoConditions() {
        return false;
    }

    /** The route of the first Route Card with one in the inventory, or null. */
    private RouteData card() {
        IItemHandler inventory = inventory();
        if (inventory == null)
            return null;
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (stack.getItem() instanceof RouteCardItem) {
                RouteData data = Routes.of(stack);
                if (data != null && !data.isEmpty())
                    return data;
            }
        }
        return null;
    }

    private boolean needsWork(ItemStack trolley) {
        RouteData now = Routes.of(trolley);
        if (mode() == StationMode.UNLOAD)
            return now != null;
        RouteData card = card();
        return card != null && (now == null || now.loop() != card.loop() || !now.stops().equals(card.stops()));
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem) || holdsTrolley() || isReserved())
            return 0;
        // A trolley headed elsewhere is still taken when its route has to change.
        return needsWork(stack) || routeCheck(stack) > 0 ? 1 : 0;
    }

    @Override
    protected void work() {
        if (needsWork(held)) {
            if (mode() == StationMode.UNLOAD)
                held.remove(Trolleys.ROUTE.get());
            else
                held.set(Trolleys.ROUTE.get(), card().restarted());
            moved++;
            notifyChange();
        }
        dispatch();
    }
}
