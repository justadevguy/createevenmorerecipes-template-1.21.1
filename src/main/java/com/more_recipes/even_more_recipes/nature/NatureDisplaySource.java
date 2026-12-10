package com.more_recipes.even_more_recipes.nature;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.nature.farm.CropAreaBlockEntity;
import com.more_recipes.even_more_recipes.nature.farm.MilkerBlockEntity;
import com.more_recipes.even_more_recipes.nature.genetics.GeneticsBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * What a Display Link on a Nature machine shows: the area machines (Crop Harvester, Planter, Tree Planter, Cane Cutter,
 * Fertilizer Spreader, Pump, Breeder, Milker, Shearer, Egg Collector, Apiary) show their reach (or "Not turning" /
 * "Too slow") and the items stored, the Milker also its milk; the Seed Sorter and Cross-breeder show progress and items.
 * (The Sawmill and the growing beds are Workshop machines and use the Workshop source.)
 */
public class NatureDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.nature.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        List<MutableComponent> lines = new ArrayList<>();
        if (context.getSourceBlockEntity() instanceof CropAreaBlockEntity machine) {
            int radius = machine.radius();
            lines.add(radius > 0 ? Component.translatable(KEY + "reach", radius, radius * 2 + 1)
                : Component.translatable(KEY + (machine.getSpeed() == 0 ? "stopped" : "slow")));
            lines.add(Component.translatable(KEY + "items", machine.storedItems()));
            if (machine instanceof MilkerBlockEntity milker)
                lines.add(Component.translatable(KEY + "milk", milker.milk().getAmount()));
        } else if (context.getSourceBlockEntity() instanceof GeneticsBlockEntity genetics) {
            lines.add(genetics.getSpeed() == 0 ? Component.translatable(KEY + "stopped")
                : Component.translatable(KEY + "progress", genetics.progressPercent()));
            lines.add(Component.translatable(KEY + "items", genetics.storedItems()));
        }
        return lines.isEmpty() ? EMPTY : lines;
    }
}
