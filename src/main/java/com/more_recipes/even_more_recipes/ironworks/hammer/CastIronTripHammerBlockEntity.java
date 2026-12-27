package com.more_recipes.even_more_recipes.ironworks.hammer;

import java.util.List;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.HammeringRecipe;
import com.more_recipes.even_more_recipes.workshop.trip_hammer.TripHammers;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;

/** A filter on its sides picks the product (by the recipe's first result); without one the first matching recipe runs. */
public class CastIronTripHammerBlockEntity extends WorkshopMachineBlockEntity<HammeringRecipe> {

    public static final MachineLayout LAYOUT = MachineLayout.items(1, 4).withMinRpm(16);
    public static final float SPEED_MULTIPLIER = 2.0f;

    // Not initialised here: Create runs addBehaviours from the super constructor.
    private FilteringBehaviour filtering;

    public CastIronTripHammerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state, compressed, LAYOUT);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
            .forRecipes()
            .withCallback(filter -> filterChanged());
        behaviours.add(filtering);
    }

    /** A new filter: look for the recipe again (re-storing a slot is what flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null && inputInv.getSlots() > 0)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    @Override
    protected boolean matches(HammeringRecipe recipe) {
        if (filtering != null && !filtering.getFilter().isEmpty()) {
            var results = recipe.getRollableResults();
            if (results.isEmpty() || !filtering.test(results.get(0).getStack()))
                return false;
        }
        return super.matches(recipe);
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return TripHammers.HAMMERING;
    }

    @Override
    protected float speedMultiplier() {
        return SPEED_MULTIPLIER;
    }
}
