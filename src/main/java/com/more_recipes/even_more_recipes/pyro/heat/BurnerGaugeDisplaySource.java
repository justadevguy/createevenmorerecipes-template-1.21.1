package com.more_recipes.even_more_recipes.pyro.heat;

import java.util.List;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.BlockState;

/** A Display Link on a Burner Gauge: the heater's name and heat, then its fuel or charge left (see {@link BurnerGaugeBlock#readout}). */
public class BurnerGaugeDisplaySource extends DisplaySource {

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        BlockPos pos = context.getSourcePos();
        BlockState state = context.level().getBlockState(pos);
        if (!(state.getBlock() instanceof BurnerGaugeBlock))
            return EMPTY;
        return BurnerGaugeBlock.readout(context.level(), BurnerGaugeBlock.heaterPos(state, pos));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
