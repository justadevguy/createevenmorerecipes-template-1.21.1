package com.more_recipes.even_more_recipes.culinary2.dining;

import com.more_recipes.even_more_recipes.culinary2.dining.client.DiningClient;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The Food Journal (Culinary II chat 5): a right click opens the list of every food you have eaten ({@link FoodJournal}). */
public class FoodJournalItem extends Item {

    public FoodJournalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide)
            DiningClient.openJournal();
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }
}
