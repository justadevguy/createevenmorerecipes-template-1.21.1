package com.more_recipes.even_more_recipes.logistics2.manifold;

import com.more_recipes.even_more_recipes.logistics2.Logistics2;
import com.simibubi.create.content.equipment.wrench.IWrenchable;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Sorting Manifold: a one-block splitter. Whatever a belt, chute, funnel or hopper puts into it leaves at once through
 * the side whose filter matches; items nothing matches leave through a side without a filter (the overflow).
 */
public class SortingManifoldBlock extends Block implements IBE<SortingManifoldBlockEntity>, IWrenchable {

    public SortingManifoldBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Class<SortingManifoldBlockEntity> getBlockEntityClass() {
        return SortingManifoldBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SortingManifoldBlockEntity> getBlockEntityType() {
        return Logistics2.SORTING_MANIFOLD_BE.get();
    }
}
