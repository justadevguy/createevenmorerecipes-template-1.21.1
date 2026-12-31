package com.more_recipes.even_more_recipes.casing_expansion.logistics;

import com.more_recipes.even_more_recipes.casing_expansion.CasingTier;
import com.more_recipes.even_more_recipes.compressed_frogport.CompressedFrogportBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Tiered Frogport block entity (Cast Iron 20-block reach + crates, Steel 24-block reach + 2x speed,
 * Titanium 32-block reach + 3x speed).
 */
public class TieredFrogportBlockEntity extends CompressedFrogportBlockEntity {

    private final CasingTier tier;

    public TieredFrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, CasingTier tier) {
        super(type, pos, state);
        this.tier = tier;
    }

    public CasingTier tier() {
        return tier;
    }

    public IItemHandler handler() {
        return itemHandler;
    }
}
