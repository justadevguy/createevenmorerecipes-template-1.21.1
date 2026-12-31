package com.more_recipes.even_more_recipes.postal.shop;

import java.util.ArrayList;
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

/** What a Display Link on a Till shows: the sales since it was placed, the payments it took (of the last kind of item) and the paper left. */
public class TillDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.till.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof TillBlockEntity till))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        int mode = context.sourceConfig().getInt("Mode");
        if (mode != 2)
            lines.add(Component.translatable(KEY + "sales", till.sales()));
        if (mode != 1) {
            MutableComponent taken = Component.translatable(KEY + "taken").append(" ").append(Long.toString(till.taken()));
            if (!till.takenItem().isEmpty())
                taken.append(" ").append(till.takenItem().getHoverName());
            lines.add(taken);
        }
        if (mode == 0)
            lines.add(Component.translatable(KEY + "paper", till.paper()));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "all", "sales", "money");
    }
}
