package com.more_recipes.even_more_recipes.kinetic.bearing;

import java.util.List;

import com.simibubi.create.content.contraptions.bearing.MechanicalBearingBlockEntity;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.foundation.utility.ServerSpeedProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Create's bearing block entity with a doubled angular speed. Create reads the angle step per tick only through
 * {@link #getAngularSpeed()} (the angle in {@code tick}, the interpolated angle for rendering, the sequenced-gearshift
 * angle limit), so overriding it is the whole change. The client's catch-up term is part of an angle the server
 * already produced at 2x, so it is not doubled.
 */
public class SteelMechanicalBearingBlockEntity extends MechanicalBearingBlockEntity {

    public static final float SPEED_MULTIPLIER = 2;

    public SteelMechanicalBearingBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getAngularSpeed() {
        float speed = convertToAngular(getSpeed()) * SPEED_MULTIPLIER;
        if (getSpeed() == 0)
            speed = 0;
        if (level.isClientSide) {
            speed *= ServerSpeedProvider.get();
            speed += clientAngleDiff / 3f;
        }
        return speed;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        if (!added)
            CreateLang.translate("gui.goggles.kinetic_stats").forGoggles(tooltip);
        CreateLang.builder().add(Component.translatable("createevenmorerecipes.steel_bearing.double_speed")
            .withStyle(ChatFormatting.AQUA)).forGoggles(tooltip);
        return true;
    }
}
