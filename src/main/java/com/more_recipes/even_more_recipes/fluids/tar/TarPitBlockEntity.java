package com.more_recipes.even_more_recipes.fluids.tar;

import java.util.List;

import com.more_recipes.even_more_recipes.industry.IndustryFluids;
import com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The 2000 mB Tar tank of a Tar Pit. */
public class TarPitBlockEntity extends FluidSprayerTrapBlockEntity implements IHaveGoggleInformation {

    public TarPitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank.setValidator(stack -> stack.getFluid() == IndustryFluids.TAR.source().get());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.tar_pit")));
        tooltip.add(Component.literal("     " + tank.getFluidAmount() + " / " + tank.getCapacity() + " mB")
            .withStyle(ChatFormatting.GOLD));
        return true;
    }
}
