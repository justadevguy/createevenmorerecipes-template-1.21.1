package com.more_recipes.even_more_recipes.fluids.reactor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingInputs;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Chemical Reactor (recipe type {@code createevenmorerecipes:reacting}): a heated steel vessel with three 4000 mB
 * input tanks, 2 item input slots, one catalyst slot, two 4000 mB output tanks and a 9 slot output buffer.
 * <p>
 * <b>Power.</b> A shaft from the top (the burner heating it sits below). It only runs at {@link #MIN_RPM} or more;
 * progress per tick is RPM / 64, so a recipe's {@code processing_time} is its length at 64 RPM.
 * <p>
 * <b>Heat.</b> The block below is read like the Autoclave's ({@link AutoclaveHeat}); {@code ultra} recipes need an
 * Ultra-heated burner. It is a {@link HeatDemander}, so a Heat Exchanger below serves heated and superheated recipes.
 * <p>
 * <b>Catalyst.</b> A recipe with a {@code catalyst} only runs while an item it takes is in the catalyst slot. It is not
 * consumed; a damageable catalyst takes 1 damage per run and breaks at full wear.
 * <p>
 * <b>Tanks.</b> Pipes fill the three input tanks (a fluid goes to the tank already holding it, else an empty one; only
 * fluids some recipe uses) and drain only the output tanks. <b>Stall rule:</b> a run completes only if ALL its results
 * fit; otherwise the machine waits at full progress and consumes nothing.
 * <p>
 * The {@code compressed} flag (for the later Compressed tier): 8x tanks, 2x speed, 18 output slots, 16 runs per cycle.
 */
public class ReactorBlockEntity extends KineticBlockEntity implements CompressedMachine, HeatDemander, LubricatedMachine, com.more_recipes.even_more_recipes.maintenance.ChemicalMachine {

    public static final int MIN_RPM = 32;
    /** Progress is RPM / this, so recipe times are in ticks at 64 RPM. */
    public static final float REFERENCE_RPM = 64;
    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 16;
    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int INPUT_TANKS = 3;
    public static final int INPUT_SLOTS = 2;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_RUNS = 16;

    /** What the reactor is doing (goggles, Display Links). */
    public enum State { IDLE, RUNNING, STALLED, TOO_SLOW, NEEDS_HEAT, NEEDS_CATALYST }

    // Assigned after super(): Create's constructor runs addBehaviours before this class's fields exist.
    private final boolean compressed;
    private final CompressionTier compressionTier;
    public final FluidTank[] inputs = new FluidTank[INPUT_TANKS];
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler catalystInv;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new ReactorFluids();
    private final IItemHandler itemHandler = new ReactorItems();

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    /** 0 if the active recipe's heat is met, 1 if it needs more heat, 2 if it needs Ultra heat. */
    private int needsHeat;
    private boolean needsCatalyst;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable ReactingRecipe lastRecipe;

    public ReactorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.compressionTier = WorkshopMachines.tierOf(compressed, state);
        setLazyTickRate(10);
        int capacity = compressionTier.tanks(compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY);
        for (int i = 0; i < INPUT_TANKS; i++)
            inputs[i] = tank(capacity, true);
        outputA = tank(capacity, false);
        outputB = tank(capacity, false);
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                dirty = true;
                setChanged();
            }
        };
        catalystInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isCatalyst(stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                dirty = true;
                setChanged();
            }
        };
        outputInv = new ItemStackHandler(compressionTier.slots(compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS)) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
    }

    private FluidTank tank(int capacity, boolean isInput) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                if (isInput)
                    recheck = true;
                dirty = true;
                setChanged();
            }
        };
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public CompressionTier compressionTier() {
        return compressionTier;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public boolean isRunning() {
        return running;
    }

    public AutoclaveHeat heat() {
        return heat;
    }

    public boolean needsUltra() {
        return needsHeat == 2;
    }

    public @Nullable ReactingRecipe activeRecipe() {
        return lastRecipe;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        if (needsHeat != 0)
            return State.NEEDS_HEAT;
        if (needsCatalyst)
            return State.NEEDS_CATALYST;
        return Math.abs(getSpeed()) < MIN_RPM ? State.TOO_SLOW : State.RUNNING;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /** What a Heat Exchanger below should provide: the active recipe's heat while the reactor turns fast enough. */
    @Override
    public HeatCondition heatDemand() {
        if (lastRecipe == null || stalled || lastRecipe.ultra() || Math.abs(getSpeed()) < MIN_RPM)
            return HeatCondition.NONE;
        return lastRecipe.heat();
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    // ---- Heat -------------------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        heatScanRequested = true;
    }

    private void scanHeat() {
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (found.equals(heat))
            return;
        heat = found;
        recheck = true;
        dirty = true;
        setChanged();
    }

    // ---- Processing -------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (heatScanRequested) {
            heatScanRequested = false;
            scanHeat();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        ReactingRecipe recipe = findRecipe();
        if (recipe == null) {
            setNeedsHeat(0);
            setNeedsCatalyst(false);
            setStalled(false);
            setRunning(false);
            return;
        }
        setNeedsHeat(recipe.heatSatisfied(heat) ? 0 : recipe.ultra() ? 2 : 1);
        setNeedsCatalyst(!catalystOk(recipe));
        if (needsHeat != 0 || needsCatalyst) {
            setStalled(false);
            setRunning(false);
            return;
        }
        float speed = Math.abs(getSpeed());
        if (speed < MIN_RPM) {
            setRunning(false);
            return;
        }

        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + speed / REFERENCE_RPM * compressionTier.speedFactor()
                * speedBonus() * Lubrications.speedFactor(this));
        if (progress < time) {
            setRunning(true);
            return;
        }

        int runs = complete(recipe);
        if (runs > 0) {
            progress = 0;
            setStalled(false);
            setRunning(true);
        } else {
            // Output is full: keep the progress and try again every tick.
            setStalled(true);
            setRunning(false);
        }
    }

    private void clientTick() {
        if (!running || level.getGameTime() % 6 != 0)
            return;
        var random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.3;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.3;
        level.addParticle(ParticleTypes.CLOUD, x, worldPosition.getY() + 14 / 16.0, z, 0, 0.03, 0);
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        dirty = true;
        setChanged();
    }

    private void setRunning(boolean value) {
        if (running == value)
            return;
        running = value;
        dirty = true;
        setChanged();
    }

    private void setNeedsHeat(int value) {
        if (needsHeat == value)
            return;
        needsHeat = value;
        dirty = true;
        setChanged();
    }

    private void setNeedsCatalyst(boolean value) {
        if (needsCatalyst == value)
            return;
        needsCatalyst = value;
        dirty = true;
        setChanged();
    }

    private void setRecipe(@Nullable ReactingRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    // ---- Matching -----------------------------------------------------------------------------------------------

    /** True if the catalyst slot holds what the recipe needs (or the recipe needs none). */
    private boolean catalystOk(ReactingRecipe recipe) {
        Ingredient catalyst = recipe.catalyst();
        return catalyst == null || catalyst.test(catalystInv.getStackInSlot(0));
    }

    /** For each fluid ingredient, the input tank that covers it (each tank used once), or null if one is not covered. */
    private int @Nullable [] fluidPlan(ReactingRecipe recipe) {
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

    /** True if the tanks and item slots hold one run of the recipe (the catalyst is checked apart). */
    private boolean matches(ReactingRecipe recipe) {
        return fluidPlan(recipe) != null && ProcessingInputs.matches(recipe.getIngredients(), inputInv);
    }

    private boolean inputsEmpty() {
        for (FluidTank tank : inputs)
            if (!tank.isEmpty())
                return false;
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    /**
     * The recipe the inputs satisfy, preferring one whose heat and catalyst are met (so the same inputs can have a
     * plain and an Ultra recipe). Searches again only after the inputs or the heat changed, or while the current
     * recipe doesn't match anymore.
     */
    private @Nullable ReactingRecipe findRecipe() {
        if (inputsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && matches(lastRecipe)
            && (!recheck || (lastRecipe.heatSatisfied(heat) && catalystOk(lastRecipe))))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        ReactingRecipe found = null;
        for (RecipeHolder<ReactingRecipe> holder : recipes()) {
            ReactingRecipe candidate = holder.value();
            if (!matches(candidate))
                continue;
            if (candidate.heatSatisfied(heat) && catalystOk(candidate)) {
                found = candidate;
                break;
            }
            if (found == null)
                found = candidate;
        }
        setRecipe(found);
        return found;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<ReactingRecipe>> cachedRecipes = List.of();
    /** {@link #cachedRecipes} without the Titanium-only recipes (what every other reactor sees). */
    private static List<RecipeHolder<ReactingRecipe>> cachedPlainRecipes = List.of();

    /**
     * The recipes this reactor may run, those with more ingredients first (so Solvay is tried before a recipe that only
     * uses its brine). Titanium-only recipes ({@code "titanium": true}) only for a reactor whose {@link #titanium()} is true.
     */
    private List<RecipeHolder<ReactingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            List<RecipeHolder<ReactingRecipe>> all = new ArrayList<>(
                manager.getAllRecipesFor(Reactors.REACTING.<SingleRecipeInput, ReactingRecipe>getType()));
            all.sort(Comparator
                .comparingInt((RecipeHolder<ReactingRecipe> h) -> -(h.value().getIngredients().size()
                    + h.value().getFluidIngredients().size()))
                .thenComparing(h -> h.id().toString()));
            cachedRecipes = List.copyOf(all);
            cachedPlainRecipes = all.stream().filter(h -> !h.value().titanium()).toList();
            cachedManager = manager;
        }
        return titanium() ? cachedRecipes : cachedPlainRecipes;
    }

    /** Fluid Expansion III: true for the Titanium Chemical Reactor, the only reactor that runs Titanium-only recipes. */
    protected boolean titanium() {
        return false;
    }

    /** Progress multiplier on top of RPM, Compressed and lubrication (the Titanium Chemical Reactor runs faster). */
    protected float speedBonus() {
        return 1f;
    }

    /** True if some recipe uses this fluid as an ingredient. */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<ReactingRecipe> holder : recipes())
            for (SizedFluidIngredient ingredient : holder.value().getFluidIngredients())
                if (ingredient.ingredient().test(fluid))
                    return true;
        return false;
    }

    /** True if some recipe has an item ingredient that takes this item. */
    protected boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<ReactingRecipe> holder : recipes())
            for (Ingredient ingredient : holder.value().getIngredients())
                if (ingredient.test(stack))
                    return true;
        return false;
    }

    /** True if some recipe takes this item as its catalyst. */
    public boolean isCatalyst(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<ReactingRecipe> holder : recipes())
            if (holder.value().usesCatalyst(stack))
                return true;
        return false;
    }

    /** True if a click with this stack could put it in a slot (catalyst slot first, then the input slots). */
    public boolean acceptsByHand(ItemStack stack) {
        return isCatalyst(stack) || isRecipeItem(stack);
    }

    /** Hook of the Routed tier: takes a stack other than recipe items (a package) from the item handler; returns what is left (the same instance if it took nothing). */
    protected ItemStack insertExtra(ItemStack stack, boolean simulate) {
        return stack;
    }

    /** Puts a stack into the catalyst slot or the input slots; returns what did not fit. */
    public ItemStack insertByHand(ItemStack stack) {
        if (isCatalyst(stack))
            return catalystInv.insertItem(0, stack, false);
        for (int slot = 0; slot < inputInv.getSlots() && !stack.isEmpty(); slot++)
            stack = inputInv.insertItem(slot, stack, false);
        return stack;
    }

    // ---- Running ------------------------------------------------------------------------------------------------

    /** Runs the recipe as often as the inputs, the catalyst and the output room allow (once, or up to 16 times compressed). */
    private int complete(ReactingRecipe recipe) {
        int runs = 0;
        int max = compressed ? compressionTier.batch(COMPRESSED_RUNS) : 1;
        while (runs < max && matches(recipe) && catalystOk(recipe)) {
            List<ItemStack> items = recipe.rollResults(level.random);
            FluidStack[] fluids = ProcessingOutputs.routeFluids(outputA, outputB, recipe.getFluidResults());
            if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
                break;
            consume(recipe);
            outputA.setFluid(fluids[0]);
            outputB.setFluid(fluids[1]);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            wearCatalyst(recipe);
            runs++;
        }
        if (runs > 0) {
            dirty = true;
            setChanged();
        }
        return runs;
    }

    private void consume(ReactingRecipe recipe) {
        int[] plan = fluidPlan(recipe);
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        if (plan != null)
            for (int i = 0; i < plan.length; i++)
                inputs[plan[i]].drain(wanted.get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
        ProcessingInputs.consume(recipe.getIngredients(), inputInv);
    }

    /** 1 damage per run to a damageable catalyst; it breaks at full wear. A plain catalyst is never used up. */
    private void wearCatalyst(ReactingRecipe recipe) {
        if (recipe.catalyst() == null)
            return;
        ItemStack catalyst = catalystInv.getStackInSlot(0);
        if (catalyst.isEmpty() || !catalyst.isDamageableItem() || level == null)
            return;
        int wear = com.more_recipes.even_more_recipes.maintenance.MachineBuffs.wearDamage(this, 1, level.random); // Maintenance Cutting Fluid
        if (wear <= 0)
            return;
        int damage = catalyst.getDamageValue() + wear;
        if (damage >= catalyst.getMaxDamage())
            catalystInv.setStackInSlot(0, ItemStack.EMPTY);
        else {
            ItemStack worn = catalyst.copy();
            worn.setDamageValue(damage);
            catalystInv.setStackInSlot(0, worn);
        }
    }

    // ---- Block entity plumbing --------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, catalystInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Active", active);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.putInt("NeedsHeat", needsHeat);
        compound.putBoolean("NeedsCatalyst", needsCatalyst);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        for (int i = 0; i < INPUT_TANKS; i++)
            compound.put("Input" + i, inputs[i].writeToNBT(registries, new CompoundTag()));
        compound.put("OutputA", outputA.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputB", outputB.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
        compound.put("Catalyst", catalystInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        active = compound.getBoolean("Active");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        needsHeat = compound.getInt("NeedsHeat");
        needsCatalyst = compound.getBoolean("NeedsCatalyst");
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        for (int i = 0; i < INPUT_TANKS; i++)
            inputs[i].readFromNBT(registries, compound.getCompound("Input" + i));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        catalystInv.deserializeNBT(registries, compound.getCompound("Catalyst"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        tooltip.add(line(Component.translatable("createevenmorerecipes.chemical_reactor.heat",
            Component.translatable("createevenmorerecipes.autoclave.heat." + heat.key())), ChatFormatting.GRAY));
        ItemStack catalyst = catalystInv.getStackInSlot(0);
        tooltip.add(line(catalyst.isEmpty()
            ? Component.translatable("createevenmorerecipes.chemical_reactor.catalyst_empty")
            : Component.translatable("createevenmorerecipes.chemical_reactor.catalyst", catalyst.getHoverName(),
                catalyst.getMaxDamage() - catalyst.getDamageValue(), catalyst.getMaxDamage()), ChatFormatting.GRAY));
        if (Math.abs(getSpeed()) < MIN_RPM)
            tooltip.add(line(Component.translatable("createevenmorerecipes.chemical_reactor.too_slow", MIN_RPM), ChatFormatting.RED));
        if (active && needsHeat != 0)
            tooltip.add(line(Component.translatable(needsUltra() ? "createevenmorerecipes.autoclave.needs_ultra"
                : "createevenmorerecipes.autoclave.needs_heat"), ChatFormatting.RED));
        if (active && needsCatalyst)
            tooltip.add(line(Component.translatable("createevenmorerecipes.chemical_reactor.needs_catalyst"), ChatFormatting.RED));
        if (state() == State.RUNNING)
            tooltip.add(line(Component.translatable("createevenmorerecipes.chemical_reactor.running", progressPercent()),
                ChatFormatting.GREEN));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.chemical_reactor.stalled"), ChatFormatting.RED));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Five tanks: [0-2] inputs (fill only), [3] and [4] outputs (drain only). */
    private class ReactorFluids implements IFluidHandler {

        private FluidTank tankAt(int index) {
            return index < INPUT_TANKS ? inputs[index] : index == INPUT_TANKS ? outputA : outputB;
        }

        /** The input tank this fluid would go to: the one holding it, else an empty one; -1 if none or not a recipe fluid. */
        private int inputFor(FluidStack stack) {
            if (stack.isEmpty() || !isRecipeFluid(stack))
                return -1;
            for (int i = 0; i < INPUT_TANKS; i++)
                if (!inputs[i].isEmpty() && FluidStack.isSameFluidSameComponents(inputs[i].getFluid(), stack))
                    return i;
            for (int i = 0; i < INPUT_TANKS; i++)
                if (inputs[i].isEmpty())
                    return i;
            return -1;
        }

        /** Input fluid no recipe uses (e.g. after a reload) can be drained so it never jams. */
        private @Nullable FluidTank stuckInput(FluidStack wanted) {
            for (FluidTank tank : inputs)
                if (!tank.isEmpty() && !isRecipeFluid(tank.getFluid())
                    && (wanted.isEmpty() || FluidStack.isSameFluidSameComponents(tank.getFluid(), wanted)))
                    return tank;
            return null;
        }

        @Override
        public int getTanks() {
            return INPUT_TANKS + 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tankAt(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tankAt(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank < INPUT_TANKS && inputFor(stack) == tank;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            int tank = inputFor(resource);
            return tank < 0 ? 0 : inputs[tank].fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            FluidTank stuck = stuckInput(resource);
            return stuck == null ? FluidStack.EMPTY : stuck.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            FluidTank stuck = stuckInput(FluidStack.EMPTY);
            return stuck == null ? FluidStack.EMPTY : stuck.drain(maxDrain, action);
        }
    }

    /**
     * Slots 0-1 are the input slots (items some recipe uses), slot 2 the catalyst slot (catalysts only), the rest the
     * output buffer (extract only). An unusable leftover in an input or catalyst slot can be taken back out.
     */
    private class ReactorItems implements IItemHandler {

        private static final int CATALYST = INPUT_SLOTS;

        @Override
        public int getSlots() {
            return INPUT_SLOTS + 1 + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (slot < INPUT_SLOTS)
                return inputInv.getStackInSlot(slot);
            return slot == CATALYST ? catalystInv.getStackInSlot(0) : outputInv.getStackInSlot(slot - CATALYST - 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot < INPUT_SLOTS) {
                ItemStack rest = insertExtra(stack, simulate);
                return rest != stack ? rest : inputInv.insertItem(slot, stack, simulate);
            }
            return slot == CATALYST ? catalystInv.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot < INPUT_SLOTS)
                return isRecipeItem(inputInv.getStackInSlot(slot)) ? ItemStack.EMPTY : inputInv.extractItem(slot, amount, simulate);
            if (slot == CATALYST)
                return isCatalyst(catalystInv.getStackInSlot(0)) ? ItemStack.EMPTY : catalystInv.extractItem(0, amount, simulate);
            return outputInv.extractItem(slot - CATALYST - 1, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            if (slot < INPUT_SLOTS)
                return inputInv.getSlotLimit(slot);
            return slot == CATALYST ? 1 : outputInv.getSlotLimit(slot - CATALYST - 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot < INPUT_SLOTS)
                return inputInv.isItemValid(slot, stack);
            return slot == CATALYST && catalystInv.isItemValid(0, stack);
        }
    }
}
