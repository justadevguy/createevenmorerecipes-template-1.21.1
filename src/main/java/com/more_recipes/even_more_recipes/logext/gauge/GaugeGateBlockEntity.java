package com.more_recipes.even_more_recipes.logext.gauge;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.LogExtLockBlock;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gauge Gate: while powered, no panel of the gauge sends a request or a restock order (the same pause as a Redstone Link
 * pointed at the gauge, but wired on the spot). Stock is still checked, so the gauge's light and its outputs stay correct.
 */
public class GaugeGateBlockEntity extends GaugeExtBlockEntity {

    public GaugeGateBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean powered() {
        return LogExtLockBlock.isPowered(getBlockState());
    }

    @Override
    public boolean closes() {
        return powered();
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(Component.translatable(KEY + (powered() ? "gaugegate.shut" : "gaugegate.open")));
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(Component.translatable(KEY + (powered() ? "gaugegate.shut" : "gaugegate.open")),
            powered() ? ChatFormatting.RED : ChatFormatting.GREEN));
    }
}
