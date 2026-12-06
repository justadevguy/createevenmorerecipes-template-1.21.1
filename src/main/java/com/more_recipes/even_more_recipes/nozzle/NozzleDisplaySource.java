package com.more_recipes.even_more_recipes.nozzle;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * What a Display Link on a Nozzle shows: "Idle" or "Shut by redstone", otherwise "Blowing <type>" (or "Suction hub"),
 * the range per outlet, the open vents and, above 1x, the Fan Extension boost.
 */
public class NozzleDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.display_source.nozzle.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof NozzleBlockEntity nozzle))
            return EMPTY;
        if (nozzle.getBlockState().getValue(NozzleBlock.POWERED))
            return List.of(Component.translatable(KEY + "powered"));

        int open = 0;
        for (Direction side : Direction.values())
            if (nozzle.isOutletActive(side))
                open++;
        if (open == 0)
            return List.of(Component.translatable(KEY + "idle"));

        List<MutableComponent> lines = new ArrayList<>();
        if (nozzle.outletsPushing())
            lines.add(Component.translatable(KEY + "blowing", NozzleText.typeName(nozzle.carriedType())));
        else
            lines.add(Component.translatable(KEY + "suction"));
        lines.add(Component.translatable(KEY + "range", Math.round(nozzle.outletRange())));
        lines.add(Component.translatable(KEY + "vents", open));
        if (nozzle.boost() > 1)
            lines.add(Component.translatable(KEY + "boost", nozzle.boost()));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
