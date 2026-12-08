package com.more_recipes.even_more_recipes.workshop.loom;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The Mechanical Loom: weaves string, wool and a few other things into textiles. Nine input slots, a 1000 mB input tank
 * that takes only fluids a recipe uses (Plant Oil, for waterproofing), a 9 slot output buffer. Many recipes use the same
 * inputs (3 String is Canvas, 4 String is Netting or Rope), so the filter slot on top picks the product; with an empty
 * filter the recipe with the most ingredients that the inputs satisfy runs (ties by recipe id).
 */
public class LoomBlockEntity extends WorkshopMachineBlockEntity<WeavingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 4;
    public static final MachineLayout LAYOUT = MachineLayout.items(9, 9).withInputTank(1000);

    /** Recipes in the order the loom tries them, for one recipe manager (static: the same for every loom). */
    private record Sorted(RecipeManager manager, List<RecipeHolder<WeavingRecipe>> recipes) {}

    private static volatile @Nullable Sorted sorted;

    // No initialiser: addBehaviours runs inside the super constructor.
    private FilteringBehaviour filtering;

    public LoomBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    /** Organic: the Verdant Tuning Crystal boosts its chanced outputs. */
    @Override
    protected boolean organic() {
        return true;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Looms.WEAVING;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP))
            .withCallback(filter -> filterChanged());
        behaviours.add(filtering);
        super.addBehaviours(behaviours);
    }

    /** A new filter: forget the current recipe and search again (re-storing a slot is what flags the inputs as changed). */
    private void filterChanged() {
        currentRecipe = null;
        progress = 0;
        if (inputInv != null && inputInv.getSlots() > 0)
            inputInv.setStackInSlot(0, inputInv.getStackInSlot(0));
    }

    public ItemStack filter() {
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    @Override
    protected boolean matches(WeavingRecipe recipe) {
        return makesFilter(recipe) && super.matches(recipe);
    }

    /** True if the filter is empty or some item the recipe can make passes it. */
    private boolean makesFilter(WeavingRecipe recipe) {
        if (filtering == null || filtering.getFilter().isEmpty())
            return true;
        for (ProcessingOutput output : recipe.getRollableResults())
            if (filtering.test(output.getStack()))
                return true;
        return false;
    }

    /** The loom's recipes: most ingredients first, then by id. */
    @Override
    protected List<RecipeHolder<WeavingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = sorted;
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<WeavingRecipe>> all = new ArrayList<>(super.recipes());
            all.sort(Comparator
                .comparingInt((RecipeHolder<WeavingRecipe> holder) -> -(holder.value().getIngredients().size()
                    + holder.value().getFluidIngredients().size()))
                .thenComparing(holder -> holder.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            sorted = cached;
        }
        return cached.recipes();
    }

    /** The goggles also say what the loom is set to make. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        ItemStack filter = filter();
        tooltip.add(Component.literal("    ").append(filter.isEmpty()
            ? Component.translatable("createevenmorerecipes.loom.any").withStyle(ChatFormatting.GRAY)
            : Component.translatable("createevenmorerecipes.loom.making", filter.getHoverName()).withStyle(ChatFormatting.AQUA)));
        return true;
    }
}
