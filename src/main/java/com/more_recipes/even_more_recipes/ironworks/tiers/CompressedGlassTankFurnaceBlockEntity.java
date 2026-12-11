package com.more_recipes.even_more_recipes.ironworks.tiers;

import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Compressed Glass Tank Furnace BE: 8x tank capacity (64,000 mB) and 2x melting speed.
 */
public class CompressedGlassTankFurnaceBlockEntity extends GlassTankFurnaceBlockEntity {

    public static final int COMPRESSED_CAPACITY = TANK_CAPACITY * 8;

    public CompressedGlassTankFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        tank.setCapacity(COMPRESSED_CAPACITY);
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide) {
            super.tick();
        }
    }
}
