package com.more_recipes.even_more_recipes.lubrication;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * For a block entity that is part of a bigger machine (a Parallel machine's lane, a multiblock's side part): lubricating
 * it lubricates {@link #lubricationTarget()} instead. {@link Lubrications#resolve} follows it.
 */
public interface LubricationProxy {

    /** The block entity that does the work, or null when there is none right now. */
    @Nullable BlockEntity lubricationTarget();
}
