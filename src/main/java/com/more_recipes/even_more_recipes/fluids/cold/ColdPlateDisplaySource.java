package com.more_recipes.even_more_recipes.fluids.cold;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** What a Display Link on a Cold Plate shows: its status, the cold it gives and both tanks. */
public class ColdPlateDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.cold_plate.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof ColdPlateBlockEntity plate))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "status." + plate.status().name().toLowerCase()));
        lines.add(Component.translatable(KEY + "cold", Component.translatable(
            "createevenmorerecipes.cold." + plate.getBlockState().getValue(ColdPlateBlock.COLD).key())));
        lines.add(tank("input", plate.input));
        lines.add(tank("output", plate.output));
        return lines;
    }

    private static MutableComponent tank(String key, FluidTank tank) {
        MutableComponent line = Component.translatable(KEY + key).append(" ");
        return tank.isEmpty() ? line.append(Component.translatable(KEY + "empty"))
            : line.append(tank.getFluid().getHoverName()).append(" " + FluidFormatter.asString(tank.getFluidAmount(), false));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
