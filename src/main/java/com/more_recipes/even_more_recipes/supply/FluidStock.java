package com.more_recipes.even_more_recipes.supply;

import java.util.function.Predicate;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;

import java.util.ArrayList;
import java.util.List;

/**
 * Fluid stand-ins: a {@link FluidStockItem} carrying a fluid, whose count in an {@link InventorySummary} is mB. It
 * keys like any other stack (item + components), so it sits beside items without mixing with them.
 */
public final class FluidStock {

    private FluidStock() {}

    public static ItemStack of(FluidStack fluid) {
        ItemStack stack = new ItemStack(SupplyChain.FLUID_STOCK.get());
        stack.set(SupplyChain.FLUID.get(), SimpleFluidContent.copyOf(fluid.copyWithAmount(1)));
        return stack;
    }

    public static boolean is(ItemStack stack) {
        return stack.getItem() instanceof FluidStockItem;
    }

    /** The fluid named by a stand-in or marker (amount 1), or empty. */
    public static FluidStack fluid(ItemStack stack) {
        SimpleFluidContent content = stack.get(SupplyChain.FLUID.get());
        return content == null ? FluidStack.EMPTY : content.copy();
    }

    /** Every fluid stand-in of the summary as a stack with its mB, the largest first. */
    public static List<FluidStack> totals(InventorySummary summary) {
        List<FluidStack> out = new ArrayList<>();
        for (BigItemStack entry : summary.getStacks()) {
            FluidStack fluid = is(entry.stack) ? fluid(entry.stack) : FluidStack.EMPTY;
            if (!fluid.isEmpty() && entry.count > 0)
                out.add(fluid.copyWithAmount(entry.count));
        }
        out.sort((a, b) -> Integer.compare(b.getAmount(), a.getAmount()));
        return out;
    }

    /** Create's {@code getTotalOfMatching} for item filters: an empty or deny filter would also match every fluid's mB. */
    public static int itemsMatching(InventorySummary summary, Predicate<ItemStack> filter) {
        return summary.getTotalOfMatching(stack -> !is(stack) && filter.test(stack));
    }

    /** "950 mB", "12 B", "12.5 B". */
    public static String format(long mb) {
        if (mb < 1000)
            return mb + " mB";
        long tenths = mb / 100;
        return (tenths % 10 == 0 ? Long.toString(tenths / 10) : (tenths / 10) + "." + (tenths % 10)) + " B";
    }
}
