package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.entity.animal.frog.Tadpole;

/** A tadpole's age is private (and it isn't an AgeableMob); Bulk Growing ages it by hand. */
@Mixin(Tadpole.class)
public interface TadpoleAccessor {

    @Accessor(value = "age", remap = false)
    int createevenmorerecipes$getAge();

    /** Sets the age, turning the tadpole into a frog once it reaches Tadpole.ticksToBeFrog. */
    @Invoker(value = "setAge", remap = false)
    void createevenmorerecipes$setAge(int age);
}
