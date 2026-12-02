package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.compressed_kinetics.crusher.CompressedCrushingWheelControllerBlockEntity;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/** Compressed Crushing Wheels roll each crushed item's bonus outputs with better chances. */
@Mixin(CrushingWheelControllerBlockEntity.class)
public abstract class CrushingWheelControllerBlockEntityMixin {

    @WrapOperation(method = "applyRecipe",
        at = @At(value = "INVOKE",
            target = "Lcom/simibubi/create/content/processing/recipe/StandardProcessingRecipe;rollResults(Lnet/minecraft/util/RandomSource;)Ljava/util/List;"),
        remap = false)
    private List<ItemStack> createevenmorerecipes$boostedRoll(StandardProcessingRecipe<?> recipe, RandomSource random,
                                                              Operation<List<ItemStack>> original) {
        if ((Object) this instanceof CompressedCrushingWheelControllerBlockEntity)
            return recipe.rollResults(CompressedCrushingWheelControllerBlockEntity.boostChances(recipe.getRollableResults()), random);
        return original.call(recipe, random);
    }
}
