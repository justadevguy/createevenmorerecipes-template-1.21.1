package com.more_recipes.even_more_recipes.infrastructure.utility;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** The Steam Vent: a Bronze grate that turns water and heat below it into an updraft above it. */
public class SteamVentBlock extends Block implements IBE<SteamVentBlockEntity> {

    public static final MapCodec<SteamVentBlock> CODEC = simpleCodec(SteamVentBlock::new);
    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public SteamVentBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ACTIVE, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder.add(ACTIVE));
    }

    @Override
    public Class<SteamVentBlockEntity> getBlockEntityClass() {
        return SteamVentBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SteamVentBlockEntity> getBlockEntityType() {
        return Utilities.STEAM_VENT_BE.get();
    }
}
