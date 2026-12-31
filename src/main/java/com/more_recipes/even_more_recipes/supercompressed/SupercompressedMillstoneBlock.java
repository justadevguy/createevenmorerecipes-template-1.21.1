package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.millstone.CompressedMillstoneBlock;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Compressed Millstone's upgrade: its own block entity type (see {@link SupercompressedMillstoneBlockEntity}). */
public class SupercompressedMillstoneBlock extends CompressedMillstoneBlock {

    /** Stress per RPM compared to Create's millstone (the Compressed 8x, times {@link CompressionTier#SUPER_STRESS_FACTOR}). */
    public static final double STRESS_MULTIPLIER = CompressedMillstoneBlock.STRESS_MULTIPLIER * CompressionTier.SUPER_STRESS_FACTOR;

    public SupercompressedMillstoneBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends MillstoneBlockEntity> getBlockEntityType() {
        return Supercompressed.MILLSTONE_BE.get();
    }
}
