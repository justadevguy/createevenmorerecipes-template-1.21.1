package com.more_recipes.even_more_recipes.maintenance.service;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What a Display Link on a Service Bay shows: machines serviced and each tank's level. */
public class ServiceBayDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.maintenance.service_bay.display.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ServiceBayBlockEntity bay))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "serviced", bay.serviced()));
        lines.add(Component.translatable(KEY + "lube", mb(bay.lubeTank())));
        lines.add(Component.translatable(KEY + "cool", mb(bay.coolTank())));
        lines.add(Component.translatable(KEY + "cut", mb(bay.cutTank())));
        lines.add(Component.translatable(KEY + "spent", mb(bay.spentTank())));
        if (!bay.returnTank().isEmpty())
            lines.add(Component.translatable(KEY + "return", mb(bay.returnTank())));
        return lines;
    }

    private static String mb(FluidTank tank) {
        return tank.getFluidAmount() + " / " + tank.getCapacity() + " mB";
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
