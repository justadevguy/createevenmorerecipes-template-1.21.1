package com.more_recipes.even_more_recipes.fluidindustry.heat;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/** A heat loop block that Slag Wool Lagging can be wrapped around. */
public abstract class LoopBlock extends Block implements com.simibubi.create.content.equipment.wrench.IWrenchable {

    public static final BooleanProperty LAGGED = BooleanProperty.create("lagged");

    protected LoopBlock(Properties properties) {
        super(properties);
    }
}
