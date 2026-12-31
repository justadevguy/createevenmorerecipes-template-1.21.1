package com.more_recipes.even_more_recipes.postal.gauge;

import java.util.List;

import com.more_recipes.even_more_recipes.logext.gauge.GaugeExtBlockEntity;
import com.more_recipes.even_more_recipes.postal.gauge.GaugeStatusBlock.Status;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Gauge Status Frame: every {@value #CHECK_TICKS} ticks it reads the gauge's panels ({@link Status#of}, no stock lookup) and
 * changes the block state only when the status changed; the comparator reads 0 / 5 / 10 / 15 (dark / red / amber / green).
 */
public class GaugeStatusBlockEntity extends GaugeExtBlockEntity {

    public static final int CHECK_TICKS = 10;

    private int checkIn = 1;

    public GaugeStatusBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public Status status() {
        BlockState state = getBlockState();
        return state.hasProperty(GaugeStatusBlock.STATUS) ? state.getValue(GaugeStatusBlock.STATUS) : Status.OFF;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || --checkIn > 0)
            return;
        checkIn = CHECK_TICKS;
        Status now = Status.of(panels());
        BlockState state = getBlockState();
        if (!state.hasProperty(GaugeStatusBlock.STATUS) || state.getValue(GaugeStatusBlock.STATUS) == now)
            return;
        level.setBlock(worldPosition, state.setValue(GaugeStatusBlock.STATUS, now), Block.UPDATE_CLIENTS);
        level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
    }

    @Override
    public int comparatorSignal() {
        return status().signal;
    }

    private MutableComponent statusLine() {
        return Component.translatable("createevenmorerecipes.postal.status_frame." + status().getSerializedName());
    }

    @Override
    public List<MutableComponent> readout() {
        return List.of(statusLine());
    }

    @Override
    protected void addDetails(List<Component> tooltip) {
        tooltip.add(line(statusLine(), switch (status()) {
            case GREEN -> ChatFormatting.GREEN;
            case AMBER -> ChatFormatting.GOLD;
            case RED -> ChatFormatting.RED;
            case OFF -> ChatFormatting.DARK_GRAY;
        }));
    }
}
