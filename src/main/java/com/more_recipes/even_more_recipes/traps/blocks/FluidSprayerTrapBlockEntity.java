package com.more_recipes.even_more_recipes.traps.blocks;

import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.Traps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * BlockEntity for Fluid Sprayer Traps, holding up to 2000 mB of sprayable fluid.
 */
public class FluidSprayerTrapBlockEntity extends TrapOwnerBlockEntity {

    public final FluidTank tank = new FluidTank(2000) {
        @Override
        protected void onContentsChanged() {
            sync();
        }
    };

    public FluidSprayerTrapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public FluidSprayerTrapBlockEntity(BlockPos pos, BlockState state) {
        this(Traps.FLUID_SPRAYER_BE.get(), pos, state);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tank.writeToNBT(registries, tag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag);
    }
}
