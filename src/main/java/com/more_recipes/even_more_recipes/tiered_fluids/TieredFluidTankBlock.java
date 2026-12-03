package com.more_recipes.even_more_recipes.tiered_fluids;

import com.simibubi.create.content.fluids.tank.FluidTankBlock;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A tiered Create Fluid Tank (Iron, Compressed: 10x storage per block, Compressed Iron: 10x).
 *
 * Everything (multiblock forming, windows, boiler, comparator output) comes from Create's tank. Each tier has
 * its own block entity type, which keeps tanks of different tiers from merging. The extra capacity is applied
 * in FluidTankBlockEntityMixin.
 */
public class TieredFluidTankBlock extends FluidTankBlock implements TieredFluidBlock {

    private final FluidTier tier;

    public TieredFluidTankBlock(Properties properties, FluidTier tier) {
        super(properties, false);
        this.tier = tier;
    }

    @Override
    public FluidTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends FluidTankBlockEntity> getBlockEntityType() {
        return FluidSet.of(tier).tankBe.get();
    }
}
