package com.more_recipes.even_more_recipes.postal.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** No data of its own: it exists so the client renderer and Display Links can find the shop it reads (see {@link PriceBoardBlock}). */
public class PriceBoardBlockEntity extends BlockEntity {

    public PriceBoardBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    /** The shop behind the board, else below it. */
    public ShopBlockEntity shop() {
        return level == null ? null : ShopBlockEntity.find(level, worldPosition, getBlockState().getValue(PriceBoardBlock.FACING));
    }
}
