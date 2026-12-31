package com.more_recipes.even_more_recipes.logistics2.fluid;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.canister.Canisters;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

/**
 * Canisters as the fluid carrier of the package network (Create's packages hold items only). A filled canister is an
 * ordinary item stack whose {@code fluid_content} component names the fluid, so stock summaries, Stock Tickers and
 * gauges list "Steel Canister (Lava)" like any other item. These helpers keep the stacks uniform (an empty canister has
 * no component at all) and add up the fluid a network holds in canisters.
 */
public final class CanisterStock {

    private CanisterStock() {}

    public static boolean isCanister(ItemStack stack) {
        return stack.getItem() instanceof CanisterItem;
    }

    public static boolean isEmptyCanister(ItemStack stack) {
        return isCanister(stack) && CanisterItem.contents(stack).isEmpty();
    }

    public static boolean isFilledCanister(ItemStack stack) {
        return isCanister(stack) && !CanisterItem.contents(stack).isEmpty();
    }

    public static int capacity(ItemStack stack) {
        return stack.getItem() instanceof CanisterItem canister ? canister.capacity : 0;
    }

    /** One canister with its fluid removed: the form every empty is kept and advertised in. */
    public static ItemStack emptied(ItemStack stack) {
        ItemStack empty = stack.copyWithCount(1);
        empty.remove(Canisters.FLUID_CONTENT.get());
        return empty;
    }

    /** The empty canister filled to the brim with {@code fluid} (its amount is ignored). */
    public static ItemStack filled(ItemStack empty, FluidStack fluid) {
        ItemStack full = emptied(empty);
        full.set(Canisters.FLUID_CONTENT.get(), SimpleFluidContent.copyOf(fluid.copyWithAmount(capacity(empty))));
        return full;
    }

    /** mB of {@code fluid} (same fluid and components) held in canisters in the summary. */
    public static long amountOf(InventorySummary summary, FluidStack fluid) {
        long total = 0;
        if (fluid.isEmpty())
            return 0;
        for (BigItemStack entry : summary.getStacks()) {
            FluidStack inside = isCanister(entry.stack) ? CanisterItem.contents(entry.stack) : FluidStack.EMPTY;
            if (!inside.isEmpty() && FluidStack.isSameFluidSameComponents(inside, fluid))
                total += (long) inside.getAmount() * entry.count;
            else if (FluidStock.is(entry.stack) && FluidStack.isSameFluidSameComponents(FluidStock.fluid(entry.stack), fluid))
                total += entry.count;
        }
        return total;
    }

    /** As {@link #amountOf}, canisters only: what can be ordered as canister items. */
    public static long inCanisters(InventorySummary summary, FluidStack fluid) {
        return amountOf(summary, fluid) - summary.getCountOf(FluidStock.of(fluid));
    }

    /** Every fluid in canisters in the summary with its total in mB, the largest first. */
    public static List<FluidStack> fluids(InventorySummary summary) {
        List<FluidStack> totals = new ArrayList<>();
        List<long[]> amounts = new ArrayList<>();
        for (BigItemStack entry : summary.getStacks()) {
            boolean standIn = FluidStock.is(entry.stack);
            FluidStack inside = standIn ? FluidStock.fluid(entry.stack)
                : isCanister(entry.stack) ? CanisterItem.contents(entry.stack) : FluidStack.EMPTY;
            if (inside.isEmpty())
                continue;
            long add = (long) (standIn ? 1 : inside.getAmount()) * entry.count;
            int found = -1;
            for (int i = 0; i < totals.size() && found < 0; i++)
                if (FluidStack.isSameFluidSameComponents(totals.get(i), inside))
                    found = i;
            if (found < 0) {
                totals.add(inside.copyWithAmount(1));
                amounts.add(new long[] {add});
            } else
                amounts.get(found)[0] += add;
        }
        List<FluidStack> out = new ArrayList<>();
        for (int i = 0; i < totals.size(); i++)
            out.add(totals.get(i).copyWithAmount((int) Math.min(Integer.MAX_VALUE, amounts.get(i)[0])));
        out.sort((a, b) -> Integer.compare(b.getAmount(), a.getAmount()));
        return out;
    }

    /** Whole buckets, rounded down. */
    public static int buckets(long mb) {
        return (int) Math.min(Integer.MAX_VALUE, mb / Canisters.BUCKET);
    }
}
