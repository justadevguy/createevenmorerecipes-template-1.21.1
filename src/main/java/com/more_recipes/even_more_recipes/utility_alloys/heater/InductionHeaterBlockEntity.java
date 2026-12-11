package com.more_recipes.even_more_recipes.utility_alloys.heater;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity for the Kinetic Induction Heater and its Compressed tier.
 * Base: Heated (KINDLED) at 64+ RPM, 16 SU/RPM.
 * Compressed: Heated (KINDLED) at 64+ RPM, Superheated (SEETHING) at 128+ RPM, 64 SU/RPM.
 */
public class InductionHeaterBlockEntity extends KineticBlockEntity {

    public static final float BASE_STRESS = 16f;
    public static final float COMPRESSED_STRESS = 64f;
    public static final float KINDLED_RPM = 64f;
    public static final float SEETHING_RPM = 128f;

    private final boolean compressed;

    public InductionHeaterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
    }

    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        HeatLevel target = targetHeat();
        BlockState state = getBlockState();
        if (state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL) && state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != target) {
            level.setBlock(worldPosition, state.setValue(BlazeBurnerBlock.HEAT_LEVEL, target), 3);
            notifyUpdate();
        }
    }

    public HeatLevel targetHeat() {
        if (isOverStressed())
            return HeatLevel.NONE;
        float abs = Math.abs(getSpeed());
        if (compressed && abs >= SEETHING_RPM)
            return HeatLevel.SEETHING;
        if (abs >= KINDLED_RPM)
            return HeatLevel.KINDLED;
        return HeatLevel.NONE;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        HeatLevel heat = getBlockState().hasProperty(BlazeBurnerBlock.HEAT_LEVEL)
            ? getBlockState().getValue(BlazeBurnerBlock.HEAT_LEVEL)
            : HeatLevel.NONE;
        String key = switch (heat) {
            case SEETHING -> "createevenmorerecipes.induction_heater.status.superheated";
            case KINDLED, FADING, SMOULDERING -> "createevenmorerecipes.induction_heater.status.heated";
            case NONE -> Math.abs(getSpeed()) > 0
                ? "createevenmorerecipes.induction_heater.status.too_slow"
                : "createevenmorerecipes.induction_heater.status.idle";
        };
        ChatFormatting color = switch (heat) {
            case SEETHING -> ChatFormatting.AQUA;
            case KINDLED, FADING, SMOULDERING -> ChatFormatting.GOLD;
            case NONE -> ChatFormatting.GRAY;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable(key).withStyle(color)));
        return true;
    }
}
