package com.more_recipes.even_more_recipes.deepfreeze;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlock;
import com.more_recipes.even_more_recipes.fluids.cold.ColdPlateBlockEntity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Compressed Cold Plate: a Cold Plate with 4x the tanks ({@link #CAPACITY} mB each) and its own block entity type. */
public class CompressedColdPlateBlock extends ColdPlateBlock {
    public static final MapCodec<CompressedColdPlateBlock> CODEC = simpleCodec(CompressedColdPlateBlock::new);
    public static final int CAPACITY = 16000;

    public CompressedColdPlateBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    public BlockEntityType<? extends ColdPlateBlockEntity> getBlockEntityType() {
        return DeepFreeze.COMPRESSED_COLD_PLATE_BE.get();
    }
}
