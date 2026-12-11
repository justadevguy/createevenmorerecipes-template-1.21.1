package com.more_recipes.even_more_recipes.traps.blocks;

import com.more_recipes.even_more_recipes.traps.TrapOwnerBlockEntity;
import com.more_recipes.even_more_recipes.traps.Traps;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * BlockEntity for Chemical Landmines, holding up to 1000 mB of any Fluid Expansion or vanilla fluid.
 */
public class ChemicalLandmineBlockEntity extends TrapOwnerBlockEntity {

    public final FluidTank tank = new FluidTank(1000) {
        @Override
        protected void onContentsChanged() {
            sync();
        }
    };

    public ChemicalLandmineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public ChemicalLandmineBlockEntity(BlockPos pos, BlockState state) {
        this(Traps.CHEMICAL_LANDMINE_BE.get(), pos, state);
    }

    public FluidStack getFluid() {
        return tank.getFluid();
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
