package com.more_recipes.even_more_recipes.logext;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;

/** What a Display Link on a Logistics Extension shows: the host it sits on and the extension's own reading. */
public class LogExtDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        if (!(context.getSourceBlockEntity() instanceof LogExtBlockEntity extension))
            return EMPTY;
        List<MutableComponent> lines = new ArrayList<>();
        BlockEntity host = extension.host();
        if (host == null) {
            lines.add(Component.translatable(LogExtBlockEntity.KEY + "display.idle"));
            return lines;
        }
        lines.add(Component.translatable(LogExtBlockEntity.KEY + "display.on", host.getBlockState().getBlock().getName()));
        lines.addAll(extension.readout());
        return lines;
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
