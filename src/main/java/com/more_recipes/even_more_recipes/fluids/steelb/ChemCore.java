package com.more_recipes.even_more_recipes.fluids.steelb;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.gasworks.pressure.PressureLevel;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.content.processing.recipe.HeatCondition;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The shared brain of the Hydrotreater, Steam Cracker, Polymerizer and Prilling Tower: two fill-only input tanks, up to
 * four drain-only output tanks, an output item buffer, an optional catalyst slot, and the cycle
 * (find recipe, wait for heat / catalyst / power, progress, complete only if EVERYTHING fits, else stall).
 * <p>
 * The block entity owns the world side (heat scan, kinetic speed, tower height) and calls {@link #tick}.
 * Pipes see tanks [0, 1] as inputs (fill only, only fluids some recipe of the kind takes) and the rest as outputs
 * (drain only). The item handler inserts into the catalyst slot (a catalyst some recipe uses) and extracts from the
 * output buffer.
 */
public final class ChemCore {

    public static final int TANK = 4000;
    public static final int IN_TANKS = 2;

    /** What the machine is doing (goggles). */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT, NEEDS_CATALYST, NEEDS_POWER, NEEDS_SEGMENT, NEEDS_PRESSURE }

    /** Size of a machine: output fluid tanks, output item slots, a catalyst slot, tank capacity. */
    public record Layout(int outTanks, int outSlots, boolean catalystSlot, int capacity) {

        /** The Supercompressed layout of a Compressed one: 2x the output slots, 4x the tank capacity. */
        public Layout supercompressed() {
            return new Layout(outTanks, outSlots * CompressionTier.SUPER_SLOT_FACTOR, catalystSlot,
                capacity * CompressionTier.SUPER_TANK_FACTOR);
        }
    }

    /** The layout of a machine block: Create-tier {@code plain}, or the Compressed / Supercompressed one (by the block). */
    public static Layout layout(boolean compressed, BlockState state, Layout plain, Layout compressedLayout) {
        CompressionTier tier = WorkshopMachines.tierOf(compressed, state);
        return tier == CompressionTier.SUPER ? compressedLayout.supercompressed() : compressed ? compressedLayout : plain;
    }

    /** Working speed factor of a machine block (1, Compressed 2, Supercompressed 3). */
    public static float speed(boolean compressed, BlockState state) {
        return WorkshopMachines.tierOf(compressed, state).speedFactor();
    }

    private record Cached(RecipeManager manager, List<RecipeHolder<ChemRecipe>> recipes) {}

    private static final Cached[] CACHE = new Cached[ChemRecipe.Kind.values().length];

    public final ChemRecipe.Kind kind;
    public final FluidTank[] in = new FluidTank[IN_TANKS];
    public final FluidTank[] out;
    public final ItemStackHandler outputInv;
    public final ItemStackHandler catalystInv;
    public final IFluidHandler fluidHandler = new Fluids();
    public final IItemHandler itemHandler = new Items();

    private final Runnable changed;
    private @Nullable Level level;
    private @Nullable ChemRecipe recipe;
    private State state = State.IDLE;
    private float progress;
    private int time;
    private boolean recheck = true;
    private long lastFind = -100;
    /** The best Pressure Booster beside the owner, looked at every 10 ticks. */
    private PressureLevel pressure = PressureLevel.NONE;
    private long lastPressureScan = -100;

    public ChemCore(ChemRecipe.Kind kind, Layout layout, Runnable changed) {
        this.kind = kind;
        this.changed = changed;
        for (int i = 0; i < IN_TANKS; i++) {
            in[i] = new FluidTank(layout.capacity(), this::takesFluid) {
                @Override
                protected void onContentsChanged() {
                    recheck = true;
                    changed.run();
                }
            };
        }
        out = new FluidTank[layout.outTanks()];
        for (int i = 0; i < out.length; i++) {
            out[i] = new FluidTank(layout.capacity()) {
                @Override
                protected void onContentsChanged() {
                    changed.run();
                }
            };
        }
        outputInv = new ItemStackHandler(layout.outSlots()) {
            @Override
            protected void onContentsChanged(int slot) {
                changed.run();
            }
        };
        catalystInv = new ItemStackHandler(layout.catalystSlot() ? 1 : 0) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isCatalyst(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                changed.run();
            }
        };
    }

    // ---- Recipes ------------------------------------------------------------------------------------------------

    private List<RecipeHolder<ChemRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        Cached cached = CACHE[kind.ordinal()];
        if (cached == null || cached.manager() != manager) {
            cached = new Cached(manager, manager.getAllRecipesFor(kind.type.<SingleRecipeInput, ChemRecipe>getType()));
            CACHE[kind.ordinal()] = cached;
        }
        return cached.recipes();
    }

    /** Tells the core which level the machine is in (call before anything that needs recipes). */
    public void bind(@Nullable Level level) {
        this.level = level;
    }

    /** The machine this core belongs to: its Cutting Fluid buff (Maintenance) slows catalyst wear. */
    private @Nullable net.minecraft.world.level.block.entity.BlockEntity owner;

    public ChemCore owner(net.minecraft.world.level.block.entity.BlockEntity owner) {
        this.owner = owner;
        return this;
    }

    private boolean takesFluid(FluidStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<ChemRecipe> holder : recipes())
            for (SizedFluidIngredient ing : holder.value().getFluidIngredients())
                if (ing.ingredient().test(stack))
                    return true;
        return false;
    }

    private boolean isCatalyst(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<ChemRecipe> holder : recipes())
            if (holder.value().catalyst() != null && holder.value().catalyst().test(stack))
                return true;
        return false;
    }

    /** The input tank index for each fluid ingredient of the recipe (distinct tanks, enough fluid), or null. */
    private int @Nullable [] match(ChemRecipe recipe) {
        List<SizedFluidIngredient> ingredients = recipe.getFluidIngredients();
        int[] picked = new int[ingredients.size()];
        boolean[] used = new boolean[IN_TANKS];
        for (int n = 0; n < picked.length; n++) {
            picked[n] = -1;
            for (int t = 0; t < IN_TANKS; t++) {
                if (!used[t] && ingredients.get(n).test(in[t].getFluid())) {
                    picked[n] = t;
                    used[t] = true;
                    break;
                }
            }
            if (picked[n] < 0)
                return null;
        }
        return picked;
    }

    private boolean catalystOk(ChemRecipe recipe) {
        return recipe.catalyst() == null
            || (catalystInv.getSlots() > 0 && recipe.catalyst().test(catalystInv.getStackInSlot(0)));
    }

    /**
     * The recipe the tanks satisfy. Among those whose heat, pressure and catalyst are in order the one needing the most
     * pressure; else the one needing the least, which then waits.
     */
    private @Nullable ChemRecipe find(AutoclaveHeat heat) {
        ChemRecipe found = null;
        boolean foundReady = false;
        for (RecipeHolder<ChemRecipe> holder : recipes()) {
            ChemRecipe candidate = holder.value();
            if (match(candidate) == null)
                continue;
            boolean ready = candidate.heatSatisfied(heat) && catalystOk(candidate) && pressure.satisfies(candidate.pressure());
            boolean better = found == null || (ready && !foundReady) || (ready == foundReady
                && (ready ? candidate.pressure().ordinal() > found.pressure().ordinal()
                    : candidate.pressure().ordinal() < found.pressure().ordinal()));
            if (better) {
                found = candidate;
                foundReady = ready;
            }
        }
        return found;
    }

    public PressureLevel pressure() {
        return pressure;
    }

    private void scanPressure(Level level) {
        long now = level.getGameTime();
        if (owner == null || now - lastPressureScan < 10)
            return;
        lastPressureScan = now;
        PressureLevel found = PressureLevel.around(level, owner.getBlockPos());
        if (found != pressure) {
            pressure = found;
            recheck = true;
            changed.run();
        }
    }

    // ---- Cycle --------------------------------------------------------------------------------------------------

    public State state() {
        return state;
    }

    public @Nullable ChemRecipe recipe() {
        return recipe;
    }

    public boolean isRunning() {
        return state == State.RUNNING;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return recipe == null || time <= 0 ? 0 : Math.min(100, (int) (progress * 100 / time));
    }

    /** Wake up and look for a recipe again (the heat changed, say). */
    public void recheck() {
        recheck = true;
    }

    /** What a Heat Exchanger below should provide. */
    public HeatCondition heatDemand() {
        if (recipe == null || state == State.STALLED)
            return HeatCondition.NONE;
        return recipe.ultra() ? HeatCondition.NONE : recipe.heat();
    }

    /**
     * One server tick.
     *
     * @param rate       progress per tick (1 = the recipe time in ticks); 0 for no power
     * @param heat       the heat under the machine ({@link AutoclaveHeat#NONE} for machines without heat)
     * @param itemScale  multiplier of the recipe's item results (Prilling Tower height), 1 normally
     * @param block      a state the machine forces (no power, no segment), or null
     */
    public void tick(Level level, float rate, AutoclaveHeat heat, int itemScale, @Nullable State block) {
        this.level = level;
        scanPressure(level);
        if (recipe != null && match(recipe) == null) {
            recipe = null;
            progress = 0;
            recheck = true;
        }
        if (recipe == null || recheck) {
            long now = level.getGameTime();
            if (recipe == null && !recheck && now - lastFind < 10) {
                setState(State.IDLE);
                return;
            }
            lastFind = now;
            recheck = false;
            ChemRecipe found = find(heat);
            if (found != recipe) {
                recipe = found;
                progress = 0;
                time = found == null ? 0 : found.time();
                changed.run();
            }
        }
        if (recipe == null) {
            setState(State.IDLE);
            return;
        }
        time = recipe.time();
        if (!recipe.heatSatisfied(heat)) {
            setState(State.NEEDS_HEAT);
            return;
        }
        if (!pressure.satisfies(recipe.pressure())) {
            setState(State.NEEDS_PRESSURE);
            return;
        }
        if (!catalystOk(recipe)) {
            setState(State.NEEDS_CATALYST);
            return;
        }
        if (block != null) {
            setState(block);
            return;
        }
        if (rate <= 0) {
            setState(State.NEEDS_POWER);
            return;
        }
        if (progress < time)
            progress = Math.min(time, progress + rate);
        if (progress < time) {
            setState(State.RUNNING);
            return;
        }
        if (complete(recipe, itemScale)) {
            progress = 0;
            setState(State.RUNNING);
            recheck = true;
        } else
            setState(State.STALLED);
    }

    private void setState(State value) {
        if (state == value)
            return;
        state = value;
        changed.run();
    }

    /** Runs the recipe once if everything fits; false (and nothing consumed) if not. */
    private boolean complete(ChemRecipe recipe, int itemScale) {
        int[] picked = match(recipe);
        if (picked == null)
            return false;
        List<ItemStack> items = new ArrayList<>();
        for (ItemStack stack : recipe.rollResults(level.random))
            items.add(stack.copyWithCount(stack.getCount() * itemScale));
        FluidStack[] fluids = route(recipe.getFluidResults());
        if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        List<SizedFluidIngredient> ingredients = recipe.getFluidIngredients();
        for (int n = 0; n < picked.length; n++)
            in[picked[n]].drain(ingredients.get(n).amount(), IFluidHandler.FluidAction.EXECUTE);
        for (int i = 0; i < out.length; i++)
            out[i].setFluid(fluids[i]);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        if (recipe.catalyst() != null) {
            ItemStack catalyst = catalystInv.getStackInSlot(0);
            int wear = level == null ? 1 : com.more_recipes.even_more_recipes.maintenance.MachineBuffs.wearDamage(owner, 1, level.random); // Maintenance Cutting Fluid
            if (catalyst.isDamageableItem() && wear > 0) {
                catalyst.setDamageValue(catalyst.getDamageValue() + wear);
                if (catalyst.getDamageValue() >= catalyst.getMaxDamage())
                    catalystInv.setStackInSlot(0, ItemStack.EMPTY);
                else
                    catalystInv.setStackInSlot(0, catalyst);
            }
        }
        changed.run();
        return true;
    }

    /** The new contents of the output tanks if the fluids all fit (a result goes where its fluid is, else into an empty tank), or null. */
    private FluidStack @Nullable [] route(List<FluidStack> results) {
        FluidStack[] tanks = new FluidStack[out.length];
        for (int i = 0; i < out.length; i++)
            tanks[i] = out[i].getFluid().copy();
        for (FluidStack result : results) {
            int target = -1;
            for (int i = 0; i < tanks.length && target < 0; i++)
                if (!tanks[i].isEmpty() && FluidStack.isSameFluidSameComponents(tanks[i], result))
                    target = i;
            for (int i = 0; i < tanks.length && target < 0; i++)
                if (tanks[i].isEmpty())
                    target = i;
            if (target < 0 || tanks[target].getAmount() + result.getAmount() > out[target].getCapacity())
                return null;
            if (tanks[target].isEmpty())
                tanks[target] = result.copy();
            else
                tanks[target].grow(result.getAmount());
        }
        return tanks;
    }

    // ---- Persistence --------------------------------------------------------------------------------------------

    public void write(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putFloat("Progress", progress);
        tag.putInt("Time", time);
        tag.putInt("State", state.ordinal());
        tag.putInt("Pressure", pressure.ordinal());
        for (int i = 0; i < IN_TANKS; i++)
            tag.put("In" + i, in[i].writeToNBT(registries, new CompoundTag()));
        for (int i = 0; i < out.length; i++)
            tag.put("Out" + i, out[i].writeToNBT(registries, new CompoundTag()));
        tag.put("Items", outputInv.serializeNBT(registries));
        tag.put("Catalyst", catalystInv.serializeNBT(registries));
    }

    public void read(CompoundTag tag, HolderLookup.Provider registries) {
        progress = tag.getFloat("Progress");
        time = tag.getInt("Time");
        State[] states = State.values();
        state = states[Math.floorMod(tag.getInt("State"), states.length)];
        pressure = PressureLevel.byOrdinal(tag.getInt("Pressure"));
        for (int i = 0; i < IN_TANKS; i++)
            in[i].readFromNBT(registries, tag.getCompound("In" + i));
        for (int i = 0; i < out.length; i++)
            out[i].readFromNBT(registries, tag.getCompound("Out" + i));
        outputInv.deserializeNBT(registries, tag.getCompound("Items"));
        catalystInv.deserializeNBT(registries, tag.getCompound("Catalyst"));
        recipe = null;
        recheck = true;
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    /** The state line and the catalyst line (the block entity adds its own heat / segment lines and the tanks). */
    public void goggles(List<Component> tooltip) {
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.chem.state",
            Component.translatable("createevenmorerecipes.chem.state." + state.name().toLowerCase()))));
        if (pressure != PressureLevel.NONE || (recipe != null && recipe.pressure() != PressureLevel.NONE))
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.chem.pressure",
                Component.translatable("createevenmorerecipes.pressure." + pressure.key()))));
        if (catalystInv.getSlots() > 0) {
            ItemStack catalyst = catalystInv.getStackInSlot(0);
            tooltip.add(Component.literal("    ").append(catalyst.isEmpty()
                ? Component.translatable("createevenmorerecipes.chem.catalyst.none")
                : Component.translatable("createevenmorerecipes.chem.catalyst", catalyst.getHoverName(),
                    catalyst.getMaxDamage() - catalyst.getDamageValue(), catalyst.getMaxDamage())));
        }
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Tanks [0, 1] fill only (a fluid goes where it already is, else into an empty tank); the rest drain only. */
    private final class Fluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return IN_TANKS + out.length;
        }

        @Override
        public FluidStack getFluidInTank(int index) {
            return index < IN_TANKS ? in[index].getFluid() : out[index - IN_TANKS].getFluid();
        }

        @Override
        public int getTankCapacity(int index) {
            return in[0].getCapacity();
        }

        @Override
        public boolean isFluidValid(int index, FluidStack stack) {
            return index < IN_TANKS && takesFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!takesFluid(resource))
                return 0;
            for (FluidTank tank : in)
                if (tank.getFluid().is(resource.getFluid()))
                    return tank.fill(resource, action);
            for (FluidTank tank : in)
                if (tank.isEmpty())
                    return tank.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            for (FluidTank tank : out) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : out) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }
    }

    /** Slot 0 is the catalyst (insert; taking it back is by hand), the rest is the output buffer (extract only). */
    private final class Items implements IItemHandler {

        private int catalysts() {
            return catalystInv.getSlots();
        }

        @Override
        public int getSlots() {
            return catalysts() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < catalysts() ? catalystInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - catalysts());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < catalysts() ? catalystInv.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < catalysts() ? ItemStack.EMPTY : outputInv.extractItem(slot - catalysts(), amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < catalysts() ? catalystInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - catalysts());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < catalysts() && catalystInv.isItemValid(slot, stack);
        }
    }
}
