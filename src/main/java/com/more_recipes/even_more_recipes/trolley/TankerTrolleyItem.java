package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.templates.FluidHandlerItemStack;

/**
 * A Tanker Trolley: a trolley with no item slots that carries one fluid in the data component {@link Trolleys#TANK}
 * ({@link SimpleFluidContent}), up to {@link TankerKind#capacity} mB. The tube engine does not know the difference: the
 * flight's stack is the trolley. The item exposes the standard fluid-handler item capability (Create's spouts, drains and
 * pipes can fill and empty it), which applies the {@link TankerKind} container rules.
 */
public class TankerTrolleyItem extends TrolleyItem {

    private final TankerKind tanker;

    public TankerTrolleyItem(Properties properties, TankerKind tanker, RailTier minTier) {
        super(properties, 0, minTier, 1.0f, Kind.GENERAL);
        this.tanker = tanker;
    }

    public TankerKind tanker() {
        return tanker;
    }

    public static boolean is(ItemStack stack) {
        return stack.getItem() instanceof TankerTrolleyItem;
    }

    /** The fluid carried (empty when none). */
    public static FluidStack fluid(ItemStack trolley) {
        return trolley.getOrDefault(Trolleys.TANK, SimpleFluidContent.EMPTY).copy();
    }

    public static int amount(ItemStack trolley) {
        return trolley.getOrDefault(Trolleys.TANK, SimpleFluidContent.EMPTY).getAmount();
    }

    public static int capacity(ItemStack trolley) {
        return trolley.getItem() instanceof TankerTrolleyItem item ? item.tanker.capacity : 0;
    }

    /** Whether the tank could ever take (some of) {@code fluid}: the container rules, and the same fluid as what is inside. */
    public static boolean canTake(ItemStack trolley, FluidStack fluid) {
        if (!(trolley.getItem() instanceof TankerTrolleyItem item) || fluid.isEmpty() || !item.tanker.allows(fluid))
            return false;
        FluidStack inside = fluid(trolley);
        return inside.isEmpty() || FluidStack.isSameFluidSameComponents(inside, fluid);
    }

    /** Puts fluid into the tank; returns the amount that went in. With {@code simulate} nothing changes. */
    public static int fill(ItemStack trolley, FluidStack fluid, boolean simulate) {
        return new Handler(trolley, (TankerTrolleyItem) trolley.getItem()).fill(fluid, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
    }

    /** Takes up to {@code max} mB of the carried fluid out. */
    public static FluidStack drain(ItemStack trolley, int max, boolean simulate) {
        if (!(trolley.getItem() instanceof TankerTrolleyItem item))
            return FluidStack.EMPTY;
        return new Handler(trolley, item).drain(max, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE);
    }

    /** The item's fluid-handler capability: the standard stack handler, restricted by the container rules. */
    public static FluidHandlerItemStack handler(ItemStack stack) {
        return new Handler(stack, (TankerTrolleyItem) stack.getItem());
    }

    private static final class Handler extends FluidHandlerItemStack {
        private final TankerKind kind;

        Handler(ItemStack container, TankerTrolleyItem item) {
            super(Trolleys.TANK, container, item.tanker.capacity);
            this.kind = item.tanker;
        }

        @Override
        public boolean canFillFluidType(FluidStack fluid) {
            return kind.allows(fluid);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack fluid) {
            return kind.allows(fluid);
        }
    }

    @Override
    protected void appendCapacity(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.translatable("createevenmorerecipes.trolley.tanker.capacity", tanker.capacity / 1000)
            .withStyle(ChatFormatting.GRAY));
        FluidStack inside = fluid(stack);
        tooltip.add(inside.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.tanker.empty").withStyle(ChatFormatting.DARK_GRAY)
            : Component.translatable("createevenmorerecipes.trolley.tanker.holds", inside.getAmount(), inside.getHoverName())
                .withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.translatable("createevenmorerecipes.trolley.tanker.rules." + tanker.id()).withStyle(ChatFormatting.DARK_GRAY));
    }
}
