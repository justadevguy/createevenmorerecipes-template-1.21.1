package com.more_recipes.even_more_recipes.oilworks.vacuum;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.distillation.DistillationColumnBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Vacuum Pump: {@value Vacuums#PUMP_STRESS} SU per RPM. While it turns at {@value #MIN_RPM} RPM or more (and its
 * network is not overstressed) it {@linkplain #isRunning() runs}, and an adjacent {@link VacuumSegmentBlockEntity}
 * then holds its Distillation tower under vacuum. A speed change asks the tower's column to look again at once.
 */
public class VacuumPumpBlockEntity extends KineticBlockEntity {

    /** The slowest speed that holds a vacuum. */
    public static final float MIN_RPM = 32;

    public VacuumPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** True while the pump turns fast enough and is not overstressed. */
    public boolean isRunning() {
        return !isOverStressed() && Math.abs(getSpeed()) >= MIN_RPM;
    }

    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        notifySegments();
    }

    @Override
    public void remove() {
        super.remove();
        notifySegments();
    }

    /** Has the column of every segment beside the pump rescan its tower. */
    private void notifySegments() {
        if (level == null || level.isClientSide)
            return;
        for (Direction side : Direction.Plane.HORIZONTAL)
            if (level.getBlockEntity(worldPosition.relative(side)) instanceof VacuumSegmentBlockEntity segment) {
                DistillationColumnBlockEntity base = segment.base();
                if (base != null)
                    base.requestScan();
            }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || !level.isClientSide || !isRunning() || level.getGameTime() % 10 != 0)
            return;
        level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.5, worldPosition.getY() + 1.05,
            worldPosition.getZ() + 0.5, 0, 0.02, 0);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        String key = "createevenmorerecipes.oilworks.vacuum_pump.";
        if (isRunning())
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "running").withStyle(ChatFormatting.AQUA)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "too_slow", (int) MIN_RPM)
                .withStyle(ChatFormatting.GOLD)));
        boolean beside = false;
        if (level != null)
            for (Direction side : Direction.Plane.HORIZONTAL)
                beside |= level.getBlockEntity(worldPosition.relative(side)) instanceof VacuumSegmentBlockEntity;
        if (!beside)
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "no_segment").withStyle(ChatFormatting.GRAY)));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
