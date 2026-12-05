package com.more_recipes.even_more_recipes.fan_extension;

import java.util.List;

import com.more_recipes.even_more_recipes.growing.Growing;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class FanExtensionBlockEntity extends KineticBlockEntity {

    public FanExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The top speed tier (256 RPM). Bulk Sweetening gives Speed II at this tier. */
    public static final int MAX_TIER = 6;

    /**
     * Speed tier for a given RPM. It is both the fan processing speed-up and the stress cost per RPM:
     * below 128 RPM = 2x, 128 to 255 RPM = 4x, 256 RPM = 6x.
     */
    public static int tierFor(float rpm) {
        float speed = Math.abs(rpm);
        if (speed >= 256)
            return MAX_TIER;
        if (speed >= 128)
            return 4;
        return 2;
    }

    /** How many times faster the attached fan processes. 1 (no boost) when stopped or overstressed. */
    public int getProcessingMultiplier() {
        float speed = getSpeed(); // getSpeed() is 0 while the network is overstressed
        return speed == 0 ? 1 : boostFor(tierFor(speed));
    }

    /** The processing speed-up for a speed tier. The Thermal Fan Extension overrides this (and {@link #stressFor}). */
    protected int boostFor(int tier) {
        return tier;
    }

    /** Stress per RPM for a speed tier. The Thermal Fan Extension overrides this. */
    protected float stressFor(int tier) {
        return tier;
    }

    public boolean isAttachedToFan() {
        return level != null && FanExtensionBlock.isFanSideTowards(level, worldPosition,
            getBlockState().getValue(FanExtensionBlock.FACING));
    }

    /** Stress per RPM. Create multiplies this by the current RPM to get the total SU used. */
    @Override
    public float calculateStressApplied() {
        float impact = stressFor(tierFor(getTheoreticalSpeed()));
        this.lastStressApplied = impact;
        return impact;
    }

    /**
     * Create only reads a block's stress-per-RPM when it joins a network, because for Create's own
     * blocks that number never changes. Ours changes with RPM, so we tell the network
     * whenever the speed moves into a different tier.
     */
    @Override
    public void onSpeedChanged(float previousSpeed) {
        super.onSpeedChanged(previousSpeed);
        if (level == null || level.isClientSide || !hasNetwork())
            return;
        if (stressFor(tierFor(getTheoreticalSpeed())) != lastStressApplied)
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);

        if (isAttachedToFan()) {
            CreateLang.builder()
                .add(Component.translatable("tooltip.createevenmorerecipes.fan_extension.speedup",
                    getProcessingMultiplier()).withStyle(ChatFormatting.GRAY))
                .forGoggles(tooltip);
            // Bulk Growing only gets half the boost (1.5x / 2x / 3x).
            float growing = Growing.boost(getProcessingMultiplier());
            String growingText = growing == (int) growing ? String.valueOf((int) growing) : String.valueOf(growing);
            CreateLang.builder()
                .add(Component.translatable("tooltip.createevenmorerecipes.fan_extension.growing_speedup",
                    growingText).withStyle(ChatFormatting.DARK_GREEN))
                .forGoggles(tooltip);
        } else {
            CreateLang.builder()
                .add(Component.translatable("tooltip.createevenmorerecipes.fan_extension.not_attached")
                    .withStyle(ChatFormatting.GOLD))
                .forGoggles(tooltip);
        }
        return true;
    }
}
