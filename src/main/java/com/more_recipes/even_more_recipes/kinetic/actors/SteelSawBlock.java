package com.more_recipes.even_more_recipes.kinetic.actors;

import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/** Create's Mechanical Saw with its own block entity type (3x break speed, 2x cutting speed). */
public class SteelSawBlock extends SawBlock {

    public SteelSawBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends SawBlockEntity> getBlockEntityType() {
        return SteelActors.STEEL_SAW_BE.get();
    }
}
