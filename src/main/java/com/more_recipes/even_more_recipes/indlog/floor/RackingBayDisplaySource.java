package com.more_recipes.even_more_recipes.indlog.floor;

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

/** What a Display Link on a Racking Bay shows: one line per used lane (item, stored / capacity), or the fill percentage. */
public class RackingBayDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.racking_bay.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof RackingBayBlockEntity bay))
            return EMPTY;
        if (context.sourceConfig().getInt("Mode") == 1)
            return List.of(Component.translatable(KEY + "fill", bay.comparator() * 100 / 15));
        List<MutableComponent> lines = new ArrayList<>();
        for (int i = 0; i < bay.tier().lanes(); i++) {
            RackingBayBlockEntity.Lane lane = bay.lane(i);
            if (!lane.proto.isEmpty())
                lines.add(Component.translatable(KEY + "lane", lane.proto.getHoverName(), lane.count, bay.capacity(lane)));
        }
        return lines.isEmpty() ? List.of(Component.translatable(KEY + "empty")) : lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        DisplayModes.addModeInput(builder, isFirstLine, KEY, "lanes", "fill");
    }
}
