package com.more_recipes.even_more_recipes.travel.station;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

/** A punched ticket or a Season Pass: the line a Ticket Punch stamped on it is kept in the custom data. */
public class PassItem extends Item {

    private static final String LINE = "PassLine";

    public PassItem(Properties properties) {
        super(properties);
    }

    /** The stamped line ("" for an unnamed punch), or null when the stack was never punched. */
    public static String line(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(LINE) ? tag.getString(LINE) : null;
    }

    static void punch(ItemStack stack, String line) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(LINE, line));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        String line = line(stack);
        tooltip.add((line == null ? Component.translatable(Stations.TEXT + "unpunched")
            : line.isEmpty() ? Component.translatable(Stations.TEXT + "any_line")
            : Component.translatable(Stations.TEXT + "line", line)).withStyle(ChatFormatting.GRAY));
    }
}
