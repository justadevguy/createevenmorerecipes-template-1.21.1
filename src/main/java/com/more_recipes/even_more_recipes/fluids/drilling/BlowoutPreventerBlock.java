package com.more_recipes.even_more_recipes.fluids.drilling;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;

/** The Blowout Preventer: set beside a Wellhead, it shuts the well in when the bit breaks into a deep reservoir. */
public class BlowoutPreventerBlock extends Block {

    public BlowoutPreventerBlock(Properties properties) {
        super(properties);
    }

    /** True if a Blowout Preventer stands on one of the four sides of the Wellhead. */
    public static boolean beside(BlockGetter level, BlockPos wellhead) {
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (level.getBlockState(wellhead.relative(side)).getBlock() instanceof BlowoutPreventerBlock)
                return true;
        }
        return false;
    }
}
