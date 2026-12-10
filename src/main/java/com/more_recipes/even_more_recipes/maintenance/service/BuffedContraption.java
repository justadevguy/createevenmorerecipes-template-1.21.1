package com.more_recipes.even_more_recipes.maintenance.service;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.maintenance.BuffChannel;
import com.more_recipes.even_more_recipes.maintenance.BuffGrade;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.simibubi.create.content.contraptions.Contraption;

import net.minecraft.world.level.Level;

/**
 * Added to Create's {@code Contraption} by {@code ContraptionBuffMixin}: the Cooling and Cutting Fluid a mounted
 * Service Bay last gave the contraption and until when (server only, never saved: the bay tops it up within a second).
 * Its Drills and Saws break blocks x the Cooling grade and x{@link MachineBuffs#CUTTING_SPEED} with Cutting Fluid,
 * together with Lubrication at most x{@link MachineBuffs#BASE_CAP} ({@code BlockBreakingMovementLubricationMixin}).
 */
public interface BuffedContraption {

    @Nullable BuffGrade createevenmorerecipes$buffGrade(BuffChannel channel);

    long createevenmorerecipes$buffUntil(BuffChannel channel);

    void createevenmorerecipes$setBuff(BuffChannel channel, @Nullable BuffGrade grade, long until);

    static @Nullable BuffGrade active(@Nullable Contraption contraption, @Nullable Level level, BuffChannel channel) {
        if (!(contraption instanceof BuffedContraption buffed) || level == null)
            return null;
        BuffGrade grade = buffed.createevenmorerecipes$buffGrade(channel);
        return grade == null || level.getGameTime() > buffed.createevenmorerecipes$buffUntil(channel) ? null : grade;
    }

    /** The block-breaking multiplier from Cooling and Cutting Fluid (1 without). */
    static float factor(@Nullable Contraption contraption, @Nullable Level level) {
        BuffGrade cooling = active(contraption, level, BuffChannel.COOLING);
        float factor = cooling == null ? 1 : cooling.value();
        if (active(contraption, level, BuffChannel.CUTTING) != null)
            factor *= MachineBuffs.CUTTING_SPEED;
        return factor;
    }
}
