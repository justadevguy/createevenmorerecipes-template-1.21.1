package com.more_recipes.even_more_recipes.quartz.citrine.tower;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

/**
 * The Solar Receiver: a heater for a Basin or boiler on top of it. Like the Lava Heater it reuses Create's
 * {@link BlazeBurnerBlock#HEAT_LEVEL}, but it only ever sets NONE, KINDLED (4+ heliostats) or SEETHING (8+), never
 * Ultra: Create's basins read the heat of the block below through that property.
 */
public class SolarReceiverBlock extends Block implements IBE<SolarReceiverBlockEntity> {

    public static final MapCodec<SolarReceiverBlock> CODEC = simpleCodec(SolarReceiverBlock::new);

    public SolarReceiverBlock(Properties properties) {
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

    public static int lightLevel(BlockState state) {
        HeatLevel heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
        return heat == HeatLevel.SEETHING ? 13 : heat == HeatLevel.KINDLED ? 9 : 0;
    }

    @Override
    public Class<SolarReceiverBlockEntity> getBlockEntityClass() {
        return SolarReceiverBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SolarReceiverBlockEntity> getBlockEntityType() {
        return SolarTower.SOLAR_RECEIVER_BE.get();
    }
}
