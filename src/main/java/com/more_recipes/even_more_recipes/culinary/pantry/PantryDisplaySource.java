package com.more_recipes.even_more_recipes.culinary.pantry;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** What a Display Link on a Pantry Cabinet shows: how many of its slots are used and how many items it holds. */
public class PantryDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof PantryCabinetBlockEntity pantry))
            return EMPTY;
        IItemHandler inv = pantry.handler();
        int used = 0, items = 0;
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                used++;
                items += stack.getCount();
            }
        }
        return List.of(Component.translatable("createevenmorerecipes.display_source.pantry.fill", used, inv.getSlots(), items));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
