package com.more_recipes.even_more_recipes.multiblocks;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Create Display Link source for Grand Multiblock controllers.
 */
public class GrandDisplaySource extends DisplaySource {
    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof MultiblockControllerBlockEntity c))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        if (!c.isFormed()) {
            lines.add(Component.literal(c.def().displayName + ": UNFORMED"));
            lines.add(Component.literal(c.missingCount() + " block(s) missing"));
            return lines;
        }
        if (c.def().storageOnly) {
            lines.add(Component.literal(c.def().displayName));
            lines.add(Component.literal(c.storageFillPercent() + "% full"));
            return lines;
        }
        lines.add(Component.literal(c.def().displayName + ": " + c.state().name()));
        lines.add(Component.literal("Progress: " + c.progressPercent() + "% | Hatch " + c.hatchMultiplier() + "x"));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
