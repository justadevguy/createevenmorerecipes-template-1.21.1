package com.more_recipes.even_more_recipes.compressed_tank;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Compressed Fluid Tank: a Create Fluid Tank with 10x the storage per block.
 *
 * Everything (multiblock forming, windows, boiler, comparator output) comes from Create's tank.
 * The only difference here is the block entity type, which is what keeps compressed tanks from
 * merging with normal ones. The extra capacity is applied in FluidTankBlockEntityMixin.
 */
public class CompressedFluidTankBlock extends FluidTankBlock {

    public CompressedFluidTankBlock(Properties properties) {
        super(properties, false);
    }

    @Override
    public BlockEntityType<? extends FluidTankBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_FLUID_TANK_BE.get();
    }
}
