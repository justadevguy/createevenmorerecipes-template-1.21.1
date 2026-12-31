package com.more_recipes.even_more_recipes.util.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * The JEI category of a recipe type without a category class: inputs on the left, the machine in the middle, results with their
 * odds on the right, heat, and whatever the recipe needs besides. Declare it beside the recipe type, in any class that loads
 * with the mod; {@code compat/jei/ViewCategory} draws it. Title: lang key {@code createevenmorerecipes.recipe.<name>}.
 * <pre>{@code
 * RecipeViews.add(StampingRecipe.class, STAMPING, "stamping", STAMPING_PRESS::get, ROUTED_STAMPING_PRESS::get)
 *     .needs(recipe -> diesOf(recipe.die()), "createevenmorerecipes.recipe.stamping.die")
 *     .note(recipe -> Component.translatable("createevenmorerecipes.recipe.stamping.strikes", recipe.strikes()));
 * }</pre>
 * A recipe that is no {@code ProcessingRecipe} also gives {@link View#shows}. Machines of the machine kit need none of this.
 */
public final class RecipeViews {

    private static final List<View<?>> ALL = new ArrayList<>();

    private RecipeViews() {}

    /** What one recipe takes and gives: one stack list (with its count) per input slot. */
    public record Contents(List<List<ItemStack>> inputs, List<SizedFluidIngredient> fluidInputs, List<ProcessingOutput> outputs,
                           List<FluidStack> fluidOutputs, HeatCondition heat) {}

    /** An extra slot that is not used up (a die, a mesh, a mould), with the lang key of its tooltip. */
    public record Needed<R>(Function<R, List<ItemStack>> stacks, String tooltip) {}

    public static final class View<R extends Recipe<?>> {
        private final Class<R> recipeClass;
        private final IRecipeTypeInfo type;
        private final String name;
        private final List<Supplier<? extends Block>> machines;
        private final List<Needed<R>> needed = new ArrayList<>();
        private final List<Function<R, Component>> notes = new ArrayList<>();
        private Function<R, Contents> contents;
        private boolean time;

        private View(Class<R> recipeClass, IRecipeTypeInfo type, String name, List<Supplier<? extends Block>> machines) {
            this.recipeClass = recipeClass;
            this.type = type;
            this.name = name;
            this.machines = machines;
        }

        public View<R> needs(Function<R, List<ItemStack>> stacks, String tooltipKey) {
            needed.add(new Needed<>(stacks, tooltipKey));
            return this;
        }

        /** One line of text under the recipe; null shows nothing. At most two. */
        public View<R> note(Function<R, Component> text) {
            notes.add(text);
            return this;
        }

        /** Shows the processing time at 16 RPM (ProcessingRecipes that set one). */
        public View<R> time() {
            time = true;
            return this;
        }

        /** For recipes that are no ProcessingRecipe, or to show them differently. */
        public View<R> shows(Function<R, Contents> contents) {
            this.contents = contents;
            return this;
        }

        public Class<R> recipeClass() {
            return recipeClass;
        }

        public IRecipeTypeInfo type() {
            return type;
        }

        public String name() {
            return name;
        }

        public List<Supplier<? extends Block>> machines() {
            return machines;
        }

        public List<Needed<R>> needed() {
            return needed;
        }

        public List<Function<R, Component>> notes() {
            return notes;
        }

        public boolean timed() {
            return time;
        }

        public @Nullable Function<R, Contents> contents() {
            return contents;
        }

        /** The default reading of a ProcessingRecipe: equal ingredients share a slot and show their count. */
        public Contents read(R recipe) {
            if (contents != null)
                return contents.apply(recipe);
            if (!(recipe instanceof ProcessingRecipe<?, ?> processing))
                throw new IllegalStateException("JEI view " + name + ": give .shows(...) for " + recipe.getClass().getName());
            List<List<ItemStack>> inputs = new ArrayList<>();
            for (var ingredient : processing.getIngredients()) {
                List<ItemStack> stacks = List.of(ingredient.getItems());
                if (stacks.isEmpty())
                    continue;
                boolean joined = false;
                for (List<ItemStack> slot : inputs)
                    if (slot.size() == stacks.size() && ItemStack.isSameItem(slot.get(0), stacks.get(0))) {
                        slot.forEach(stack -> stack.grow(1));
                        joined = true;
                        break;
                    }
                if (!joined)
                    inputs.add(new ArrayList<>(stacks.stream().map(stack -> stack.copyWithCount(1)).toList()));
            }
            return new Contents(inputs, processing.getFluidIngredients(), processing.getRollableResults(),
                processing.getFluidResults(), processing.getRequiredHeat());
        }
    }

    /** {@code machines}: the first is drawn and gives the icon; all are catalysts. */
    @SafeVarargs
    public static <R extends Recipe<?>> View<R> add(Class<R> recipeClass, IRecipeTypeInfo type, String name,
                                                   Supplier<? extends Block>... machines) {
        if (machines.length == 0)
            throw new IllegalArgumentException("JEI view " + name + " needs a machine");
        View<R> view = new View<>(recipeClass, type, name, List.of(machines));
        ALL.add(view);
        return view;
    }

    public static List<View<?>> all() {
        return Collections.unmodifiableList(ALL);
    }
}
