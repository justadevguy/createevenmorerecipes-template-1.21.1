package com.more_recipes.even_more_recipes.compressed_tank;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.mixin.FluidTankBlockEntityAccessor;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

public class CompressedFluidTankBlockEntity extends FluidTankBlockEntity {

    /** How many times more fluid each block holds compared to a normal Create Fluid Tank. */
    public static final int CAPACITY_MULTIPLIER = 10;

    public CompressedFluidTankBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** Capacity per block: Create's configured tank capacity (8 buckets by default) times 10. */
    public static int scaleCapacity(int normalCapacity) {
        return (int) Math.min((long) normalCapacity * CAPACITY_MULTIPLIER, Integer.MAX_VALUE);
    }

    /** Lets pipes, spouts, etc. reach the tank. Create only registers this for its own tank type. */
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
            Capabilities.FluidHandler.BLOCK,
            CreateEvenMoreRecipes.COMPRESSED_FLUID_TANK_BE.get(),
            (be, context) -> {
                if (be.fluidCapability == null)
                    ((FluidTankBlockEntityAccessor) be).createevenmorerecipes$refreshCapability();
                return be.fluidCapability;
            });
    }
}
