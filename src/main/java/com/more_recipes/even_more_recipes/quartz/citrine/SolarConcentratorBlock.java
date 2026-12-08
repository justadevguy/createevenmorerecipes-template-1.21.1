package com.more_recipes.even_more_recipes.quartz.citrine;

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
 * A heater for Basins and boilers that focuses sunlight instead of burning fuel. It reuses Create's
 * {@link BlazeBurnerBlock#HEAT_LEVEL} (blockstate name {@code blaze}) like the Lava Heater, but only ever as
 * {@link HeatLevel#NONE} or {@link HeatLevel#KINDLED}. The block entity decides every 40 ticks.
 */
public class SolarConcentratorBlock extends Block implements IBE<SolarConcentratorBlockEntity> {

    public static final MapCodec<SolarConcentratorBlock> CODEC = simpleCodec(SolarConcentratorBlock::new);

    public SolarConcentratorBlock(Properties properties) {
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

    public static boolean isLit(BlockState state) {
        return state.getValue(BlazeBurnerBlock.HEAT_LEVEL) == HeatLevel.KINDLED;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!isLit(state) || random.nextInt(8) != 0)
            return;
        if (level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty())
            level.addParticle(ParticleTypes.END_ROD, pos.getX() + 0.2 + random.nextDouble() * 0.6, pos.getY() + 1.0,
                pos.getZ() + 0.2 + random.nextDouble() * 0.6, 0, 0.02, 0);
    }

    @Override
    public Class<SolarConcentratorBlockEntity> getBlockEntityClass() {
        return SolarConcentratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SolarConcentratorBlockEntity> getBlockEntityType() {
        return Citrine.SOLAR_CONCENTRATOR_BE.get();
    }
}
