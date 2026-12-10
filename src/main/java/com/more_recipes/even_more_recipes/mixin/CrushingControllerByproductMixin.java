package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.maintenance.Byproducts;
import com.simibubi.create.content.kinetics.crusher.CrushingWheelControllerBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Maintenance Byproduct Recovery on Create's CrushingController: the recipe's chanced outputs are rolled with the buff. */
@Mixin(value = CrushingWheelControllerBlockEntity.class, remap = false)
public abstract class CrushingControllerByproductMixin {

    @WrapOperation(method = "applyRecipe", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/processing/recipe/StandardProcessingRecipe;rollResults(Lnet/minecraft/util/RandomSource;)Ljava/util/List;"))
    private List<ItemStack> createevenmorerecipes$byproduct(StandardProcessingRecipe<?> recipe, RandomSource random,
                                                            Operation<List<ItemStack>> original) {
        BlockEntity self = (BlockEntity) (Object) this;
        BlockEntity machine = self.getLevel() == null ? null : Byproducts.bestNeighbour(self.getLevel(), self.getBlockPos());
        if (machine == null)
            return original.call(recipe, random);
        return Byproducts.roll(recipe, random, machine);
    }
}
