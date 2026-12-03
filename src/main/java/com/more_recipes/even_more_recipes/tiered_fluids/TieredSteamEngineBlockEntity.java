package com.more_recipes.even_more_recipes.tiered_fluids;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.content.kinetics.steamEngine.SteamEngineBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Behaves exactly like Create's; its own type lets mixins and renderers tell the engines apart. */
public class TieredSteamEngineBlockEntity extends SteamEngineBlockEntity {

    public TieredSteamEngineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public @Nullable FluidTier tier() {
        return FluidTier.of(getBlockState());
    }
}
