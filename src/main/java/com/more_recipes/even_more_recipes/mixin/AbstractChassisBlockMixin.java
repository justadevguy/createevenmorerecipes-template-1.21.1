package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.contraptions.chassis.AbstractChassisBlock;
import com.simibubi.create.content.contraptions.glue.SuperGlueItem;
import com.tterrag.registrate.util.entry.ItemEntry;

import net.minecraft.world.item.ItemStack;

/** Chassis sides turn sticky with slime balls or Super Glue (checked by item): also accept Ultra Glue. */
@Mixin(AbstractChassisBlock.class)
public abstract class AbstractChassisBlockMixin {

    @WrapOperation(method = "useItemOn",
        at = @At(value = "INVOKE",
            target = "Lcom/tterrag/registrate/util/entry/ItemEntry;isIn(Lnet/minecraft/world/item/ItemStack;)Z"),
        remap = false)
    private boolean createevenmorerecipes$anyGlue(ItemEntry<?> entry, ItemStack stack, Operation<Boolean> original) {
        return original.call(entry, stack) || entry == AllItems.SUPER_GLUE && stack.getItem() instanceof SuperGlueItem;
    }
}
