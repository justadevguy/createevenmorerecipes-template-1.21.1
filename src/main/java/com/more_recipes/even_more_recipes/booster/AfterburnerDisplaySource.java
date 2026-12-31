package com.more_recipes.even_more_recipes.booster;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.BuffGrades;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;

/** The Afterburner: its fluid, the bursts left and the cooldown of the first machine on it. */
public class AfterburnerDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.booster.afterburner.display.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof AfterburnerBlockEntity be))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "fluid", be.tank().getFluidAmount()));
        BuffGrade grade = be.grade();
        lines.add(Component.translatable(KEY + "bursts",
            grade == null ? 0 : be.tank().getFluidAmount() / Math.max(1, BuffGrades.burstCost(grade))));
        List<BlockEntity> targets = be.targets();
        if (targets.isEmpty())
            lines.add(Component.translatable(KEY + "no_machine"));
        else
            lines.add(Component.translatable(KEY + "cooldown",
                MachineBuffs.time(MachineBuffs.remainingTicks(targets.get(0), BuffChannel.COOLDOWN))));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
