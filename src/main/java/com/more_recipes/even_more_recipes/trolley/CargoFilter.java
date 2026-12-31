package com.more_recipes.even_more_recipes.trolley;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.logistics.filter.FilterItemStack;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * What a Cargo Filter upgrade lets into a trolley: any Create filter (list, attribute, package) or a plain item. An
 * immutable data component value ({@link Trolleys#FILTER}); the filter is parsed once and shared by every copy of the stack.
 */
public final class CargoFilter {

    public static final Codec<CargoFilter> CODEC = ItemStack.SINGLE_ITEM_CODEC.xmap(CargoFilter::new, filter -> filter.stack);
    public static final StreamCodec<RegistryFriendlyByteBuf, CargoFilter> STREAM_CODEC =
        ItemStack.STREAM_CODEC.map(CargoFilter::new, filter -> filter.stack);

    private final ItemStack stack;
    private FilterItemStack parsed;

    public CargoFilter(ItemStack stack) {
        this.stack = stack.copyWithCount(1);
    }

    public boolean test(Level level, ItemStack cargo) {
        FilterItemStack filter = parsed;
        if (filter == null)
            parsed = filter = FilterItemStack.of(stack.copy());
        return filter.test(level, cargo);
    }

    public Component name() {
        return stack.getHoverName();
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof CargoFilter filter && ItemStack.isSameItemSameComponents(stack, filter.stack);
    }

    @Override
    public int hashCode() {
        return ItemStack.hashItemAndComponents(stack);
    }
}
