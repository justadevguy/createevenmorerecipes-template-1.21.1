package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import com.simibubi.create.content.kinetics.deployer.DeployerBlockEntity;

import net.neoforged.neoforge.items.IItemHandlerModifiable;

/** The deployer's item handler (private in Create); the Compressed Deployer registers it as its capability. */
@Mixin(DeployerBlockEntity.class)
public interface DeployerBlockEntityAccessor {

    @Accessor(value = "invHandler", remap = false)
    IItemHandlerModifiable createevenmorerecipes$getInvHandler();

    @Invoker(value = "initHandler", remap = false)
    void createevenmorerecipes$initHandler();
}
