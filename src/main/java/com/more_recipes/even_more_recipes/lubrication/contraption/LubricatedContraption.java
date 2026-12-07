package com.more_recipes.even_more_recipes.lubrication.contraption;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.simibubi.create.content.contraptions.Contraption;

import net.minecraft.world.level.Level;

/**
 * Added to Create's {@code Contraption} by {@code ContraptionLubricationMixin}: the lubricant a mounted Drip Oiler last
 * gave the contraption and the game time it lasts until (server side only; never saved: a mounted oiler tops it up
 * again within a second). While it lasts, the contraption's Drills and Saws break blocks
 * {@link Lubricant#speed()} times as fast ({@code BlockBreakingMovementLubricationMixin}).
 */
public interface LubricatedContraption {

    @Nullable Lubricant createevenmorerecipes$getLubricant();

    long createevenmorerecipes$getLubricatedUntil();

    void createevenmorerecipes$setLubrication(@Nullable Lubricant lubricant, long until);

    /** The active lubricant of {@code contraption} in {@code level}, or null. */
    static @Nullable Lubricant active(@Nullable Contraption contraption, @Nullable Level level) {
        if (!(contraption instanceof LubricatedContraption lubricated) || level == null)
            return null;
        Lubricant lubricant = lubricated.createevenmorerecipes$getLubricant();
        return lubricant == null || level.getGameTime() > lubricated.createevenmorerecipes$getLubricatedUntil()
            ? null : lubricant;
    }
}
