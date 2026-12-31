package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * A Priority Tag: use in the air steps its level (High, Urgent, Critical). Click a Demand Station with it to give the
 * station that priority (the same level again clears it; the tag stays in the hand), or put it on a trolley at an anvil
 * ({@link TrolleyUpgradeEvents}, the tag is used up).
 */
public class PriorityTagItem extends Item {

    /** The highest level. */
    public static final int MAX = 3;

    public PriorityTagItem(Properties properties) {
        super(properties);
    }

    /** The level of this tag (1 to {@value #MAX}). */
    public static int levelOf(ItemStack tag) {
        return tag.getOrDefault(Trolleys.PRIORITY.get(), 1);
    }

    /** "Priority: High" and so on; level 0 = normal. */
    public static Component describe(int level) {
        return Component.translatable("createevenmorerecipes.trolley.priority." + level).withStyle(ChatFormatting.GOLD);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide)
            return InteractionResultHolder.success(stack);
        ItemStack target = stack.getCount() > 1 ? stack.split(1) : stack;
        int next = levelOf(target) % MAX + 1;
        target.set(Trolleys.PRIORITY.get(), next);
        player.displayClientMessage(describe(next), true);
        if (target != stack && !player.getInventory().add(target))
            player.drop(target, false);
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(describe(levelOf(stack)));
    }
}
