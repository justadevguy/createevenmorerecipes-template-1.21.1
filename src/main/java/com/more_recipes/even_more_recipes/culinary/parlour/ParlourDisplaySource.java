package com.more_recipes.even_more_recipes.culinary.parlour;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

/** A Display Link reads a Vending Machine's menu (food, stock, price) or how many sweets a Candy Jar or Display Case holds. */
public class ParlourDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.parlour.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (context.getSourceBlockEntity() instanceof ShelfBlockEntity shelf) {
            IItemHandler inv = shelf.handler();
            int items = 0;
            for (int i = 0; i < inv.getSlots(); i++)
                items += inv.getStackInSlot(i).getCount();
            return List.of(Component.translatable(KEY + "shelf", items));
        }
        if (!(context.getSourceBlockEntity() instanceof VendingMachineBlockEntity machine))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        for (int i = 0; i < VendingMachineBlockEntity.SELECTIONS; i++) {
            ItemStack product = machine.product(i);
            if (product.isEmpty())
                continue;
            ItemStack price = machine.price(i);
            int left = machine.stock().getStackInSlot(i).getCount();
            lines.add(price.isEmpty()
                ? Component.translatable(KEY + "unpriced", product.getHoverName(), left)
                : Component.translatable(KEY + "selection", product.getHoverName(), left, price.getCount(), price.getHoverName()));
        }
        return lines.isEmpty() ? EMPTY : lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
