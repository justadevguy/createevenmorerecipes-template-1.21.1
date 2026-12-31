package com.more_recipes.even_more_recipes.supercompressed;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelBlock;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelBlockEntity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Compressed Crushing Wheel's upgrade: pairs only with other Supercompressed wheels, through its own controller. */
public class SupercompressedCrushingWheelBlock extends CompressedCrushingWheelBlock {

    /** Stress per RPM compared to Create's crushing wheel (the Compressed 8x, times {@link CompressionTier#SUPER_STRESS_FACTOR}). */
    public static final double STRESS_MULTIPLIER = CompressedCrushingWheelBlock.STRESS_MULTIPLIER * CompressionTier.SUPER_STRESS_FACTOR;

    public SupercompressedCrushingWheelBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends CrushingWheelBlockEntity> getBlockEntityType() {
        return Supercompressed.CRUSHING_WHEEL_BE.get();
    }

    @Override
    protected Block wheelBlock() {
        return Supercompressed.CRUSHING_WHEEL.get();
    }

    @Override
    protected CompressedCrushingWheelControllerBlock controllerBlock() {
        return Supercompressed.CRUSHING_WHEEL_CONTROLLER.get();
    }
}
