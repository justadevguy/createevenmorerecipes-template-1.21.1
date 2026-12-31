package com.more_recipes.even_more_recipes.indlog.planner;

import com.mojang.serialization.MapCodec;
import com.more_recipes.even_more_recipes.indlog.IndLog;
import com.more_recipes.even_more_recipes.network.dispatch.DispatchCoreBlock;
import com.more_recipes.even_more_recipes.network.dispatch.DispatchCoreBlockEntity;

import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The Production Planner: a Dispatch Core that plans deeper and more often (see {@link ProductionPlannerBlockEntity}). */
public class ProductionPlannerBlock extends DispatchCoreBlock {

    public static final MapCodec<ProductionPlannerBlock> PLANNER_CODEC = simpleCodec(ProductionPlannerBlock::new);

    public ProductionPlannerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return PLANNER_CODEC;
    }

    @Override
    public BlockEntityType<? extends DispatchCoreBlockEntity> getBlockEntityType() {
        return IndLog.PRODUCTION_PLANNER_BE.get();
    }
}
