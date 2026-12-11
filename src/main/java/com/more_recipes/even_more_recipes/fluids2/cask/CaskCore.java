package com.more_recipes.even_more_recipes.fluids2.cask;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The contents and the aging logic of a cask: two input tanks, one output tank, two item slots. The Large Cask's controller
 * owns one core with a larger capacity; its other blocks forward to it. A cask ages as many whole batches of the recipe as
 * its tanks and slots hold when it starts, locked at the start (extra fluid added later waits for the next round). Aging
 * progress is in game ticks (times the host's {@link Host#speed()}); if the contents stop matching, the run starts over.
 * A run completes only if all its output fits, otherwise the cask waits at full progress and consumes nothing.
 */
public class CaskCore {

    public static final int TANK_CAPACITY = 4000;
    public static final int INPUT_TANKS = 2;
    public static final int ITEM_SLOTS = 2;
    /** Ticks between two searches for a recipe, and between two checks that the running recipe still matches. */
    private static final int CHECK_INTERVAL = 20;

    /** What a core needs from its block entity. */
    public interface Host {
        @Nullable Level level();

        /** {@code oak}, {@code spruce}, ... */
        String wood();

        /** Aging ticks gained per game tick (1.0 for a Cask, 1.25 for the Large Cask). */
        float speed();

        /** The contents or progress changed (save, and sync soon). */
        void changed();
    }

    private final Host host;
    public final FluidTank[] inputs = new FluidTank[INPUT_TANKS];
    public final FluidTank output;
    public final ItemStackHandler items;

    private @Nullable RecipeHolder<AgingRecipe> active;
    private @Nullable ResourceLocation activeId;
    private int batches;
    private float progress;
    private int duration;
    private boolean stalled;
    private int timer;

    public CaskCore(Host host, int capacity) {
        this.host = host;
        for (int i = 0; i < INPUT_TANKS; i++)
            inputs[i] = tank(capacity);
        output = tank(capacity);
        items = new ItemStackHandler(ITEM_SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                timer = 0;
                host.changed();
            }
        };
    }

    private FluidTank tank(int capacity) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                timer = 0;
                host.changed();
            }
        };
    }

    // ---- State -----------------------------------------------------------------------------------------------------

    public int capacity() {
        return output.getCapacity();
    }

    /** Resizes the three tanks (the Large Cask grows and shrinks); what no longer fits is lost. */
    public void setCapacity(int capacity) {
        for (FluidTank tank : allTanks()) {
            tank.setCapacity(capacity);
            int overflow = tank.getFluidAmount() - capacity;
            if (overflow > 0)
                tank.drain(overflow, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    public FluidTank[] allTanks() {
        return new FluidTank[] {inputs[0], inputs[1], output};
    }

    public boolean isAging() {
        return active != null;
    }

    public boolean isStalled() {
        return stalled;
    }

    public @Nullable AgingRecipe recipe() {
        return active == null ? null : active.value();
    }

    public int batches() {
        return batches;
    }

    /** Progress of the current run, 0 to 100. */
    public int percent() {
        return active == null || duration <= 0 ? 0 : Math.min(100, (int) (progress * 100 / duration));
    }

    /** Game ticks left of the current run at the current speed. */
    public int remainingTicks() {
        if (active == null)
            return 0;
        float speed = Math.max(0.01f, host.speed());
        return Math.max(0, (int) Math.ceil((duration - progress) / speed));
    }

    public boolean isEmpty() {
        for (FluidTank tank : allTanks())
            if (!tank.isEmpty())
                return false;
        for (int slot = 0; slot < items.getSlots(); slot++)
            if (!items.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private boolean inputsEmpty() {
        for (FluidTank tank : inputs)
            if (!tank.isEmpty())
                return false;
        for (int slot = 0; slot < items.getSlots(); slot++)
            if (!items.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    // ---- Recipes ---------------------------------------------------------------------------------------------------

    private List<RecipeHolder<AgingRecipe>> recipes() {
        Level level = host.level();
        if (level == null)
            return List.of();
        List<RecipeHolder<AgingRecipe>> list = new ArrayList<>();
        for (RecipeHolder<AgingRecipe> holder : AgingRecipes.all(level))
            if (holder.value().allows(host.wood()))
                list.add(holder);
        return list;
    }

    /** True if some recipe this cask can run uses this fluid as an ingredient. */
    public boolean isRecipeFluid(FluidStack fluid) {
        if (fluid.isEmpty())
            return false;
        for (RecipeHolder<AgingRecipe> holder : recipes())
            for (SizedFluidIngredient ingredient : holder.value().getFluidIngredients())
                if (ingredient.ingredient().test(fluid))
                    return true;
        return false;
    }

    /** True if some recipe this cask can run uses this item as an ingredient. */
    public boolean isRecipeItem(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        for (RecipeHolder<AgingRecipe> holder : recipes())
            for (Ingredient ingredient : holder.value().getIngredients())
                if (ingredient.test(stack))
                    return true;
        return false;
    }

    /** The input tank each fluid ingredient of the recipe would use (each tank once), or null if one is not present. */
    private int @Nullable [] fluidPlan(AgingRecipe recipe) {
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        int[] plan = new int[wanted.size()];
        boolean[] used = new boolean[INPUT_TANKS];
        for (int i = 0; i < plan.length; i++) {
            plan[i] = -1;
            for (int t = 0; t < INPUT_TANKS && plan[i] < 0; t++) {
                FluidStack fluid = inputs[t].getFluid();
                if (!used[t] && !fluid.isEmpty() && wanted.get(i).ingredient().test(fluid)
                    && fluid.getAmount() >= wanted.get(i).amount()) {
                    plan[i] = t;
                    used[t] = true;
                }
            }
            if (plan[i] < 0)
                return null;
        }
        return plan;
    }

    /** How many whole runs of the recipe the contents hold, limited by the room in the output tank. */
    private int batchesFor(AgingRecipe recipe) {
        int[] plan = fluidPlan(recipe);
        if (plan == null)
            return 0;
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        int count = Integer.MAX_VALUE;
        for (int i = 0; i < plan.length; i++)
            count = Math.min(count, inputs[plan[i]].getFluidAmount() / Math.max(1, wanted.get(i).amount()));
        FluidStack result = recipe.result();
        if (!output.isEmpty() && !FluidStack.isSameFluidSameComponents(output.getFluid(), result))
            return 0;
        int room = output.getCapacity() - output.getFluidAmount();
        count = Math.min(count, room / Math.max(1, result.getAmount()));
        if (count <= 0)
            return 0;
        List<Ingredient> ingredients = recipe.getIngredients();
        if (ingredients.isEmpty())
            return count;
        List<Ingredient> repeated = new ArrayList<>();
        int runs = 0;
        while (runs < count) {
            repeated.addAll(ingredients);
            if (!ProcessingInputs.matches(repeated, items))
                break;
            runs++;
        }
        return runs;
    }

    // ---- Ticking ---------------------------------------------------------------------------------------------------

    /** Server tick of the owning (controller) block entity. */
    public void tick() {
        Level level = host.level();
        if (level == null || level.isClientSide)
            return;
        if (active == null) {
            if (timer-- > 0)
                return;
            timer = CHECK_INTERVAL;
            if (inputsEmpty())
                return;
            search();
            return;
        }
        if (timer-- <= 0) {
            timer = CHECK_INTERVAL;
            if (batchesFor(active.value(), true) < batches) {
                reset();
                return;
            }
        }
        if (progress < duration) {
            progress = Math.min(duration, progress + host.speed());
            if (progress < duration) {
                if (level.getGameTime() % 10 == 0)
                    host.changed();
                return;
            }
        }
        if (finish()) {
            reset();
        } else if (!stalled) {
            stalled = true;
            host.changed();
        }
    }

    /** The running recipe's check ignores the output room (it is the run's own result that fills it). */
    private int batchesFor(AgingRecipe recipe, boolean running) {
        if (!running)
            return batchesFor(recipe);
        int[] plan = fluidPlan(recipe);
        if (plan == null)
            return 0;
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        int count = Integer.MAX_VALUE;
        for (int i = 0; i < plan.length; i++)
            count = Math.min(count, inputs[plan[i]].getFluidAmount() / Math.max(1, wanted.get(i).amount()));
        if (count < batches)
            return 0;
        List<Ingredient> repeated = new ArrayList<>();
        for (int i = 0; i < batches; i++)
            repeated.addAll(recipe.getIngredients());
        return ProcessingInputs.matches(repeated, items) ? count : 0;
    }

    private void search() {
        for (RecipeHolder<AgingRecipe> holder : recipes()) {
            int runs = batchesFor(holder.value());
            if (runs <= 0)
                continue;
            active = holder;
            activeId = holder.id();
            batches = runs;
            progress = 0;
            duration = holder.value().ticks();
            stalled = false;
            timer = CHECK_INTERVAL;
            host.changed();
            return;
        }
    }

    private void reset() {
        active = null;
        activeId = null;
        batches = 0;
        progress = 0;
        duration = 0;
        stalled = false;
        timer = 0;
        host.changed();
    }

    private boolean finish() {
        AgingRecipe recipe = active.value();
        int[] plan = fluidPlan(recipe);
        if (plan == null)
            return false;
        FluidStack result = recipe.result().copy();
        result.setAmount(result.getAmount() * batches);
        if (!output.isEmpty() && !FluidStack.isSameFluidSameComponents(output.getFluid(), result))
            return false;
        if (output.getFluidAmount() + result.getAmount() > output.getCapacity())
            return false;
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        List<Ingredient> repeated = new ArrayList<>();
        for (int i = 0; i < batches; i++)
            repeated.addAll(recipe.getIngredients());
        if (!ProcessingInputs.matches(repeated, items))
            return false;
        for (int i = 0; i < plan.length; i++)
            if (inputs[plan[i]].getFluidAmount() < wanted.get(i).amount() * batches)
                return false;
        for (int i = 0; i < plan.length; i++)
            inputs[plan[i]].drain(wanted.get(i).amount() * batches, IFluidHandler.FluidAction.EXECUTE);
        ProcessingInputs.consume(repeated, items);
        output.fill(result, IFluidHandler.FluidAction.EXECUTE);
        return true;
    }

    // ---- Merging (Large Cask) --------------------------------------------------------------------------------------

    /**
     * Moves everything of another core into this one, ignoring this core's capacity (it is trimmed when the multiblock
     * has settled). Fluids that do not merge with what is here are lost; items that do not fit are returned.
     */
    public List<ItemStack> absorb(CaskCore other) {
        FluidTank[] mine = allTanks();
        FluidTank[] theirs = other.allTanks();
        for (int i = 0; i < mine.length; i++) {
            FluidStack in = theirs[i].getFluid();
            if (in.isEmpty())
                continue;
            FluidStack here = mine[i].getFluid();
            if (here.isEmpty())
                mine[i].setFluid(in.copy());
            else if (FluidStack.isSameFluidSameComponents(here, in))
                mine[i].setFluid(here.copyWithAmount(here.getAmount() + in.getAmount()));
            theirs[i].setFluid(FluidStack.EMPTY);
        }
        List<ItemStack> left = new ArrayList<>();
        for (int slot = 0; slot < other.items.getSlots(); slot++) {
            ItemStack stack = other.items.getStackInSlot(slot).copy();
            other.items.setStackInSlot(slot, ItemStack.EMPTY);
            for (int own = 0; own < items.getSlots() && !stack.isEmpty(); own++)
                stack = items.insertItem(own, stack, false);
            if (!stack.isEmpty())
                left.add(stack);
        }
        other.reset();
        reset();
        return left;
    }

    // ---- Persistence -----------------------------------------------------------------------------------------------

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        for (int i = 0; i < INPUT_TANKS; i++)
            tag.put("Input" + i, inputs[i].writeToNBT(registries, new CompoundTag()));
        tag.put("Output", output.writeToNBT(registries, new CompoundTag()));
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Capacity", capacity());
        if (active != null) {
            tag.putString("Recipe", activeId.toString());
            tag.putInt("Batches", batches);
            tag.putFloat("Progress", progress);
            tag.putInt("Duration", duration);
            tag.putBoolean("Stalled", stalled);
        }
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        int capacity = tag.contains("Capacity") ? tag.getInt("Capacity") : capacity();
        for (FluidTank tank : allTanks())
            tank.setCapacity(Math.max(1, capacity));
        for (int i = 0; i < INPUT_TANKS; i++)
            inputs[i].readFromNBT(registries, tag.getCompound("Input" + i));
        output.readFromNBT(registries, tag.getCompound("Output"));
        items.deserializeNBT(registries, tag.getCompound("Items"));
        active = null;
        activeId = null;
        if (tag.contains("Recipe")) {
            activeId = ResourceLocation.tryParse(tag.getString("Recipe"));
            batches = tag.getInt("Batches");
            progress = tag.getFloat("Progress");
            duration = tag.getInt("Duration");
            stalled = tag.getBoolean("Stalled");
            // the holder is resolved on the first tick (the level is not there while loading)
            pendingRestore = true;
        } else {
            batches = 0;
            progress = 0;
            duration = 0;
            stalled = false;
        }
        timer = 0;
    }

    private boolean pendingRestore;

    /** Resolves the recipe of a loaded run; call on the first tick. Drops the run if the recipe is gone. */
    public void restore() {
        if (!pendingRestore)
            return;
        pendingRestore = false;
        Level level = host.level();
        if (level == null || activeId == null)
            return;
        for (RecipeHolder<AgingRecipe> holder : AgingRecipes.all(level))
            if (holder.id().equals(activeId)) {
                active = holder;
                return;
            }
        activeId = null;
        batches = 0;
        progress = 0;
        duration = 0;
    }
}
