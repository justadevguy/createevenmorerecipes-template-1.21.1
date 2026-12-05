package com.more_recipes.even_more_recipes.kinetic.transmission;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;

/**
 * The Ratio Gearbox's block entity. Downstream speed = input x ratio (negated while redstone-reversed), with the
 * ratio limited so the downstream speed never exceeds Create's {@code maxRotationSpeed}: RotationPropagator destroys
 * a block that would pass a speed above it. The limit is recomputed from the live input speed on every propagation,
 * so it keeps holding when the input changes.
 */
public class RatioGearboxBlockEntity extends TransmissionBlockEntity {

    public static final float[] RATIOS = {0.125f, 0.25f, 0.5f, 1f, 2f, 4f, 8f};
    public static final String[] LABELS = {"1/8", "1/4", "1/2", "1", "2", "4", "8"};
    public static final int DEFAULT_INDEX = 3;

    private TransmissionSetting ratio;

    public RatioGearboxBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        ratio = new TransmissionSetting(Component.translatable("createevenmorerecipes.transmission.ratio.label"), this,
            new CenteredSideValueBoxTransform((state, face) -> face.getAxis() != state.getValue(RotatedPillarKineticBlock.AXIS)),
            0, RATIOS.length - 1, 1, DEFAULT_INDEX, i -> LABELS[i]);
        ratio.withCallback(i -> {
            // A new ratio re-propagates, as flipping a Gearshift does.
            if (level != null && !level.isClientSide && getBlockState().getBlock() instanceof TransmissionBlock block)
                block.detachKinetics(level, worldPosition, true);
        });
        behaviours.add(ratio);
    }

    /** The ratio chosen in the value box, before any limit. */
    public float configuredRatio() {
        return RATIOS[Math.max(0, Math.min(RATIOS.length - 1, ratio.getValue()))];
    }

    public boolean isReversed() {
        return getBlockState().getValue(RatioGearboxBlock.POWERED);
    }

    /**
     * The ratio limited so that |input x ratio| never exceeds {@code max}. The result is nudged down by ulps until the
     * float product really is within the limit, so Create's strict greater-than check can never fire.
     */
    public static float limit(float ratio, float input, float max) {
        input = Math.abs(input);
        if (input == 0 || ratio * input <= max)
            return ratio;
        float limited = max / input;
        while (limited * input > max)
            limited = Math.nextDown(limited);
        return limited;
    }

    /** The ratio after the limit (always positive). */
    public float effectiveRatio() {
        return limit(configuredRatio(), getTheoreticalSpeed(), AllConfigs.server().kinetics.maxRotationSpeed.get());
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        if (!isDownstream(face))
            return 1;
        float modifier = effectiveRatio();
        return isReversed() ? -modifier : modifier;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        title(tooltip);
        float configured = configuredRatio();
        line(tooltip, "createevenmorerecipes.transmission.ratio.ratio", ChatFormatting.AQUA,
            LABELS[Math.max(0, Math.min(LABELS.length - 1, ratio.getValue()))],
            Component.translatable(isReversed() ? "createevenmorerecipes.transmission.ratio.reversed"
                : "createevenmorerecipes.transmission.ratio.forward"));
        if (hasSource() && effectiveRatio() < configured)
            line(tooltip, "createevenmorerecipes.transmission.ratio.limited", ChatFormatting.GOLD,
                String.format(java.util.Locale.ROOT, "%.3g", effectiveRatio()));
        line(tooltip, "createevenmorerecipes.transmission.input", ChatFormatting.AQUA, rpm(getTheoreticalSpeed()));
        line(tooltip, "createevenmorerecipes.transmission.output", ChatFormatting.AQUA, rpm(downstreamSpeed()));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }
}
