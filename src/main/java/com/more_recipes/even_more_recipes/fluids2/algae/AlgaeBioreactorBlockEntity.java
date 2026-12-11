package com.more_recipes.even_more_recipes.fluids2.algae;

import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Algae Bioreactor (recipe type {@code createevenmorerecipes:algae_growing}): a non-kinetic, unheated Kettle with three
 * input tanks (Water, Carbon Dioxide, NPK Solution) that only grows algae while it has light: open sky by day, or an
 * adjacent block that gives light level 12 or more (a lit Discharge Lamp, Glowstone, a Sea Lantern, a Shroomlight). It runs
 * at the 64 RPM reference speed (60 s a run); the Compressed one is 4x faster.
 */
public class AlgaeBioreactorBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 1200;
    public static final int LIGHT_LEVEL = 12;

    private boolean lit;
    private boolean scanned;

    public AlgaeBioreactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, 1, 1);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Algae.ALGAE_GROWING;
    }

    @Override
    protected boolean needsRotation() {
        return false;
    }

    @Override
    protected boolean usesHeat() {
        return false;
    }

    @Override
    protected int inputTankCount() {
        return 3;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }

    @Override
    protected boolean conditionOk(BrewingRecipe recipe) {
        if (!scanned && level != null) {
            lit = hasLight(level, worldPosition);
            scanned = true;
        }
        return lit;
    }

    @Override
    protected String conditionKey() {
        return "createevenmorerecipes.algae.needs_light";
    }

    /** Looks again every 10 ticks (the lazy tick), never per tick. */
    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            lit = hasLight(level, worldPosition);
    }

    public static boolean hasLight(Level level, BlockPos pos) {
        if (level.isDay() && level.canSeeSky(pos.above()))
            return true;
        for (Direction side : Direction.values())
            if (level.getBlockState(pos.relative(side)).getLightEmission(level, pos.relative(side)) >= LIGHT_LEVEL)
                return true;
        return false;
    }
}
