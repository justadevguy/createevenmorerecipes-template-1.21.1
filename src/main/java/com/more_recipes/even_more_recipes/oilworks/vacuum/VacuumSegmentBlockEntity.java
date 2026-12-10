package com.more_recipes.even_more_recipes.oilworks.vacuum;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationSegmentBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A level of a Distillation tower that can hold the whole tower under vacuum. It is an ordinary level (an
 * {@value #OUTPUT_CAPACITY} mB output tank that pipes drain; it fits a plain and a Compressed tower) and
 * {@linkplain #providesVacuum() provides vacuum} while a {@link VacuumPumpBlockEntity} on one of its four sides
 * {@linkplain VacuumPumpBlockEntity#isRunning() runs} (at least {@value VacuumPumpBlockEntity#MIN_RPM} RPM, not
 * overstressed). The column reads it on its tower scan (every 10 ticks, and at once when the pump's speed changes or a
 * neighbour changes); a recipe with {@code "vacuum": true} only runs while some level of the tower provides vacuum.
 */
public class VacuumSegmentBlockEntity extends DistillationSegmentBlockEntity {

    /** mB of the output tank. */
    public static final int OUTPUT_CAPACITY = 8000;

    public VacuumSegmentBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, OUTPUT_CAPACITY);
    }

    /** Fits a plain and a Compressed tower. */
    @Override
    public boolean fitsTower(boolean compressedBase) {
        return true;
    }

    /** The running pump on one of the four sides, or null. */
    public VacuumPumpBlockEntity runningPump() {
        if (level == null)
            return null;
        for (Direction side : Direction.Plane.HORIZONTAL)
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof VacuumPumpBlockEntity pump && pump.isRunning())
                return pump;
        return null;
    }

    /** True if some pump is beside this segment, running or not. */
    public boolean hasPump() {
        if (level == null)
            return false;
        for (Direction side : Direction.Plane.HORIZONTAL)
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof VacuumPumpBlockEntity)
                return true;
        return false;
    }

    @Override
    public boolean providesVacuum() {
        return runningPump() != null;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        String key = "createevenmorerecipes.oilworks.vacuum_segment.";
        if (providesVacuum())
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "holding").withStyle(ChatFormatting.AQUA)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(key + (hasPump() ? "slow" : "no_pump"),
                (int) VacuumPumpBlockEntity.MIN_RPM).withStyle(ChatFormatting.GOLD)));
        return true;
    }
}
