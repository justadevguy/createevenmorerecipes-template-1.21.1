package com.more_recipes.even_more_recipes.pyro.heat;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * The Storage Heater: soaks up the heat of the heater under it and gives it back as Kindled heat on top (Create's
 * {@link BlazeBurnerBlock#HEAT_LEVEL}: only NONE and KINDLED are ever set). The numbers live in {@link StorageHeaterBlockEntity}.
 */
public class StorageHeaterBlock extends Block implements IBE<StorageHeaterBlockEntity> {

    public static final MapCodec<StorageHeaterBlock> CODEC = simpleCodec(StorageHeaterBlock::new);

    public StorageHeaterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(BlazeBurnerBlock.HEAT_LEVEL, HeatLevel.NONE));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(BlazeBurnerBlock.HEAT_LEVEL));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.KINDLED || random.nextInt(10) != 0)
            return;
        level.addParticle(ParticleTypes.WHITE_ASH, pos.getX() + random.nextDouble(), pos.getY() + 0.5 + random.nextDouble() * 0.5,
            pos.getZ() + random.nextDouble(), 0, 0.01, 0);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return getBlockEntityOptional(level, pos).map(StorageHeaterBlockEntity::analog).orElse(0);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        IBE.onRemove(state, level, pos, newState);
    }

    @Override
    public Class<StorageHeaterBlockEntity> getBlockEntityClass() {
        return StorageHeaterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends StorageHeaterBlockEntity> getBlockEntityType() {
        return PyroHeat.STORAGE_HEATER_BE.get();
    }
}
