package com.more_recipes.even_more_recipes.maintenance;

import org.jetbrains.annotations.Nullable;

/**
 * Added to Create's {@code SmartBlockEntity} by {@code SmartBlockEntityBuffMixin}: the block entity's Maintenance
 * buffs (null until the first one is applied). Read and write it through {@link MachineBuffs}.
 */
public interface Buffed {

    @Nullable BuffState createevenmorerecipes$getBuffs();

    BuffState createevenmorerecipes$buffs();
}
