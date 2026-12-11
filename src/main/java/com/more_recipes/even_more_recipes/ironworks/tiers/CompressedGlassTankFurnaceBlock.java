package com.more_recipes.even_more_recipes.ironworks.tiers;

import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlock;
import com.more_recipes.even_more_recipes.fluids.glass.GlassTankFurnaceBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Compressed Glass Tank Furnace: 8x tank capacity (64,000 mB) and 2x melting speed.
 */
public class CompressedGlassTankFurnaceBlock extends GlassTankFurnaceBlock {

    public CompressedGlassTankFurnaceBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends GlassTankFurnaceBlockEntity> getBlockEntityType() {
        return IronWorksTiers.COMPRESSED_GLASS_TANK_FURNACE_BE.get();
    }
}
