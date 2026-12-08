package com.more_recipes.even_more_recipes.millworks.instruments;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** The Weather Vane: a Bronze rooster on a rod. A comparator reads the weather (0 clear, 8 rain, 15 thunder). */
public class WeatherVaneBlock extends Block implements IBE<WeatherVaneBlockEntity> {

    private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);

    public WeatherVaneBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(WeatherVaneBlockEntity::signal).orElse(0);
    }

    @Override
    public Class<WeatherVaneBlockEntity> getBlockEntityClass() {
        return WeatherVaneBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends WeatherVaneBlockEntity> getBlockEntityType() {
        return MillInstruments.WEATHER_VANE_BE.get();
    }
}
