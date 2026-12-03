package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

/**
 * Deployer internals: its item handler (private in Create; the Compressed Deployer registers it as its
 * capability) and its overflow list (DeployerItemHandlerMixin puts the gun-ammo slot after it).
 */
@Mixin(DeployerBlockEntity.class)
public interface DeployerBlockEntityAccessor {

    @Accessor(value = "invHandler", remap = false)
    IItemHandlerModifiable createevenmorerecipes$getInvHandler();

    @Invoker(value = "initHandler", remap = false)
    void createevenmorerecipes$initHandler();

    @Accessor(value = "overflowItems", remap = false)
    List<ItemStack> createevenmorerecipes$getOverflowItems();
}
