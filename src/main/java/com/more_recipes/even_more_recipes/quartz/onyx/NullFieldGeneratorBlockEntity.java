package com.more_recipes.even_more_recipes.quartz.onyx;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Null Field Generator: a stress consumer ({@link #STRESS_IMPACT} SU per RPM) that is active while it turns at
 * {@link #MIN_RPM} or more. An active generator is listed in {@link Onyx#NULL_FIELDS} (server side, kept up to date
 * from the tick with a plain boolean compare), where {@link OnyxEvents} finds it when an explosion goes off.
 */
public class NullFieldGeneratorBlockEntity extends KineticBlockEntity {

    /** Stress impact in SU per RPM. */
    public static final double STRESS_IMPACT = 32;
    /** The speed it needs; getSpeed() is 0 while the network is overstressed. */
    public static final float MIN_RPM = 64;
    /** Explosions centred closer than this break no blocks. */
    public static final int RADIUS = 24;

    private boolean registered;

    public NullFieldGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean isActive() {
        return Math.abs(getSpeed()) >= MIN_RPM;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        boolean active = isActive();
        if (active == registered)
            return;
        registered = active;
        if (active)
            Onyx.NULL_FIELDS.add(level, worldPosition);
        else
            Onyx.NULL_FIELDS.remove(level, worldPosition);
    }

    /** Create's hook for a block that is broken or whose chunk unloads (setRemoved is final). */
    @Override
    public void invalidate() {
        super.invalidate();
        registered = false;
        if (level != null && !level.isClientSide)
            Onyx.NULL_FIELDS.remove(level, worldPosition);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.null_field.goggles.title")));
        if (isActive())
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.null_field.goggles.active",
                Component.literal(String.valueOf(RADIUS)).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.GRAY)));
        else
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.null_field.goggles.idle",
                Component.literal(String.valueOf((int) MIN_RPM)).withStyle(ChatFormatting.AQUA)).withStyle(ChatFormatting.DARK_GRAY)));
        return true;
    }
}
