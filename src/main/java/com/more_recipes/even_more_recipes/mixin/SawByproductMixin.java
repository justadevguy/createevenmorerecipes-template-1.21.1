package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.more_recipes.even_more_recipes.maintenance.Byproducts;
import com.simibubi.create.content.kinetics.saw.SawBlockEntity;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Maintenance Byproduct Recovery on Create's Saw: the recipe's chanced outputs are rolled with the buff. */
@Mixin(value = SawBlockEntity.class, remap = false)
public abstract class SawByproductMixin {

    @WrapOperation(method = "applyRecipe", at = @At(value = "INVOKE",
        target = "Lcom/simibubi/create/content/kinetics/saw/CuttingRecipe;rollResults(Lnet/minecraft/util/RandomSource;)Ljava/util/List;"))
    private List<ItemStack> createevenmorerecipes$byproduct(CuttingRecipe recipe, RandomSource random,
                                                            Operation<List<ItemStack>> original) {
        BlockEntity self = (BlockEntity) (Object) this;
        BlockEntity machine = self;
        if (machine == null)
            return original.call(recipe, random);
        return Byproducts.roll(recipe, random, machine);
    }
}
