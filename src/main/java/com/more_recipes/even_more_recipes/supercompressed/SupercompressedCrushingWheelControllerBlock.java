package com.more_recipes.even_more_recipes.supercompressed;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlock;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The invisible controller between a pair of Supercompressed Crushing Wheels. */
public class SupercompressedCrushingWheelControllerBlock extends CompressedCrushingWheelControllerBlock {

    public static final MapCodec<SupercompressedCrushingWheelControllerBlock> CODEC =
        simpleCodec(SupercompressedCrushingWheelControllerBlock::new);

    public SupercompressedCrushingWheelControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected Block wheelBlock() {
        return Supercompressed.CRUSHING_WHEEL.get();
    }

    @Override
    public BlockEntityType<? extends CrushingWheelControllerBlockEntity> getBlockEntityType() {
        return Supercompressed.CRUSHING_WHEEL_CONTROLLER_BE.get();
    }

    @Override
    protected MapCodec<? extends DirectionalBlock> codec() {
        return CODEC;
    }
}
