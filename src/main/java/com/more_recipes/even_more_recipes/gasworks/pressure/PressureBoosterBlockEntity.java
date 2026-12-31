package com.more_recipes.even_more_recipes.gasworks.pressure;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Keeps the booster's {@code active} state in step with its speed (0 when overstressed). */
public class PressureBoosterBlockEntity extends KineticBlockEntity {

    public PressureBoosterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || !(getBlockState().getBlock() instanceof PressureBoosterBlock block))
            return;
        boolean active = Math.abs(getSpeed()) >= block.minRpm();
        if (active != getBlockState().getValue(PressureBoosterBlock.ACTIVE))
            switchToBlockState(level, worldPosition, getBlockState().setValue(PressureBoosterBlock.ACTIVE, active));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (getBlockState().getBlock() instanceof PressureBoosterBlock block) {
            Component level = Component.translatable("createevenmorerecipes.pressure." + block.pressure().key());
            tooltip.add(Component.literal("    ").append(getBlockState().getValue(PressureBoosterBlock.ACTIVE)
                ? Component.translatable("createevenmorerecipes.booster.pressure_on", level).withStyle(ChatFormatting.AQUA)
                : Component.translatable("createevenmorerecipes.booster.pressure_off", block.minRpm(), level)
                    .withStyle(ChatFormatting.GOLD)));
        }
        return true;
    }
}
