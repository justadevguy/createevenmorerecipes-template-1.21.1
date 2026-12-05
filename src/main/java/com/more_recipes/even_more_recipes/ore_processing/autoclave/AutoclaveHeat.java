package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import com.more_recipes.even_more_recipes.extreme_burner.ExtremeBlazeBurnerBlock;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.world.level.block.state.BlockState;

/**
 * The heat under an Autoclave: Create's heat level of the block below (as a Basin reads it) and whether that block
 * is an Ultra-heated Extreme Blaze Burner. Create's {@link HeatLevel} has no Ultra, so it is a flag here.
 */
public record AutoclaveHeat(HeatLevel level, boolean ultra) {

    public static final AutoclaveHeat NONE = new AutoclaveHeat(HeatLevel.NONE, false);

    public static AutoclaveHeat of(BlockState below) {
        HeatLevel level = BasinBlockEntity.getHeatLevelOf(below);
        return new AutoclaveHeat(level, level == HeatLevel.SEETHING && ExtremeBlazeBurnerBlock.isUltra(below));
    }

    /** True if this heat meets Create's condition (Ultra counts as superheated). */
    public boolean satisfies(HeatCondition condition) {
        return condition.testBlazeBurner(level);
    }

    /** Lang key suffix for the goggles line. */
    public String key() {
        if (ultra)
            return "ultra";
        if (level == HeatLevel.SEETHING)
            return "superheated";
        return satisfies(HeatCondition.HEATED) ? "heated" : "none";
    }
}
