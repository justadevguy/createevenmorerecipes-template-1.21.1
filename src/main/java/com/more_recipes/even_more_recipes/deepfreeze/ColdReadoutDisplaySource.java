package com.more_recipes.even_more_recipes.deepfreeze;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.state.BlockState;

/** What a Display Link shows for a Cold Manifold, a Frost Sensor or an Ice Chest: the cold level and one detail line. */
public class ColdReadoutDisplaySource extends DisplaySource {
    public enum Kind { MANIFOLD, SENSOR, CHEST }

    private static final String KEY = "createevenmorerecipes.display_source.deepfreeze.";
    private final Kind kind;

    public ColdReadoutDisplaySource(Kind kind) {
        this.kind = kind;
    }

    @Override
    public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
        BlockState state = context.level().getBlockState(context.getSourcePos());
        List<MutableComponent> lines = new ArrayList<>();
        switch (kind) {
            case MANIFOLD -> {
                if (!(state.getBlock() instanceof ColdManifoldBlock))
                    return EMPTY;
                lines.add(cold(state.getValue(ColdManifoldBlock.COLD)));
                lines.add(Component.translatable(KEY + "hops", state.getValue(ColdManifoldBlock.HOPS), ColdManifoldBlock.MAX_HOPS));
            }
            case SENSOR -> {
                if (!(state.getBlock() instanceof FrostSensorBlock))
                    return EMPTY;
                ColdLevel sensed = state.getValue(FrostSensorBlock.SENSED);
                lines.add(cold(sensed));
                lines.add(Component.translatable(KEY + "signal", FrostSensorBlock.SIGNAL[sensed.ordinal()]));
            }
            case CHEST -> {
                if (!(context.getSourceBlockEntity() instanceof IceChestBlockEntity chest))
                    return EMPTY;
                lines.add(cold(chest.coldLevel()));
                lines.add(Component.translatable(KEY + "burn", chest.burnSeconds()));
                lines.add(Component.translatable(KEY + "items", chest.itemCount()));
            }
        }
        return lines;
    }

    private static MutableComponent cold(ColdLevel level) {
        return Component.translatable(KEY + "cold", Component.translatable("createevenmorerecipes.cold." + level.key()));
    }

    @Override
    public int getPassiveRefreshTicks() {
        return 20;
    }
}
