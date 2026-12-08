package com.more_recipes.even_more_recipes.network.dispatch;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** One stock goal of a Dispatch Core: keep {@code target} of the item in the network (an empty stack is an unused slot). */
public record DispatchGoal(ItemStack stack, int target) {

    public static final int MAX_GOALS = 18;
    public static final int MAX_TARGET = 999_999;
    public static final int DEFAULT_TARGET = 64;
    public static final DispatchGoal EMPTY = new DispatchGoal(ItemStack.EMPTY, 0);

    public static final StreamCodec<RegistryFriendlyByteBuf, DispatchGoal> STREAM_CODEC = StreamCodec.composite(
        ItemStack.OPTIONAL_STREAM_CODEC, DispatchGoal::stack,
        ByteBufCodecs.VAR_INT, DispatchGoal::target,
        DispatchGoal::new);

    public DispatchGoal {
        stack = stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1);
        target = Math.max(0, Math.min(MAX_TARGET, target));
    }

    public boolean isEmpty() {
        return stack.isEmpty();
    }
}
