package com.more_recipes.even_more_recipes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;

/** Package-private Mechanical Arm state that the Dual Arm's second hand shares (points) or avoids (hand A's target). */
@Mixin(value = ArmBlockEntity.class, remap = false)
public interface ArmBlockEntityAccessor {

    @Accessor("inputs")
    List<ArmInteractionPoint> createevenmorerecipes$inputs();

    @Accessor("outputs")
    List<ArmInteractionPoint> createevenmorerecipes$outputs();

    @Accessor("phase")
    ArmBlockEntity.Phase createevenmorerecipes$phase();

    @Accessor("chasedPointIndex")
    int createevenmorerecipes$chasedPointIndex();
}
