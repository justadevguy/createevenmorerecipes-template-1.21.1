package com.more_recipes.even_more_recipes.fan_extension;

import java.util.List;

import com.more_recipes.even_more_recipes.extension.ExtensionBlockEntity;
import com.more_recipes.even_more_recipes.growing.Growing;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Fan Extension's block entity (also the Thermal Fan Extension's, through the block's thermal flag). The stage, stress
 * and refresh logic is {@link ExtensionBlockEntity}'s; this adds the fan's processing multiplier, which {@link FanBoost}
 * reads (the stage x 2: 2x / 4x / 6x, Thermal 3x / 6x / 9x).
 */
public class FanExtensionBlockEntity extends ExtensionBlockEntity {

    public FanExtensionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The top speed tier (256 RPM). Bulk Sweetening gives Speed II at this tier. */
    public static final int MAX_TIER = 6;

    /** Speed tier for a given RPM: below 128 RPM = 2, 128 to 255 RPM = 4, 256 RPM = 6. */
    public static int tierFor(float rpm) {
        return stageFor(rpm) * 2;
    }

    /** How many times faster the attached fan processes. 1 (no boost) when stopped or overstressed. */
    public int getProcessingMultiplier() {
        float speed = getSpeed(); // getSpeed() is 0 while the network is overstressed
        int stage = stageAt(speed); // an Extension Clutch can hold it down (0 = disengaged)
        return speed == 0 || stage == 0 ? 1 : (int) (stage * 2 * boostScale());
    }

    @Override
    protected void addAttachedTooltip(List<Component> tooltip, BlockEntity host) {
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
    }
}
