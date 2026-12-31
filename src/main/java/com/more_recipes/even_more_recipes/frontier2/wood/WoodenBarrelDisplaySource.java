package com.more_recipes.even_more_recipes.frontier2.wood;

import java.util.List;

import com.more_recipes.even_more_recipes.util.DisplayModes;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.fluids.FluidStack;

/** What a Display Link on a Wooden Barrel shows: fluid and amount, or just the fill percentage. */
public class WoodenBarrelDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.wooden_barrel.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof WoodenBarrelBlockEntity barrel))
            return EMPTY;
        FluidStack fluid = barrel.fluid();
        int percent = fluid.getAmount() * 100 / WoodenBarrelBlockEntity.CAPACITY;
        if (context.sourceConfig().getInt("Mode") == 1)
            return List.of(Component.translatable(KEY + "percent", percent));
        if (fluid.isEmpty())
            return List.of(Component.translatable(KEY + "empty"));
        return List.of(Component.translatable(KEY + "amount", fluid.getHoverName(), fluid.getAmount(),
            WoodenBarrelBlockEntity.CAPACITY));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "amount", "percent");
    }
}
