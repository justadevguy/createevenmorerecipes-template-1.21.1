package com.more_recipes.even_more_recipes.fluids2.molder;

import com.more_recipes.even_more_recipes.fluids2.brewing.BrewingRecipe;
import com.more_recipes.even_more_recipes.fluids2.brewing.KettleBlockEntity;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import java.util.List;

/**
 * The Injection Molder: a {@link KettleBlockEntity} without a burner (the melt is already hot) that runs the
 * {@code injection_molding} recipes: a molten plastic from a pipe plus a Mould item in an input slot -> a part in the
 * output buffer. Two input slots (a mould and a second item), the moulds are not used up. 16 SU per RPM, 10 s default
 * at 64 RPM. See {@link MoldingRecipe}.
 */
public class MolderBlockEntity extends KettleBlockEntity {

    public static final int DEFAULT_TIME = 200;
    public static final int INPUT_SLOTS = 2;
    public static final int OUTPUT_SLOTS = 4;

    public MolderBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, INPUT_SLOTS, OUTPUT_SLOTS);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Molding.MOLDING;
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
    protected void consume(BrewingRecipe recipe) {
        consumeKeepingMoulds(this, recipe);
    }

    /** Fluids and every item but the moulds. Shared with the Parallel / Routed lanes. */
    static void consumeKeepingMoulds(KettleBlockEntity machine, BrewingRecipe recipe) {
        int[] plan = machine.fluidPlan(recipe);
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        if (plan != null)
            for (int i = 0; i < plan.length; i++)
                machine.inputs[plan[i]].drain(wanted.get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
        ProcessingInputs.consume(
            recipe instanceof MoldingRecipe molding ? molding.consumedIngredients() : recipe.getIngredients(),
            machine.inputInv);
    }
}
