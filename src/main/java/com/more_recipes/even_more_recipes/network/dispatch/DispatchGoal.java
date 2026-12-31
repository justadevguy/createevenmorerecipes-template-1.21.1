package com.more_recipes.even_more_recipes.network.dispatch;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterStock;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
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

    /**
     * A filled Canister as the goal means a fluid: its target is in buckets of that fluid, counted over every canister
     * of the network (any size). Nothing makes canisters, so such a goal only reports (Satisfied or Low).
     */
    public boolean isFluid() {
        return CanisterStock.isFilledCanister(stack);
    }

    /** "Lava (buckets)" for a fluid goal, else the item's name. */
    public MutableComponent label() {
        if (isFluid())
            return Component.translatable("createevenmorerecipes.dispatch_core.fluid_goal", CanisterItem.contents(stack).getHoverName());
        return stack.getHoverName().copy();
    }
}
