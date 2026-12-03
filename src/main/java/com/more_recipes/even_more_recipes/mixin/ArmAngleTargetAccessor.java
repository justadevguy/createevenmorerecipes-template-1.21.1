package com.more_recipes.even_more_recipes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmAngleTarget;

/** The joint angles of a Mechanical Arm pose (package-private in Create), for the Dual Arm's second hand. */
@Mixin(value = ArmAngleTarget.class, remap = false)
public interface ArmAngleTargetAccessor {

    @Accessor("NO_TARGET")
    static ArmAngleTarget createevenmorerecipes$noTarget() {
        throw new AssertionError();
    }

    @Accessor("baseAngle")
    float createevenmorerecipes$base();

    @Accessor("lowerArmAngle")
    float createevenmorerecipes$lower();

    @Accessor("upperArmAngle")
    float createevenmorerecipes$upper();

    @Accessor("headAngle")
    float createevenmorerecipes$head();
}
