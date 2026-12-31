package com.more_recipes.even_more_recipes.pyro.weapons;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.more_recipes.even_more_recipes.pyro.PyroGoggles;
import com.more_recipes.even_more_recipes.traps.blocks.FluidSprayerTrapBlockEntity;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The 2000 mB Napalm tank of a Napalm Pit, plus how long its current blaze still runs. */
public class NapalmPitBlockEntity extends FluidSprayerTrapBlockEntity implements IHaveGoggleInformation {

    int burnLeft;

    public NapalmPitBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank.setValidator(stack -> stack.getFluid() == Fluids2.NAPALM.source().get());
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        PyroGoggles.title(tooltip, "napalm_pit");
        PyroGoggles.value(tooltip, "fuel", tank.getFluidAmount() + " / " + tank.getCapacity() + " mB", ChatFormatting.GOLD);
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Burn", burnLeft);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        burnLeft = tag.getInt("Burn");
    }
}
