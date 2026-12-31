package com.more_recipes.even_more_recipes.workshop.gravel;

import java.util.List;

import com.more_recipes.even_more_recipes.workshop.loom.WeavingRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Rock Breaker: 1 input and 4 output slots, 8 SU per RPM. Breaks a stone into its own gravel. The filter limits what it
 * takes (matching the stone or the gravel); it never changes what a stone becomes.
 */
public class RockBreakerBlockEntity extends WorkshopMachineBlockEntity<WeavingRecipe> {

    public static final double STRESS_IMPACT = 8;
    public static final MachineLayout LAYOUT = MachineLayout.items(1, 4);

    // No initialiser: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;

    public RockBreakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this,
            new CenteredSideValueBoxTransform((state, side) -> side.getAxis().isHorizontal()))
            .withCallback(filter -> filterChanged());
        behaviours.add(filtering);
        super.addBehaviours(behaviours);
    }

    /** A new filter: search again (re-storing a slot is what flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return GravelSupply.ROCK_BREAKING;
    }

    private boolean passes(WeavingRecipe recipe, ItemStack stone) {
        if (filtering == null || filtering.getFilter().isEmpty() || filtering.test(stone))
            return true;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (filtering.test(output.getStack()))
                return true;
        return false;
    }

    @Override
    protected boolean matches(WeavingRecipe recipe) {
        return super.matches(recipe) && passes(recipe, inputInv.getStackInSlot(0));
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        for (RecipeHolder<WeavingRecipe> holder : recipes())
            if (holder.value().getIngredients().get(0).test(stack) && passes(holder.value(), stack))
                return true;
        return false;
    }

    @Override
    protected void onRunsCompleted(WeavingRecipe recipe, int runs) {
        if (level != null)
            machineSound(SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.5f, 0.8f + level.random.nextFloat() * 0.3f);
    }
}
