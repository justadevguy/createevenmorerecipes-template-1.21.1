package com.more_recipes.even_more_recipes.lubrication.central;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** What a Display Link on a Central Lubricator shows: the oil left, the Spent Oil and the machines oiled. */
public class CentralLubricatorDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.central_lubricator.display.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof CentralLubricatorBlockEntity lubricator))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "oil",
            FluidFormatter.asString(lubricator.lubricantTank().getFluidAmount(), false)));
        lines.add(Component.translatable(KEY + "spent",
            FluidFormatter.asString(lubricator.spentTank().getFluidAmount(), false)));
        lines.add(Component.translatable(KEY + "machines", lubricator.machinesOiled()));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
