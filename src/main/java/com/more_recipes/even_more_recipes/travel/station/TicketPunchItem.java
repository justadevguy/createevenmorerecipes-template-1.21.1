package com.more_recipes.even_more_recipes.travel.station;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Stamps the Tickets or Season Pass held in the other hand. A punch renamed on an anvil stamps that name as the line, and
 * sets the same line on a Turnstile it clicks.
 */
public class TicketPunchItem extends Item {

    public TicketPunchItem(Properties properties) {
        super(properties);
    }

    /** The punch's anvil name, or "" when it has none. */
    static String line(ItemStack punch) {
        Component name = punch.get(DataComponents.CUSTOM_NAME);
        return name == null ? "" : name.getString();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack punch = player.getItemInHand(hand);
        InteractionHand other = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        ItemStack held = player.getItemInHand(other);
        boolean ticket = held.is(Stations.TICKET.get());
        if (!ticket && !(held.getItem() instanceof PassItem)) {
            if (!level.isClientSide)
                player.displayClientMessage(Component.translatable(Stations.TEXT + "nothing_to_punch")
                    .withStyle(ChatFormatting.GOLD), true);
            return InteractionResultHolder.pass(punch);
        }
        if (!level.isClientSide) {
            ItemStack punched = ticket ? new ItemStack(Stations.PUNCHED_TICKET.get(), held.getCount()) : held;
            PassItem.punch(punched, line(punch));
            if (ticket)
                player.setItemInHand(other, punched);
            level.playSound(null, player.blockPosition(), SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.PLAYERS, 1.0f, 1.6f);
        }
        return InteractionResultHolder.sidedSuccess(punch, level.isClientSide);
    }
}
