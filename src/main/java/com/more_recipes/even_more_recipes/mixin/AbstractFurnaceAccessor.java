package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;

/** The package-private burn and cook counters of vanilla furnaces, smokers and blast furnaces (the Bellows speeds them up). */
@Mixin(AbstractFurnaceBlockEntity.class)
public interface AbstractFurnaceAccessor {

    @Accessor("litTime")
    int createevenmorerecipes$getLitTime();

    @Accessor("litTime")
    void createevenmorerecipes$setLitTime(int ticks);

    @Accessor("litDuration")
    int createevenmorerecipes$getLitDuration();

    @Accessor("litDuration")
    void createevenmorerecipes$setLitDuration(int ticks);

    @Accessor("cookingProgress")
    int createevenmorerecipes$getCookingProgress();

    @Accessor("cookingProgress")
    void createevenmorerecipes$setCookingProgress(int ticks);

    @Accessor("cookingTotalTime")
    int createevenmorerecipes$getCookingTotalTime();

    @Accessor("recipeType")
    RecipeType<? extends AbstractCookingRecipe> createevenmorerecipes$getRecipeType();
}
