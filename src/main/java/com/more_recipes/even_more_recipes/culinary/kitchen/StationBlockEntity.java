package com.more_recipes.even_more_recipes.culinary.kitchen;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The kitchen machines that need no heat (Proofing Cabinet, Noodle Press, Plating Station): a Workshop machine with the
 * station's layout and recipe type. The more specific recipe wins ({@link Station#mostSpecificFirst}).
 * <p>
 * The <b>Butcher's Block</b> (and its Compressed / Supercompressed twins) has a filter slot on top: one cut of meat has several
 * recipes (Beef gives Ground Beef, Beef Strips or Brisket), so the filter picks the product by the recipe's first result; with
 * no filter the first recipe by id runs. (Create runs {@link #addBehaviours} before our fields exist, so the machine is told
 * apart by its block id.)
 */
public class StationBlockEntity extends WorkshopMachineBlockEntity<StandardProcessingRecipe<SingleRecipeInput>> {

    private final Station station;
    private @Nullable FilteringBehaviour filtering;

    public StationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station) {
        this(type, pos, state, station, false);
    }

    /** {@code compressed}: a Compressed twin (chat 5); a Supercompressed block builds this too and the tier is read from the block. */
    public StationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Station station, boolean compressed) {
        super(type, pos, state, compressed, compressed ? station.layout.compressed() : station.layout);
        this.station = station;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        super.addBehaviours(behaviours);
        if (BuiltInRegistries.BLOCK.getKey(getBlockState().getBlock()).getPath().endsWith("butchers_block")) {
            filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
                .forRecipes()
                .withCallback(filter -> researchSoon());
            behaviours.add(filtering);
        }
    }

    /** The filter changed: have the base look for the recipe again (an unchanged slot write marks the inputs changed). */
    private void researchSoon() {
        if (level == null || level.isClientSide || inputInv == null)
            return;
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                inputInv.setStackInSlot(slot, stack);
                return;
            }
        }
    }

    private boolean filterAllows(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        var results = recipe.getRollableResults();
        return !results.isEmpty() && filtering.test(results.get(0).getStack());
    }

    @Override
    protected boolean matches(StandardProcessingRecipe<SingleRecipeInput> recipe) {
        return filterAllows(recipe) && super.matches(recipe);
    }

    /** The product filter on top (empty when this station has none). */
    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return station.recipeType();
    }

    @Override
    protected List<RecipeHolder<StandardProcessingRecipe<SingleRecipeInput>>> recipes() {
        return Station.mostSpecificFirst(super.recipes());
    }
}
