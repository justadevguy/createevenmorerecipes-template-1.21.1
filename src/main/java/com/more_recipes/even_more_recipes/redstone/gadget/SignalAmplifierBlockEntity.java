package com.more_recipes.even_more_recipes.redstone.gadget;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.scrollValue.ScrollValueBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Holds the threshold (scroll value 1 to 15, default 1, on the top face). Changing it re-evaluates the diode after 1 tick. */
public class SignalAmplifierBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    private ScrollValueBehaviour threshold;

    public SignalAmplifierBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        threshold = new ScrollValueBehaviour(Component.translatable("createevenmorerecipes.signal_amplifier.threshold"), this,
            new CenteredSideValueBoxTransform((state, face) -> face == Direction.UP)) {
            { value = 1; }
        };
        threshold.between(1, 15);
        threshold.withCallback(value -> {
            if (level != null && !level.isClientSide)
                level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
        });
        behaviours.add(threshold);
    }

    public int threshold() {
        return threshold == null ? 1 : threshold.getValue();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.signal_amplifier")));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.signal_amplifier.goggles.threshold",
            Component.literal(String.valueOf(threshold())).withStyle(ChatFormatting.GOLD)).withStyle(ChatFormatting.GRAY)));
        return true;
    }
}
