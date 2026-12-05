package com.more_recipes.even_more_recipes.kinetic.actors;

import com.simibubi.create.content.kinetics.drill.DrillBlock;
import com.simibubi.create.content.kinetics.drill.DrillBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Drill with its own block entity type (3x break speed, optional Fortune or Silk Touch). */
public class SteelDrillBlock extends DrillBlock {

    public SteelDrillBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends DrillBlockEntity> getBlockEntityType() {
        return SteelActors.STEEL_DRILL_BE.get();
    }
}
