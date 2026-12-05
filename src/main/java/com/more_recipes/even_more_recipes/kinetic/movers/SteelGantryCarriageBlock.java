package com.more_recipes.even_more_recipes.kinetic.movers;

import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlock;
import com.simibubi.create.content.contraptions.gantry.GantryCarriageBlockEntity;

import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Create's Gantry Carriage in steel: it rides Create's Gantry Shafts twice as fast for the same shaft speed. Create
 * recognises carriages by identity in several places (the shaft starting assembly and passing rotation, contraptions
 * carrying a carriage, super glue); those are widened by the {@code Gantry*SteelMixin}s and {@code ContraptionMixin}.
 */
public class SteelGantryCarriageBlock extends GantryCarriageBlock {

    public SteelGantryCarriageBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockEntityType<? extends GantryCarriageBlockEntity> getBlockEntityType() {
        return SteelMovers.STEEL_GANTRY_CARRIAGE_BE.get();
    }
}
