package com.more_recipes.even_more_recipes.millworks.storage;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/** What a Display Link on a Pallet Rack shows: one line per slot ("32x Iron Ingot" or "Empty"). */
public class RackDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof PalletRackBlockEntity be))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        for (int i = 0; i < MillStorage.RACK_SLOTS; i++) {
            ItemStack stack = be.handler().getStackInSlot(i);
            lines.add(stack.isEmpty() ? Component.translatable("createevenmorerecipes.display_source.pallet_rack.empty")
                : Component.literal(stack.getCount() + "x ").append(stack.getHoverName()));
        }
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
