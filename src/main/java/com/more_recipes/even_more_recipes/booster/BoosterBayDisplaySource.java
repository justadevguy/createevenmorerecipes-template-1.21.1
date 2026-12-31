package com.more_recipes.even_more_recipes.booster;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What a Display Link on a Booster Bay shows: machines serviced, then each filled tank's fluid and level. */
public class BoosterBayDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.booster.booster_bay.display.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof BoosterBayBlockEntity bay))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "serviced", bay.serviced()));
        for (int i = 0; i < BoosterBayBlockEntity.TANKS; i++) {
            FluidTank tank = bay.boostTank(i);
            lines.add(tank.isEmpty() ? Component.translatable(KEY + "empty", i + 1)
                : Component.translatable(KEY + "tank", i + 1, tank.getFluid().getHoverName(),
                    tank.getFluidAmount() + " / " + tank.getCapacity()));
        }
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
