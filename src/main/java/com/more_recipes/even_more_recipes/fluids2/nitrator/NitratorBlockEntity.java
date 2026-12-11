package com.more_recipes.even_more_recipes.fluids2.nitrator;

import com.more_recipes.even_more_recipes.fluids.cold.ColdDemander;
import com.more_recipes.even_more_recipes.fluids.cold.ColdLevel;
import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Nitrator: a Brewing Kettle without a burner and with three input tanks (recipe type
 * {@code createevenmorerecipes:nitrating}: Glycerin + Nitric + Sulfuric Acid, ...). It only runs with a CHILLED or colder
 * Cold Plate beside it (a {@link ColdDemander}: the plate drains its fluid while the Nitrator wants cold), else "Too
 * warm". 16 RPM minimum, 8 SU per RPM, 30 s at 64 RPM unless a recipe says otherwise.
 */
public class NitratorBlockEntity extends KettleBlockEntity implements ColdDemander {

    public static final int DEFAULT_TIME = 600;

    private ColdLevel cold = ColdLevel.NONE;
    private boolean coldScanned;

    public NitratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, 1, 2);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Nitrating.NITRATING;
    }

    @Override
    protected boolean usesHeat() {
        return false;
    }

    @Override
    protected int defaultTime() {
        return DEFAULT_TIME;
    }

    @Override
    protected int inputTankCount() {
        return 3;
    }

    @Override
    protected boolean conditionOk(BrewingRecipe recipe) {
        if (!coldScanned && level != null) {
            cold = ColdLevel.around(level, worldPosition);
            coldScanned = true;
        }
        return cold.satisfies(ColdLevel.CHILLED);
    }

    /** Looks at the neighbouring plates again every 10 ticks (the lazy tick), never per tick. */
    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            cold = ColdLevel.around(level, worldPosition);
    }

    /** Wants a chilled plate while it has a recipe it could run. */
    @Override
    public ColdLevel coldDemand() {
        return activeRecipe() != null && state() != State.STALLED ? ColdLevel.CHILLED : ColdLevel.NONE;
    }
}
