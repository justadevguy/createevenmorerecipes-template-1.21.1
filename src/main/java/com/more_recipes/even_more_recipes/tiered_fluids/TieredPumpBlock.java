package com.more_recipes.even_more_recipes.tiered_fluids;

import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * A tiered Mechanical Pump. Only works with pipes of its own tier (see TieredFluidBlock). Compressed pumps push
 * 10x the fluid of Create's pump (1280 mB/t at 256 RPM) for 8x the stress (see PumpBlockEntityMixin, FluidSet).
 */
public class TieredPumpBlock extends PumpBlock implements TieredFluidBlock {

    private final FluidTier tier;

    public TieredPumpBlock(Properties properties, FluidTier tier) {
        super(properties);
        this.tier = tier;
    }

    @Override
    public FluidTier tier() {
        return tier;
    }

    @Override
    public BlockEntityType<? extends PumpBlockEntity> getBlockEntityType() {
        return FluidSet.of(tier).pumpBe.get();
    }
}
