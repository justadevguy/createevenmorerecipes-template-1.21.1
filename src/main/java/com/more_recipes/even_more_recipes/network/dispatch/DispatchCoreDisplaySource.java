package com.more_recipes.even_more_recipes.network.dispatch;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.ValueListDisplaySource;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;

import net.createmod.catnip.data.IntAttached;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/**
 * What a Display Link on a Dispatch Core shows: one line per goal, the stock first, then "Item / target - status"
 * (Satisfied, Producing via N ports, Missing: X, No port).
 */
public class DispatchCoreDisplaySource extends ValueListDisplaySource {

    @Override
    protected Stream<IntAttached<MutableComponent>> provideEntries(DisplayLinkContext context, int maxRows) {
        if (!(context.getSourceBlockEntity() instanceof DispatchCoreBlockEntity core))
            return Stream.empty();
        return entries(core).stream().limit(maxRows);
    }

    public static List<IntAttached<MutableComponent>> entries(DispatchCoreBlockEntity core) {
        List<IntAttached<MutableComponent>> entries = new ArrayList<>();
        List<DispatchGoal> goals = core.goals();
        for (int i = 0; i < goals.size(); i++) {
            DispatchGoal goal = goals.get(i);
            if (goal.isEmpty())
                continue;
            DispatchCoreBlockEntity.GoalStatus status = core.status(i);
            MutableComponent line = goal.stack().getHoverName().copy().append(" / " + goal.target() + " - ")
                .append(DispatchCoreBlockEntity.statusText(status));
            entries.add(IntAttached.with(status.stock(), line));
        }
        return entries;
    }

    @Override
    protected boolean valueFirst() {
        return true;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 40;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
        if (isFirstLine)
            addFullNumberConfig(builder);
    }
}
