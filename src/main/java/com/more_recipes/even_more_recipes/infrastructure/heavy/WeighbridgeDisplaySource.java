package com.more_recipes.even_more_recipes.infrastructure.heavy;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Weighbridge shows: the total weight (even above 15, where the comparator stops). */
public class WeighbridgeDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof WeighbridgeBlockEntity be))
            return EMPTY;
        return List.of(Component.translatable("createevenmorerecipes.display_source.weighbridge.weight", be.weight()));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
