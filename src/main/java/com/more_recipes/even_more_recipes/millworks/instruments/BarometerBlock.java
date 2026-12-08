package com.more_recipes.even_more_recipes.millworks.instruments;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The Barometer: a wall-mounted Bronze dial, 3 pixels thick. A comparator reads how soon the weather changes. */
public class BarometerBlock extends WallDialBlock<BarometerBlockEntity> {

    public static final MapCodec<BarometerBlock> CODEC = simpleCodec(BarometerBlock::new);

    public BarometerBlock(Properties properties) {
        super(properties, 3);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return CODEC;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(BarometerBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<BarometerBlockEntity> getBlockEntityClass() {
        return BarometerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BarometerBlockEntity> getBlockEntityType() {
        return MillInstruments.BAROMETER_BE.get();
    }
}
