package com.more_recipes.even_more_recipes.trades.crafts;

import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The Pocket Watch: right-click for the day and the time of day in the action bar (1 second cooldown). */
public class PocketWatchItem extends Item {

    public PocketWatchItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide) {
            long time = level.getDayTime();
            int ticks = (int) (time % 24000L);
            int hour = (ticks / 1000 + 6) % 24;
            int minute = (ticks % 1000) * 60 / 1000;
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trades.pocket_watch", time / 24000L + 1,
                String.format("%02d:%02d", hour, minute)), true);
            player.getCooldowns().addCooldown(this, 20);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
