package com.more_recipes.even_more_recipes.fluids3.decor;

import net.minecraft.world.level.block.LeverBlock;

/**
 * The Valve Wheel: a {@link LeverBlock} with a pipe valve's hand wheel for a model. Turn it (right-click) to give a redstone
 * signal to the block it is fixed to, e.g. an open or shut Fluid Valve controller. All behaviour is the lever's.
 */
public class ValveWheelBlock extends LeverBlock {

    public ValveWheelBlock(Properties properties) {
        super(properties);
    }
}
