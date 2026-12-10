package com.more_recipes.even_more_recipes.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.service.BuffedContraption;
import com.simibubi.create.content.contraptions.Contraption;

/** Maintenance: a contraption remembers the Cooling and Cutting Fluid a mounted Service Bay gave it. */
@Mixin(value = Contraption.class, remap = false)
public abstract class ContraptionBuffMixin implements BuffedContraption {

    @Unique
    private @Nullable BuffGrade createevenmorerecipes$cooling;
    @Unique
    private long createevenmorerecipes$coolingUntil;
    @Unique
    private @Nullable BuffGrade createevenmorerecipes$cutting;
    @Unique
    private long createevenmorerecipes$cuttingUntil;

    @Override
    public @Nullable BuffGrade createevenmorerecipes$buffGrade(BuffChannel channel) {
        return channel == BuffChannel.COOLING ? createevenmorerecipes$cooling
            : channel == BuffChannel.CUTTING ? createevenmorerecipes$cutting : null;
    }

    @Override
    public long createevenmorerecipes$buffUntil(BuffChannel channel) {
        return channel == BuffChannel.COOLING ? createevenmorerecipes$coolingUntil
            : channel == BuffChannel.CUTTING ? createevenmorerecipes$cuttingUntil : 0;
    }

    @Override
    public void createevenmorerecipes$setBuff(BuffChannel channel, @Nullable BuffGrade grade, long until) {
        if (channel == BuffChannel.COOLING) {
            createevenmorerecipes$cooling = grade;
            createevenmorerecipes$coolingUntil = until;
        } else if (channel == BuffChannel.CUTTING) {
            createevenmorerecipes$cutting = grade;
            createevenmorerecipes$cuttingUntil = until;
        }
    }
}
