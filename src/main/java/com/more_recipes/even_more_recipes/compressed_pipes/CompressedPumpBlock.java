package com.more_recipes.even_more_recipes.compressed_pipes;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.simibubi.create.content.fluids.pump.PumpBlock;
import com.simibubi.create.content.fluids.pump.PumpBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Compressed Mechanical Pump: pushes 10x the fluid of Create's pump (1280 mB/t at 256 RPM) for 8x the stress.
 * Only works with compressed pipes (see CompressedFluidBlock).
 */
public class CompressedPumpBlock extends PumpBlock implements CompressedFluidBlock {

    /** Pump pressure (and so flow rate) compared to Create's pump. */
    public static final float PRESSURE_MULTIPLIER = 10;
    /** Stress per RPM compared to Create's pump. */
    public static final double STRESS_MULTIPLIER = 8;

    public CompressedPumpBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends PumpBlockEntity> getBlockEntityType() {
        return CreateEvenMoreRecipes.COMPRESSED_PUMP_BE.get();
    }
}
