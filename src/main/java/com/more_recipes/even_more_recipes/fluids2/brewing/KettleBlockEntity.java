package com.more_recipes.even_more_recipes.fluids2.brewing;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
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
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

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
 * The Brewing Kettle (recipe type {@code createevenmorerecipes:brewing}) and, as a subclass, the Carbonator
 * ({@code carbonating}): a kinetic vessel with two 4000 mB input tanks, one 4000 mB output tank, four item input slots
 * and an output buffer of four slots (the Carbonator has one input slot and no output slots).
 * <p>
 * <b>Power.</b> A shaft from the top (the burner heating the Kettle sits below). It runs at {@link #MIN_RPM} or more;
 * progress per tick is RPM / 64, so a recipe's {@code processing_time} is its length at 64 RPM.
 * <p>
 * <b>Heat</b> (only when {@link #usesHeat()}, the Kettle). The block below is read like the Autoclave's
 * ({@link AutoclaveHeat}); the recipe's {@code heat_requirement} must be met. A recipe with NO requirement runs without a
 * burner at half speed (Cold Brew). It is a {@link HeatDemander}, so a Heat Exchanger below serves heated recipes.
 * <p>
 * <b>Tanks.</b> Pipes fill the two input tanks (a fluid goes to the tank already holding it, else an empty one; only
 * fluids some recipe uses) and drain only the output tank (and an input fluid no recipe uses, so it never jams).
 * <b>Stall rule:</b> a run completes only if ALL its results fit; otherwise the machine waits at full progress and
 * consumes nothing. Machine tanks are pressure-rated, so the Carbonator's gas tank holds Carbon Dioxide.
 * <p>
 * {@code compressed}: 4x the tanks and the speed, twice the output slots (8x stress, see {@link CompressedMachine}).
 */
public class KettleBlockEntity extends KineticBlockEntity implements CompressedMachine, HeatDemander, LubricatedMachine {

    public static final int MIN_RPM = 16;
    /** Progress is RPM / this, so recipe times are in ticks at 64 RPM. */
    public static final float REFERENCE_RPM = 64;
    /** Stress per RPM of the Brewing Kettle. */
    public static final double STRESS_IMPACT = 8;
    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 16000;
    /** Working speed of the Compressed Kettle compared to the Kettle at the same RPM. */
    public static final int COMPRESSED_SPEED = 4;
    public static final int INPUT_TANKS = 2;
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 4;
    public static final int COMPRESSED_OUTPUT_SLOTS = 8;
    /** Length of a recipe that gives no {@code processing_time}: 20 s at 64 RPM. */
    public static final int DEFAULT_TIME = 400;
    /** Speed of a recipe that needs no heat, in a machine that has a burner below (Cold Brew). */
    public static final float COLD_FACTOR = 0.5f;

    /** What the machine is doing (goggles, Display Links). */
    public enum State { IDLE, RUNNING, STALLED, TOO_SLOW, NEEDS_HEAT, TOO_WARM }

    /** The recipes of one type in the order a machine tries them, for one recipe manager. */
    private record Sorted(RecipeManager manager, List<RecipeHolder<BrewingRecipe>> recipes) {}

    private static final Map<IRecipeTypeInfo, Sorted> SORTED = new ConcurrentHashMap<>();

    // Assigned after super(): Create's constructor runs addBehaviours before this class's fields exist.
    private final boolean compressed;
    private final CompressionTier compressionTier;
    public final FluidTank[] inputs = new FluidTank[inputTankCount()];
    public final FluidTank output;
    /** The second output tank (X4: the Sewage Digester's Digestate, Reverse Osmosis' Brine); null unless {@link #outputTankCount()} is 2. */
    public final @Nullable FluidTank output2;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new KettleFluids();
    private final IItemHandler itemHandler = new KettleItems();

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private boolean tooWarm;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable BrewingRecipe lastRecipe;

    public KettleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        this(type, pos, state, compressed, INPUT_SLOTS, OUTPUT_SLOTS);
    }

    protected KettleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                int inputSlots, int outputSlots) {
        super(type, pos, state);
        this.compressed = compressed;
        this.compressionTier = com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.tierOf(compressed, state);
        setLazyTickRate(10);
        int capacity = compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;
        if (compressionTier == CompressionTier.SUPER)
            capacity *= CompressionTier.SUPER_TANK_FACTOR;
        for (int i = 0; i < inputs.length; i++)
            inputs[i] = tank(capacity, true);
        output = tank(capacity, false);
        output2 = outputTankCount() > 1 ? tank(capacity, false) : null;
        inputInv = new ItemStackHandler(inputSlots) {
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
        outputInv = new ItemStackHandler(compressionTier == CompressionTier.SUPER ? outputSlots * 2 * CompressionTier.SUPER_SLOT_FACTOR
            : compressed ? outputSlots * 2 : outputSlots) {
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

    /** The recipe type this machine runs. */
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Brewing.BREWING;
    }

    /** True if the machine has a burner below (the Kettle); false for the Carbonator. */
    protected boolean usesHeat() {
        return true;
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

    public @Nullable BrewingRecipe activeRecipe() {
        return lastRecipe;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        if (tooWarm)
            return State.TOO_WARM;
        if (needsHeat)
            return State.NEEDS_HEAT;
        return workSpeed() < MIN_RPM ? State.TOO_SLOW : State.RUNNING;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /** What a Heat Exchanger below should provide: the active recipe's heat while the Kettle turns fast enough. */
    @Override
    public HeatCondition heatDemand() {
        if (!usesHeat() || lastRecipe == null || stalled || workSpeed() < MIN_RPM)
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
        AutoclaveHeat found = usesHeat() ? AutoclaveHeat.of(level.getBlockState(worldPosition.below())) : AutoclaveHeat.NONE;
        if (found.equals(heat))
            return;
        heat = found;
        recheck = true;
        dirty = true;
        setChanged();
    }

    private boolean heatOk(BrewingRecipe recipe) {
        return !usesHeat() || recipe.heat() == HeatCondition.NONE || heat.satisfies(recipe.heat());
    }

    /** Cold Brew style recipes (no heat needed) run at half speed in a machine with a burner slot below. */
    private float heatFactor(BrewingRecipe recipe) {
        return usesHeat() && recipe.heat() == HeatCondition.NONE ? COLD_FACTOR : 1f;
    }

    private int timeOf(BrewingRecipe recipe) {
        return recipe.time(defaultTime());
    }

    /** True for a machine driven by a shaft; false (the Soul Still) works as if turned at {@link #REFERENCE_RPM}. */
    protected boolean needsRotation() {
        return true;
    }

    /** The speed the machine works at: the shaft's, or the reference speed of one that needs no shaft. */
    public float workSpeed() {
        return needsRotation() ? Math.abs(getSpeed()) : REFERENCE_RPM;
    }

    /** Number of input fluid tanks (called from the constructor: return a constant). */
    protected int inputTankCount() {
        return INPUT_TANKS;
    }

    /** Number of output fluid tanks, 1 or 2 (called from the constructor: return a constant). */
    protected int outputTankCount() {
        return 1;
    }

    /** An extra condition a subclass can put on running a recipe (the Nitrator's cold plate); false shows "Too warm". */
    protected boolean conditionOk(BrewingRecipe recipe) {
        return true;
    }

    /** The lang key shown while {@link #conditionOk} is false (X4: the Algae Bioreactor says "Needs light"). */
    protected String conditionKey() {
        return "createevenmorerecipes.nitrator.too_warm";
    }

    public Component conditionText() {
        return Component.translatable(conditionKey());
    }

    /** Length of a recipe that gives no {@code processing_time}. */
    protected int defaultTime() {
        return DEFAULT_TIME;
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

        BrewingRecipe recipe = findRecipe();
        if (recipe == null) {
            if (tooWarm) {
                tooWarm = false;
                dirty = true;
            }
            setNeedsHeat(false);
            setStalled(false);
            setRunning(false);
            return;
        }
        boolean warm = !conditionOk(recipe);
        if (warm != tooWarm) {
            tooWarm = warm;
            dirty = true;
            setChanged();
        }
        if (tooWarm) {
            setNeedsHeat(false);
            setStalled(false);
            setRunning(false);
            return;
        }
        setNeedsHeat(!heatOk(recipe));
        if (needsHeat) {
            setStalled(false);
            setRunning(false);
            return;
        }
        float speed = workSpeed();
        if (speed < MIN_RPM) {
            setRunning(false);
            return;
        }

        int time = timeOf(recipe);
        if (progress < time)
            progress = Math.min(time, progress + speed / REFERENCE_RPM * (compressed ? COMPRESSED_SPEED * (compressionTier == CompressionTier.SUPER ? (float) CompressionTier.SUPER_SPEED_FACTOR : 1f) : 1f)
                * heatFactor(recipe) * Lubrications.speedFactor(this));
        if (progress < time) {
            setRunning(true);
            return;
        }

        if (complete(recipe)) {
            progress = 0;
            setStalled(false);
            setRunning(true);
        } else {
            // Output is full: keep the progress and try again every tick.
            setStalled(true);
            setRunning(false);
        }
    }

    /** Steam and bubbles while it brews. */
    protected void clientTick() {
        if (!running || level.getGameTime() % 6 != 0)
            return;
        var random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.25;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.25;
        level.addParticle(usesHeat() ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.BUBBLE_POP, x,
            worldPosition.getY() + 14 / 16.0, z, 0, 0.03, 0);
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

    private void setNeedsHeat(boolean value) {
        if (needsHeat == value)
            return;
        needsHeat = value;
        dirty = true;
        setChanged();
    }

    private void setRecipe(@Nullable BrewingRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : timeOf(recipe);
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    // ---- Matching -----------------------------------------------------------------------------------------------

    /** For each fluid ingredient, the input tank that covers it (each tank used once), or null if one is not covered. */
    public int @Nullable [] fluidPlan(BrewingRecipe recipe) {
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        int[] plan = new int[wanted.size()];
        boolean[] used = new boolean[inputs.length];
        for (int i = 0; i < plan.length; i++) {
            plan[i] = -1;
            for (int t = 0; t < inputs.length && plan[i] < 0; t++) {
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

    /** True if the tanks and item slots hold one run of the recipe. */
    private boolean matches(BrewingRecipe recipe) {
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
     * The recipe the inputs satisfy, preferring one whose heat is met (so the same inputs can have a heated and a cold
     * recipe). Searches again only after the inputs or the heat changed, or while the current recipe doesn't match
     * anymore.
     */
    private @Nullable BrewingRecipe findRecipe() {
        if (inputsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && matches(lastRecipe) && (!recheck || heatOk(lastRecipe)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        BrewingRecipe found = null;
        for (RecipeHolder<BrewingRecipe> holder : recipes()) {
            BrewingRecipe candidate = holder.value();
            if (!matches(candidate))
                continue;
            if (heatOk(candidate)) {
                found = candidate;
                break;
            }
            if (found == null)
                found = candidate;
        }
        setRecipe(found);
        return found;
    }

    /** The recipes, those with more ingredients first (so a recipe is tried before one that only uses part of its inputs). */
    @SuppressWarnings("unchecked")
    private List<RecipeHolder<BrewingRecipe>> recipes() {
        IRecipeTypeInfo info = recipeTypeInfo();
        RecipeManager manager = level.getRecipeManager();
        Sorted cached = SORTED.get(info);
        if (cached == null || cached.manager() != manager) {
            List<RecipeHolder<BrewingRecipe>> all = new ArrayList<>(
                manager.getAllRecipesFor(info.<SingleRecipeInput, BrewingRecipe>getType()));
            all.sort(Comparator
                .comparingInt((RecipeHolder<BrewingRecipe> h) -> -(h.value().getIngredients().size()
                    + h.value().getFluidIngredients().size()))
                .thenComparing(h -> h.id().toString()));
            cached = new Sorted(manager, List.copyOf(all));
            SORTED.put(info, cached);
        }
        return cached.recipes();
    }

    /** True if some recipe uses this fluid as an ingredient. */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<BrewingRecipe> holder : recipes())
            for (SizedFluidIngredient ingredient : holder.value().getFluidIngredients())
                if (ingredient.ingredient().test(fluid))
                    return true;
        return false;
    }

    /** True if some recipe has an item ingredient that takes this item. */
    protected boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<BrewingRecipe> holder : recipes())
            for (Ingredient ingredient : holder.value().getIngredients())
                if (ingredient.test(stack))
                    return true;
        return false;
    }

    /** True if a click with this stack could put it in an input slot. */
    public boolean acceptsByHand(ItemStack stack) {
        return isRecipeItem(stack);
    }

    /** Hook of the Routed tier: takes a stack other than recipe items (a package) from the item handler; returns what is left (the same instance if it took nothing). */
    protected ItemStack insertExtra(ItemStack stack, boolean simulate) {
        return stack;
    }

    /** Puts a stack into the input slots; returns what did not fit. */
    public ItemStack insertByHand(ItemStack stack) {
        for (int slot = 0; slot < inputInv.getSlots() && !stack.isEmpty(); slot++)
            stack = inputInv.insertItem(slot, stack, false);
        return stack;
    }

    // ---- Running ------------------------------------------------------------------------------------------------

    private boolean fluidFits(List<FluidStack> results) {
        for (int i = 0; i < results.size(); i++) {
            FluidTank tank = i == 0 ? output : output2;
            if (tank == null)
                return false;
            FluidStack result = results.get(i);
            if (tank.isEmpty() ? result.getAmount() > tank.getCapacity()
                : !FluidStack.isSameFluidSameComponents(tank.getFluid(), result)
                    || tank.getFluidAmount() + result.getAmount() > tank.getCapacity())
                return false;
        }
        return true;
    }

    /** Runs the recipe once if the inputs are there and all results fit; false if the output has no room. */
    private boolean complete(BrewingRecipe recipe) {
        if (!matches(recipe))
            return false;
        List<ItemStack> items = recipe.rollResults(level.random);
        if (!fluidFits(recipe.getFluidResults()) || !ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        consume(recipe);
        List<FluidStack> fluids = recipe.getFluidResults();
        for (int i = 0; i < fluids.size(); i++)
            (i == 0 ? output : output2).fill(fluids.get(i).copy(), IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        dirty = true;
        setChanged();
        return true;
    }

    /** Takes one run's inputs (X2: the Injection Molder keeps its moulds). */
    protected void consume(BrewingRecipe recipe) {
        int[] plan = fluidPlan(recipe);
        List<SizedFluidIngredient> wanted = recipe.getFluidIngredients();
        if (plan != null)
            for (int i = 0; i < plan.length; i++)
                inputs[plan[i]].drain(wanted.get(i).amount(), IFluidHandler.FluidAction.EXECUTE);
        ProcessingInputs.consume(recipe.getIngredients(), inputInv);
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
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Active", active);
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.putBoolean("NeedsHeat", needsHeat);
        compound.putBoolean("TooWarm", tooWarm);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        for (int i = 0; i < inputs.length; i++)
            compound.put("Input" + i, inputs[i].writeToNBT(registries, new CompoundTag()));
        compound.put("Output", output.writeToNBT(registries, new CompoundTag()));
        if (output2 != null)
            compound.put("Output2", output2.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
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
        needsHeat = compound.getBoolean("NeedsHeat");
        tooWarm = compound.getBoolean("TooWarm");
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        for (int i = 0; i < inputs.length; i++)
            inputs[i].readFromNBT(registries, compound.getCompound("Input" + i));
        output.readFromNBT(registries, compound.getCompound("Output"));
        if (output2 != null)
            output2.readFromNBT(registries, compound.getCompound("Output2"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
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
        if (usesHeat())
            tooltip.add(line(Component.translatable("createevenmorerecipes.brewing.heat",
                Component.translatable("createevenmorerecipes.autoclave.heat." + heat.key())), ChatFormatting.GRAY));
        if (needsRotation() && workSpeed() < MIN_RPM)
            tooltip.add(line(Component.translatable("createevenmorerecipes.brewing.too_slow", MIN_RPM), ChatFormatting.RED));
        if (active && tooWarm)
            tooltip.add(line(conditionText(), ChatFormatting.RED));
        if (active && needsHeat)
            tooltip.add(line(Component.translatable("createevenmorerecipes.autoclave.needs_heat"), ChatFormatting.RED));
        if (state() == State.RUNNING) {
            tooltip.add(line(Component.translatable("createevenmorerecipes.brewing.running", progressPercent()),
                ChatFormatting.GREEN));
            if (lastRecipe != null && heatFactor(lastRecipe) < 1)
                tooltip.add(line(Component.translatable("createevenmorerecipes.brewing.cold_brew"), ChatFormatting.AQUA));
        }
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.brewing.stalled"), ChatFormatting.RED));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Inputs first (fill only), then the output tank(s) (drain only). */
    private class KettleFluids implements IFluidHandler {

        private FluidTank tankAt(int index) {
            return index < inputs.length ? inputs[index] : index == inputs.length || output2 == null ? output : output2;
        }

        /** The input tank this fluid would go to: the one holding it, else an empty one; -1 if none or not a recipe fluid. */
        private int inputFor(FluidStack stack) {
            if (stack.isEmpty() || !isRecipeFluid(stack))
                return -1;
            for (int i = 0; i < inputs.length; i++)
                if (!inputs[i].isEmpty() && FluidStack.isSameFluidSameComponents(inputs[i].getFluid(), stack))
                    return i;
            for (int i = 0; i < inputs.length; i++)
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
            return inputs.length + (output2 == null ? 1 : 2);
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
            return tank < inputs.length && inputFor(stack) == tank;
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
            FluidStack drained = output.drain(resource, action);
            if (!drained.isEmpty())
                return drained;
            if (output2 != null) {
                drained = output2.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            FluidTank stuck = stuckInput(resource);
            return stuck == null ? FluidStack.EMPTY : stuck.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack drained = output.drain(maxDrain, action);
            if (!drained.isEmpty())
                return drained;
            if (output2 != null) {
                drained = output2.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            FluidTank stuck = stuckInput(FluidStack.EMPTY);
            return stuck == null ? FluidStack.EMPTY : stuck.drain(maxDrain, action);
        }
    }

    /**
     * The first slots are the input slots (items some recipe uses), the rest the output buffer (extract only). An
     * unusable leftover in an input slot can be taken back out.
     */
    private class KettleItems implements IItemHandler {

        @Override
        public int getSlots() {
            return inputInv.getSlots() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            int inputs = inputInv.getSlots();
            return slot < inputs ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - inputs);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= inputInv.getSlots())
                return stack;
            ItemStack rest = insertExtra(stack, simulate);
            return rest != stack ? rest : inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            int inputs = inputInv.getSlots();
            if (slot < inputs)
                return isRecipeItem(inputInv.getStackInSlot(slot)) ? ItemStack.EMPTY : inputInv.extractItem(slot, amount, simulate);
            return outputInv.extractItem(slot - inputs, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            int inputs = inputInv.getSlots();
            return slot < inputs ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - inputs);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < inputInv.getSlots() && inputInv.isItemValid(slot, stack);
        }
    }
}
