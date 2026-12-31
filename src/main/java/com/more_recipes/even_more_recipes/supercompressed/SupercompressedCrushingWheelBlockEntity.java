package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Compressed Crushing Wheel's block entity, for the goggles' tier line. */
public class SupercompressedCrushingWheelBlockEntity extends CompressedCrushingWheelBlockEntity {

    public SupercompressedCrushingWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public CompressionTier compressionTier() {
        return CompressionTier.SUPER;
    }
}
