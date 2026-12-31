package com.more_recipes.even_more_recipes.frontier.calloy_machines;

import java.util.List;

import com.more_recipes.even_more_recipes.kinetic.transmission.TransmissionBlockEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Halves downstream RPM (0.5x) while doubling available torque with zero stress loss.
 */
public class CalloyTorqueConverterBlockEntity extends TransmissionBlockEntity {

    public CalloyTorqueConverterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public float getRotationSpeedModifier(Direction face) {
        return isDownstream(face) ? 0.5f : 1.0f;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("  Ratio: 2:1 (0.5x RPM)").withStyle(ChatFormatting.AQUA));
        return true;
    }
}
