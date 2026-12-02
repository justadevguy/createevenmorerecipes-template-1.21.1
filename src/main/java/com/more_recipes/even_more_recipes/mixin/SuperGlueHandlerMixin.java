package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.glue.SuperGlueHandler;
import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import com.tterrag.registrate.util.entry.ItemEntry;

import net.minecraft.world.item.ItemStack;

/** Glue in the off hand glues placed blocks: Create checks for Super Glue by item, so also accept Ultra Glue. */
@Mixin(SuperGlueHandler.class)
public abstract class SuperGlueHandlerMixin {

    @WrapOperation(method = "glueInOffHandAppliesOnBlockPlace",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/ItemEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"),
        remap = false)
    private static boolean createevenmorerecipes$anyGlue(ItemEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return original.call(entry, stack) || entry == AllItems.SUPER_GLUE && stack.getItem() instanceof SuperGlueItem;
    }
}
