package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Route Card logic on a trolley stack ({@link Trolleys#ROUTE}). The shared tube engine is not touched: every terminal of
 * the trolley line asks {@link #check} in its {@code acceptedCount}, so a routed trolley is accepted only by the part
 * that is its next stop, and the planner (nearest accepting terminal) finds it wherever it is.
 */
public final class Routes {

    private Routes() {}

    public static RouteData of(ItemStack stack) {
        return stack.get(Trolleys.ROUTE.get());
    }

    public static boolean routed(ItemStack trolley) {
        RouteData data = of(trolley);
        return data != null && !data.isEmpty();
    }

    /** 0 = the trolley has no route, 1 = {@code pos} is its next stop, -1 = its next stop is somewhere else. */
    public static int check(ItemStack trolley, BlockPos pos) {
        RouteData data = of(trolley);
        if (data == null || data.isEmpty())
            return 0;
        return data.next().pos().equals(pos) ? 1 : -1;
    }

    /**
     * Called when a trolley arrives at {@code pos}: when this was its next stop, the route moves on (and ends after the last
     * stop unless it loops). Returns that stop (its condition is the station's to enforce), else null.
     */
    public static RouteData.Stop arrived(ItemStack trolley, BlockPos pos) {
        RouteData data = of(trolley);
        if (data == null || data.isEmpty() || !data.next().pos().equals(pos))
            return null;
        RouteData.Stop reached = data.next();
        set(trolley, data.advanced());
        return reached;
    }

    /** Sets (or, with null / an empty route, removes) the route of a trolley. */
    public static void set(ItemStack trolley, RouteData data) {
        if (data == null || data.isEmpty())
            trolley.remove(Trolleys.ROUTE.get());
        else
            trolley.set(Trolleys.ROUTE.get(), data);
    }

    /**
     * Before a trolley is planned from the part at {@code self}: skips next stops that are this part itself or that no
     * longer exist (a loaded position that is not a rail part ending a route), so a removed station never jams a route.
     */
    public static void skipStale(Level level, ItemStack trolley, BlockPos self) {
        RouteData data = of(trolley);
        if (data == null || data.isEmpty())
            return;
        for (int i = 0; i <= data.stops().size(); i++) {
            RouteData.Stop next = data.next();
            if (next == null)
                break;
            if (!next.pos().equals(self) && (!level.isLoaded(next.pos()) || isStop(level.getBlockEntity(next.pos()))))
                return;
            data = data.advanced();
            if (data == null) {
                set(trolley, null);
                return;
            }
            set(trolley, data);
        }
        set(trolley, null); // every stop is stale
    }

    public static boolean isStop(BlockEntity be) {
        return be instanceof RailPartBlockEntity part && part.isStop();
    }

    /** The stop entry for a rail part: its block name and, for an Addressed Station, its address. */
    public static RouteData.Stop stopOf(RailPartBlockEntity part) {
        String label = part instanceof AddressedStationBlockEntity addressed ? addressed.address() : "";
        return new RouteData.Stop(part.getBlockPos(), part.getBlockState().getBlock().getDescriptionId(), label);
    }
}
