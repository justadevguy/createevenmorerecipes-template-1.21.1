package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Used on a loading station, toggles whether its trolleys come back when emptied. The stamp is not used up. */
public class ReturnStampItem extends Item {

    public ReturnStampItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!(level.getBlockEntity(context.getClickedPos()) instanceof LoadingStationBlockEntity station))
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            boolean on = station.toggleReturns();
            if (player != null)
                player.displayClientMessage(Component.translatable("createevenmorerecipes.trolley.return." + (on ? "on" : "off")), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("createevenmorerecipes.trolley.return.help").withStyle(ChatFormatting.GRAY));
    }
}
