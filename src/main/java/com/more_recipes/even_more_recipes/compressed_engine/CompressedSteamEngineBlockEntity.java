package com.more_recipes.even_more_recipes.compressed_engine;

import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Behaves exactly like Create's; its own type lets mixins and renderers tell the two engines apart. */
public class CompressedSteamEngineBlockEntity extends SteamEngineBlockEntity {

    public CompressedSteamEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
