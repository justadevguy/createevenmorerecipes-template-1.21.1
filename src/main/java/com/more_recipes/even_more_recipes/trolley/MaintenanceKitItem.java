package com.more_recipes.even_more_recipes.trolley;

import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Removes a trolley's wear by hand: use the kit with the trolley in the other hand. The Service Bay uses the same kits. */
public class MaintenanceKitItem extends Item {

    public MaintenanceKitItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack kit = player.getItemInHand(hand);
        ItemStack trolley = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        if (!(trolley.getItem() instanceof TrolleyItem) || TrolleyCondition.of(trolley).wear() == 0)
            return InteractionResultHolder.pass(kit);
        if (!level.isClientSide) {
            TrolleyCondition.service(trolley);
            kit.consume(1, player);
            level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.4f, 1.6f);
            player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.serviced"), true);
        }
        return InteractionResultHolder.sidedSuccess(kit, level.isClientSide);
    }
}
