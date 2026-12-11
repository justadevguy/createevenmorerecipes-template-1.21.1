package com.more_recipes.even_more_recipes.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.lubrication.contraption.LubricatedContraption;
import com.simibubi.create.content.contraptions.Contraption;

/** Lubrication: a contraption remembers what a mounted Drip Oiler gave it ({@link LubricatedContraption}). */
@Mixin(value = Contraption.class, remap = false)
public abstract class ContraptionLubricationMixin implements LubricatedContraption {

    @Unique
    private @Nullable Lubricant createevenmorerecipes$lubricant;
    @Unique
    private long createevenmorerecipes$lubricatedUntil;

    @Override
    public @Nullable Lubricant createevenmorerecipes$getLubricant() {
        return createevenmorerecipes$lubricant;
    }

    @Override
    public long createevenmorerecipes$getLubricatedUntil() {
        return createevenmorerecipes$lubricatedUntil;
    }

    @Override
    public void createevenmorerecipes$setLubrication(@Nullable Lubricant lubricant, long until) {
        createevenmorerecipes$lubricant = lubricant;
        createevenmorerecipes$lubricatedUntil = until;
    }
}
