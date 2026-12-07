package com.more_recipes.even_more_recipes.lubrication.oiler;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.utility.FluidFormatter;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;

/** What a Display Link on a (Compressed) Drip Oiler shows: the oil, the Spent Oil, and the time left on its first machine. */
public class DripOilerDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.drip_oiler.display.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof DripOilerBlockEntity oiler))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "oil", FluidFormatter.asString(oiler.lubricantTank().getFluidAmount(), false)));
        lines.add(Component.translatable(KEY + "spent", FluidFormatter.asString(oiler.spentTank().getFluidAmount(), false)));
        List<BlockEntity> targets = oiler.targets();
        if (targets.isEmpty()) {
            lines.add(Component.translatable(KEY + "no_machine"));
        } else {
            int seconds = com.more_recipes.even_more_recipes.lubrication.Lubrications.remainingTicks(targets.get(0)) / 20;
            lines.add(Component.translatable(KEY + "time", (seconds / 60) + ":" + String.format("%02d", seconds % 60)));
        }
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
