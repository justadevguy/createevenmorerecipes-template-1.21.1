package com.more_recipes.even_more_recipes.maintenance.attachment;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Every Maintenance attachment: fluid, Spent Oil (cutting) and the time left on the first machine. */
public class BuffAttachmentDisplaySource extends DisplaySource {

    private static final String KEY = "createevenmorerecipes.maintenance.attachment.display.";

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof BuffAttachmentBlockEntity be))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        lines.add(Component.translatable(KEY + "fluid", be.tank().getFluidAmount()));
        if (be.spentTank() != null)
            lines.add(Component.translatable(KEY + "spent", be.spentTank().getFluidAmount()));
        List<BlockEntity> targets = be.targets();
        if (targets.isEmpty())
            lines.add(Component.translatable(KEY + "no_machine"));
        else
            lines.add(Component.translatable(KEY + "time",
                MachineBuffs.time(MachineBuffs.remainingTicks(targets.get(0), be.channel()))));
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
