package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.level.block.entity.CampfireBlockEntity;

/** A campfire's per-slot cooking counters (the Bellows speeds them up). */
@Mixin(CampfireBlockEntity.class)
public interface CampfireAccessor {

    @Accessor("cookingProgress")
    int[] createevenmorerecipes$getCookingProgress();

    @Accessor("cookingTime")
    int[] createevenmorerecipes$getCookingTime();
}
