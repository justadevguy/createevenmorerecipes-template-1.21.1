package com.more_recipes.even_more_recipes.workshop.machine;

import com.more_recipes.even_more_recipes.fitting.Fittings;
import com.more_recipes.even_more_recipes.fitting.FittingState;
import com.more_recipes.even_more_recipes.fitting.Fittable;
import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.hardware.upgrade.CrystalEffect;
import com.more_recipes.even_more_recipes.hardware.upgrade.MachineUpgradeState;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Base of the Workshop's Millstone-style machines: a kinetic block turned by a shaft from below, with an item input
 * buffer, an item output buffer, optional fluid tanks and its own Create processing recipe type.
 * <p>
 * <b>Sizes</b> come from a {@link MachineLayout} given to the constructor (one per tier). <b>Speed</b>: progress per
 * tick is |RPM| / {@value #REFERENCE_RPM} (x{@value CompressedMachine#SPEED_MULTIPLIER} when compressed, x3 Supercompressed), so a
 * recipe's {@code processing_time} is its length in ticks at 16 RPM (the Millstone's scale); no progress below
 * {@link MachineLayout#minRpm()}. <b>Stall rule</b> (as the Centrifuge): a finished cycle completes a run only if ALL
 * its results fit (items and crafting remainders in the output buffer, fluids in the output tanks, each fluid going to
 * the tank already holding it or an empty one); otherwise it waits at full progress without consuming anything. A
 * cycle completes up to {@link MachineLayout#maxRuns()} runs at once (whole-stack batching for Compressed machines).
 * <p>
 * <b>Capabilities</b> ({@link #registerCapabilities}): items from every side; slots {@code [0, inputSlots)} are the
 * input (insert only what {@link #canInsert} allows; an item no recipe can use may be taken back out so it never
 * jams), then the output buffer (extract only). Fluids from every side but the bottom (the shaft): fill goes only into
 * the input tank (fluids {@link #acceptsFluid} allows), drain comes from the output tanks (first non-empty), and from a
 * stuck input tank.
 * <p>
 * <b>Subclasses</b> pass {@code compressed} and the layout to the constructor (stored after {@code super()}: Create's
 * constructor runs {@link #addBehaviours} before any field here exists, so nothing sized by the layout may be touched
 * there) and implement {@link #recipeTypeInfo()}. Everything else has a default for Create's standard processing JSON
 * (item ingredients counted out of the input slots, at most one fluid ingredient from the input tank, rolled item
 * results and fluid results) and can be overridden: {@link #matches}, {@link #consume}, {@link #rollItemResults},
 * {@link #fluidResults}, {@link #processingTime}, {@link #canInsert}, {@link #acceptsFluid}, {@link #inputSlotLimit},
 * {@link #speedMultiplier}, {@link #onRunsCompleted}.
 */
public abstract class WorkshopMachineBlockEntity<R extends ProcessingRecipe<SingleRecipeInput, ?>> extends KineticBlockEntity
    implements CompressedMachine, LubricatedMachine, Fittable {

    /** The speed at which a recipe's {@code processing_time} is its length in ticks. */
    public static final float REFERENCE_RPM = 16;
    /** Length of a recipe that gives no {@code processing_time}, in ticks at {@value #REFERENCE_RPM} RPM. */
    public static final int DEFAULT_TIME = 100;

    /** What the machine is doing (goggles, Display Sources). Synced to the client. */
    public final FittingState fittings = new FittingState(this);

    @Override
    public FittingState fittings() {
        return fittings;
    }

    public enum State { IDLE, RUNNING, STALLED, TOO_SLOW, NO_POWER, NEEDS_HEAT, PAUSED }

    /** Heat-Hold Tuning Crystal: ticks a lost heat level still counts, from the scan that saw it drop. */
    public static final int HEAT_HOLD_TICKS = 200;
    /** Verdant Tuning Crystal: chanced outputs are multiplied by this (capped at 1). */
    public static final float VERDANT_FACTOR = 1.25f;
    /**
     * Results no chance boost (Verdant crystal, Byproduct Recovery) may touch: metal in every form, crushed ores, ores,
     * gems and the ore line's intermediates. Data-driven so packs can extend it.
     */
    public static final TagKey<Item> NO_CHANCE_BOOST = TagKey.create(Registries.ITEM,
        ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "no_chance_boost"));

    // Assigned after super(): see the class comment.
    private static final Map<RecipeManager, Map<RecipeType<?>, List<? extends RecipeHolder<?>>>> SORTED = new WeakHashMap<>();

    protected final boolean compressed;
    /** NONE, COMPRESSED, or SUPER for a block registered by {@link WorkshopMachines#registerSuper}. */
    protected final CompressionTier compressionTier;
    protected final MachineLayout layout;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    public final @Nullable FluidTank inputTank;
    /** For recipes with two fluids ({@link MachineLayout#withSecondTank}). */
    public final @Nullable FluidTank secondTank;
    public final List<FluidTank> outputTanks;
    private final IItemHandler itemHandler;
    private final @Nullable IFluidHandler fluidHandler;

    /** Fitted Machine Upgrades (bearing kits, gearsets, spring loaders): see {@link MachineUpgradeState}. */
    public final MachineUpgradeState upgrades = new MachineUpgradeState(this);

    protected float progress;
    protected boolean stalled;
    protected @Nullable R currentRecipe;
    private boolean inputsChanged = true;
    private boolean dirty;
    // Client copies, from the last sync.
    private State clientState = State.IDLE;
    private int clientTime;
    // Tuning Crystals (server). Signal: the pause read this tick and the comparator value last sent. Heat-Hold: the best
    // heat seen, whether it is still what the heater gives, and when a drop was noticed.
    private boolean signalPaused;
    private int lastComparator;
    /** Seal Kit: the machine is idle (no recipe), so the network counts none of its stress ({@link #isSealedIdle}). */
    private boolean sealedIdle;
    private AutoclaveHeat heldHeat = AutoclaveHeat.NONE;
    private boolean heldLive;
    private long heldSince;

    protected WorkshopMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
                                         MachineLayout compressedLayout) {
        super(type, pos, state);
        // A Supercompressed block builds its Compressed class with the Compressed flag and layout; the layout grows here.
        // A tier twin (WorkshopMachines.registerTwin) builds the PLAIN class with the flag false and the plain layout:
        // the tier then comes from its block and the layout grows through the matching steps.
        this.compressionTier = WorkshopMachines.tierOf(compressed, state);
        this.compressed = compressed || compressionTier.isCompressed();
        MachineLayout layout = compressedLayout;
        if (compressed) {
            if (compressionTier == CompressionTier.SUPER)
                layout = layout.supercompressed();
        } else {
            switch (compressionTier) {
                case CALLOY -> layout = layout.calloy();
                case COMPRESSED -> layout = layout.compressed();
                case SUPER -> layout = layout.compressed().supercompressed();
                default -> { }
            }
        }
        this.layout = layout;
        inputInv = new ItemStackHandler(layout.inputSlots()) {
            @Override
            protected void onContentsChanged(int slot) {
                inputsChanged = true;
                markDirty();
            }

            @Override
            public int getSlotLimit(int slot) {
                return inputSlotLimit(slot);
            }
        };
        outputInv = new ItemStackHandler(layout.outputSlots()) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        inputTank = inputTank(layout.inputTankCapacity());
        secondTank = inputTank(layout.secondTankCapacity());
        List<FluidTank> outputs = new ArrayList<>();
        for (int i = 0; i < layout.outputTanks(); i++)
            outputs.add(new FluidTank(layout.outputTankCapacity()) {
                @Override
                protected void onContentsChanged() {
                    markDirty();
                }
            });
        outputTanks = Collections.unmodifiableList(outputs);
        itemHandler = new MachineItems();
        fluidHandler = layout.hasTanks() ? new MachineFluids() : null;
    }

    // ---- Subclass hooks -----------------------------------------------------------------------------------------

    /** This machine's recipe type (a {@link WorkshopRecipeType}). */
    protected abstract IRecipeTypeInfo recipeTypeInfo();

    /** True if the inputs hold one run of the recipe. Default: item ingredients (a repeated entry is a count) in the input slots, the fluid ingredient in the input tank. */
    protected boolean matches(R recipe) {
        if (plan(recipe.getIngredients()) == null)
            return false;
        List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
        if (fluids.isEmpty())
            return true;
        if (secondTank == null)
            return inputTank != null && fluids.size() == 1 && fluids.get(0).test(inputTank.getFluid());
        return fluidsFit(fluids, inputTank, secondTank) || fluidsFit(fluids, secondTank, inputTank);
    }

    /** Whether the first fluid is in {@code first} and the second one, if any, in {@code second}. */
    private static boolean fluidsFit(List<SizedFluidIngredient> fluids, FluidTank first, FluidTank second) {
        return fluids.size() <= 2 && fluids.get(0).test(first.getFluid())
            && (fluids.size() == 1 || fluids.get(1).test(second.getFluid()));
    }

    private @Nullable FluidTank inputTank(int capacity) {
        return capacity <= 0 ? null : new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                inputsChanged = true;
                markDirty();
            }
        };
    }

    /**
     * Takes one run's inputs out (call only after {@link #matches}) and returns the crafting remainders of the items
     * used (e.g. an empty bucket), which go to the output buffer with the results.
     */
    protected List<ItemStack> consume(R recipe) {
        List<ItemStack> remainders = new ArrayList<>();
        int[] used = plan(recipe.getIngredients());
        if (used != null)
            for (int slot = 0; slot < used.length; slot++) {
                if (used[slot] == 0)
                    continue;
                ItemStack remainder = inputInv.getStackInSlot(slot).getCraftingRemainingItem();
                if (!remainder.isEmpty())
                    remainders.add(remainder.copyWithCount(remainder.getCount() * used[slot]));
                inputInv.extractItem(slot, used[slot], false);
            }
        List<SizedFluidIngredient> fluids = recipe.getFluidIngredients();
        if (!fluids.isEmpty() && inputTank != null) {
            boolean swapped = secondTank != null && !fluidsFit(fluids, inputTank, secondTank);
            (swapped ? secondTank : inputTank).drain(fluids.get(0).amount(), IFluidHandler.FluidAction.EXECUTE);
            if (fluids.size() > 1 && secondTank != null)
                (swapped ? inputTank : secondTank).drain(fluids.get(1).amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        return remainders;
    }

    /** Crafting remainders one run would give (for the room check), without consuming anything. */
    protected List<ItemStack> remainders(R recipe) {
        List<ItemStack> remainders = new ArrayList<>();
        int[] used = plan(recipe.getIngredients());
        if (used != null)
            for (int slot = 0; slot < used.length; slot++) {
                if (used[slot] == 0)
                    continue;
                ItemStack remainder = inputInv.getStackInSlot(slot).getCraftingRemainingItem();
                if (!remainder.isEmpty())
                    remainders.add(remainder.copyWithCount(remainder.getCount() * used[slot]));
            }
        return remainders;
    }

    /** The item results of one run (chances rolled). */
    protected List<ItemStack> rollItemResults(R recipe) {
        float factor = chanceFactor();
        if (factor > 1 && !hasMetalOutput(recipe))
            return recipe.rollResults(MachineBuffs.boostChances(recipe.getRollableResults(), factor), level.random);
        return recipe.rollResults(level.random);
    }

    /** How much likelier by-products are, for recipes without a metal output. */
    protected final float chanceFactor() {
        // Verdant Tuning Crystal (organic machines), yield upgrades and Byproduct Recovery multiply, capped together at x1.5;
        // neither ever touches a recipe with a metal output.
        return Math.min(1.5f, (organic() && upgrades.hasEffect(CrystalEffect.VERDANT) ? VERDANT_FACTOR : 1)
            * upgrades.yieldFactor() * fittings.yieldFactor() * MachineBuffs.chanceFactor(this));
    }

    /** True if {@code stack} is an ingot, nugget, raw material, dust or plate (Verdant / Byproduct Recovery rule). */
    public static boolean isMetal(ItemStack stack) {
        return stack.is(NO_CHANCE_BOOST);
    }

    /** True if any result of the recipe is in {@link #NO_CHANCE_BOOST} (Verdant never boosts those recipes). */
    private static boolean hasMetalOutput(ProcessingRecipe<?, ?> recipe) {
        for (ProcessingOutput output : recipe.getRollableResults())
            if (isMetal(output.getStack()))
                return true;
        return false;
    }

    /** The fluid results of one run. */
    protected List<FluidStack> fluidResults(R recipe) {
        return recipe.getFluidResults();
    }

    /** Ticks one run takes at {@value #REFERENCE_RPM} RPM, before the compressed speed-up. */
    protected int processingTime(R recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : DEFAULT_TIME;
    }

    /** Whether the item handler may put this stack into input slot {@code slot}. Default: some recipe's ingredient takes it. */
    protected boolean canInsert(int slot, ItemStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        for (RecipeHolder<R> holder : recipes())
            for (Ingredient ingredient : holder.value().getIngredients())
                if (ingredient.test(stack))
                    return true;
        return false;
    }

    /** Whether pipes may fill the input tank with this fluid. Default: some recipe's fluid ingredient takes it. */
    protected boolean acceptsFluid(FluidStack stack) {
        if (stack.isEmpty() || level == null)
            return false;
        for (RecipeHolder<R> holder : recipes())
            for (SizedFluidIngredient ingredient : holder.value().getFluidIngredients())
                if (ingredient.ingredient().test(stack))
                    return true;
        return false;
    }

    /** Stack limit of an input slot (e.g. 1 for a tool slot such as a sifter mesh). */
    protected int inputSlotLimit(int slot) {
        return 64;
    }

    /** Progress multiplier on top of |RPM| / 16. Default: x{@value CompressedMachine#SPEED_MULTIPLIER} when compressed. */
    protected float speedMultiplier() {
        return compressionTier.speedFactor();
    }

    /**
     * Whether the machine looks for the best matching recipe again whenever an input changed, even while the current
     * recipe still matches (default false: the current recipe is kept until it stops matching). A machine whose recipes
     * have priorities (the Sifter's wet recipes) turns this on.
     */
    protected boolean rechecksOnInputChange() {
        return false;
    }

    /**
     * Where one run's item outputs (results and crafting remainders) go. Called twice per run: with
     * {@code simulate = true} for the room check (must change nothing), then with {@code false} once the run is
     * committed. Returns the stacks that still have to go into the output buffer; the default keeps all of them there.
     * With an Ender Tuning Crystal ({@code CrystalEffect.ENDER}) the stacks go to the bound Ender Receptacle first
     * (Quartz Q9, {@code EnderRouting}); only what it did not take is returned.
     */
    protected List<ItemStack> routeOutput(List<ItemStack> items, boolean simulate) {
        if (upgrades.hasEffect(CrystalEffect.ENDER))
            return com.more_recipes.even_more_recipes.quartz.ender.EnderRouting.route(this, items, simulate);
        return items;
    }

    /** Whether the Verdant Tuning Crystal works on this machine (an organic one). Default false. */
    protected boolean organic() {
        return false;
    }

    /** Called on the server after a cycle completed {@code runs} runs (advancements, sounds). */
    protected void onRunsCompleted(R recipe, int runs) {}

    /** Called every client tick (particles; not at all with a Silent Tuning Crystal); {@link #clientState()} says what the server is doing. */
    protected void clientTick() {}

    /** The goggles line for {@link State#NEEDS_HEAT} (default: the Pressure Forge's "Needs Ultra heat"). */
    protected net.minecraft.network.chat.MutableComponent needsHeatText() {
        return Component.translatable("createevenmorerecipes.workshop.status.needs_heat");
    }

    /** The goggles status line of {@code state}; a machine may reword it. */
    protected Component statusText(State state) {
        return switch (state) {
            case IDLE -> Component.translatable("createevenmorerecipes.workshop.status.idle").withStyle(ChatFormatting.GRAY);
            case RUNNING -> Component.translatable("createevenmorerecipes.workshop.status.running", progressPercent())
                .withStyle(ChatFormatting.GREEN);
            case STALLED -> Component.translatable("createevenmorerecipes.workshop.status.stalled").withStyle(ChatFormatting.RED);
            case TOO_SLOW -> Component.translatable("createevenmorerecipes.workshop.status.too_slow", (int) effectiveRequiredRpm())
                .withStyle(ChatFormatting.GOLD);
            case NO_POWER -> Component.translatable("createevenmorerecipes.workshop.status.no_power").withStyle(ChatFormatting.GOLD);
            case NEEDS_HEAT -> needsHeatText().withStyle(ChatFormatting.RED);
            case PAUSED -> fittings.missing() != null ? Fittings.needs(fittings.missing()).withStyle(ChatFormatting.RED)
                : Component.translatable("createevenmorerecipes.workshop.status.paused").withStyle(ChatFormatting.AQUA);
        };
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public CompressionTier compressionTier() {
        return compressionTier;
    }

    public MachineLayout layout() {
        return layout;
    }

    // ---- Tuning Crystals ----------------------------------------------------------------------------------------

    /** Silent Tuning Crystal fitted: the machine plays no sounds and spawns no particles. Works on both sides. */
    public boolean isSilent() {
        return upgrades.hasEffect(CrystalEffect.SILENT);
    }

    /** Plays a machine sound at the machine unless it is silenced. Use this instead of {@code level.playSound}. */
    protected final void machineSound(SoundEvent sound, SoundSource source, float volume, float pitch) {
        if (level != null && !isSilent())
            level.playSound(null, worldPosition, sound, source, volume, pitch);
    }

    /**
     * Heat-Hold Tuning Crystal. A heated machine passes each heat scan result through this and stores what it returns
     * (instead of the raw heat): with the crystal, a lost heat level still counts for {@value #HEAT_HOLD_TICKS} ticks
     * counted from the scan that noticed the drop (scans run on neighbour changes and every lazy tick, so a hold lasts
     * up to about 10 ticks longer). Without the crystal it returns {@code live}. Server only.
     */
    protected final AutoclaveHeat holdHeat(AutoclaveHeat live) {
        if (level == null || !upgrades.hasEffect(CrystalEffect.HEAT_HOLD)) {
            heldHeat = AutoclaveHeat.NONE;
            heldLive = false;
            return live;
        }
        long now = level.getGameTime();
        if (heatRank(live) >= heatRank(heldHeat)) {
            heldHeat = live;
            heldLive = true;
            return live;
        }
        if (heldLive) {
            heldLive = false;
            heldSince = now;
        }
        if (now - heldSince <= HEAT_HOLD_TICKS)
            return heldHeat;
        heldHeat = live;
        heldLive = true;
        return live;
    }

    private static int heatRank(AutoclaveHeat heat) {
        return heat.level().ordinal() * 2 + (heat.ultra() ? 1 : 0);
    }

    /** Comparator output: progress x 15 with a Signal Tuning Crystal (0 when idle), else 0. */
    public int comparatorSignal() {
        if (!upgrades.hasEffect(CrystalEffect.SIGNAL) || currentRecipe == null)
            return 0;
        int time = processingTime(currentRecipe);
        if (time <= 0)
            return 0;
        int value = (int) Math.min(15, progress * 15 / time);
        return progress > 0 ? Math.max(1, value) : 0;
    }

    /** Signal Tuning Crystal: whether a redstone signal is pausing the machine (server; as of the last tick). */
    public boolean isSignalPaused() {
        return signalPaused;
    }

    public RecipeType<R> recipeType() {
        return recipeTypeInfo().<SingleRecipeInput, R>getType();
    }

    /** The recipe types a Production Port in front of this machine orders for (see {@code ProductionRecipes}). */
    public List<RecipeType<?>> productionRecipeTypes() {
        return List.of(recipeType());
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** The fluid handler pipes see on {@code side} (null: below, where the shaft is, or a machine with no tanks). */
    public @Nullable IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? null : fluidHandler;
    }

    /** The speed below which the machine makes no progress: the layout's minimum, or a machine's current recipe's own. */
    public float requiredRpm() {
        return layout.minRpm();
    }

    /** {@link #requiredRpm} after the fitted Servo Kits (Small Items): what the shaft must reach. */
    public final float effectiveRequiredRpm() {
        return requiredRpm() * upgrades.minRpmFactor();
    }

    /** The shaft's speed, or the Flywheel Upgrade's coasting speed while the shaft is at 0 (never rotation or stress). */
    protected float workingSpeed() {
        float speed = Math.abs(getSpeed());
        return speed == 0 ? upgrades.coastSpeed() : speed;
    }

    /** Saves and syncs the fitted upgrades' state (the Flywheel's momentum). */
    public void syncUpgrades() {
        markDirty();
    }

    /** Server: what the machine is doing now. Client: the last synced state. */
    public State state() {
        if (level != null && level.isClientSide)
            return clientState;
        if (stalled)
            return State.STALLED;
        if (currentRecipe == null)
            return State.IDLE;
        if (signalPaused || fittings.missing() != null)
            return State.PAUSED;
        float speed = workingSpeed();
        if (speed == 0)
            return State.NO_POWER;
        return speed < effectiveRequiredRpm() ? State.TOO_SLOW : State.RUNNING;
    }

    public State clientState() {
        return clientState;
    }

    /** Progress of the current run, 0 to 100 (on the client, as of the last sync). */
    public int progressPercent() {
        int time = level != null && level.isClientSide ? clientTime
            : currentRecipe == null ? 0 : processingTime(currentRecipe);
        return time <= 0 ? 0 : Math.min(100, (int) (progress * 100 / time));
    }

    /** Registers the item handler (all sides) and, for machines with tanks, the fluid handler (not from below). */
    public static <BE extends WorkshopMachineBlockEntity<?>> void registerCapabilities(RegisterCapabilitiesEvent event,
                                                                                       BlockEntityType<BE> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemHandler());
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidHandler(side));
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Belts and chutes facing the machine insert through the item handler, as with the Millstone.
        behaviours.add(new DirectBeltInputBehaviour(this));
        super.addBehaviours(behaviours);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (!isSilent())
                clientTick();
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        upgrades.serverTick();
        upgrades.flywheelTick(Math.abs(getSpeed()), layout.minRpm());
        boolean paused = upgrades.hasEffect(CrystalEffect.SIGNAL) && level.hasNeighborSignal(worldPosition);
        if (paused != signalPaused) {
            signalPaused = paused;
            markDirty();
        }
        processTick();
        sealTick();
        if (lastComparator != 0 || upgrades.hasEffect(CrystalEffect.SIGNAL))
            updateComparator();
    }

    /** Server: a fitted Seal Kit makes the idle machine (no recipe) draw no stress; the network re-counts when that flips. */
    private void sealTick() {
        boolean now = upgrades.hasSeal() && currentRecipe == null;
        if (now == sealedIdle)
            return;
        sealedIdle = now;
        if (hasNetwork())
            getOrCreateNetwork().updateStress();
    }

    /** Whether the network counts none of this machine's stress (Seal Kit fitted and nothing to do); read by the stress mixin. */
    public boolean isSealedIdle() {
        return sealedIdle;
    }

    /** Tells neighbouring comparators when {@link #comparatorSignal} changed (and once more when the crystal is removed). */
    private void updateComparator() {
        int now = comparatorSignal();
        if (now == lastComparator)
            return;
        lastComparator = now;
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }

    /** Runs of the recipe per tick at the present speed if inputs never run short; 0 while the shaft is too slow. */
    @SuppressWarnings("unchecked")
    public double maxRunsPerTick(ProcessingRecipe<?, ?> recipe) {
        float speed = workingSpeed();
        if (speed == 0 || speed < effectiveRequiredRpm())
            return 0;
        if (upgrades.speedCap() > 0)
            speed = Math.min(speed, upgrades.speedCap());
        return speed / REFERENCE_RPM * speedMultiplier() * upgrades.speedFactor() * Lubrications.speedFactor(this)
            / processingTime((R) recipe) * Math.max(1, layout.maxRuns());
    }

    private void processTick() {
        R recipe = activeRecipe();
        if (recipe == null) {
            progress = 0;
            setStalled(false);
            return;
        }
        if (signalPaused || fittings.missing() != null)
            return;
        float speed = workingSpeed();
        if (speed == 0 || speed < effectiveRequiredRpm())
            return;
        // A fitted Governor Kit caps the speed progress is made at (Small Items).
        if (upgrades.speedCap() > 0)
            speed = Math.min(speed, upgrades.speedCap());

        int time = processingTime(recipe);
        if (progress < time) {
            progress = Math.min(time, progress + speed / REFERENCE_RPM * speedMultiplier() * upgrades.speedFactor() * fittings.speedFactor()
                * Lubrications.speedFactor(this));
            // Keep the goggles' percentage roughly current.
            if (level.getGameTime() % 10 == 0)
                dirty = true;
        }
        if (progress < time)
            return;

        int runs = complete(recipe);
        if (runs > 0) {
            progress = 0;
            setStalled(false);
            onRunsCompleted(recipe, runs);
            fittings.used(runs);
        } else {
            // Output is full: keep the progress and try again next tick.
            setStalled(true);
        }
    }

    /** The recipe the inputs hold one run of; searched again only when an input changed. */
    private @Nullable R activeRecipe() {
        if (currentRecipe != null && matches(currentRecipe) && !(inputsChanged && rechecksOnInputChange()))
            return currentRecipe;
        if (!inputsChanged && currentRecipe == null)
            return null;
        inputsChanged = false;
        R found = null;
        for (RecipeHolder<R> holder : recipes())
            if (matches(holder.value())) {
                found = holder.value();
                break;
            }
        if (found != currentRecipe) {
            progress = 0;
            markDirty();
        }
        currentRecipe = found;
        return found;
    }

    /**
     * The recipes this machine looks through; it takes the first that matches. More ingredients come first, then the id: a recipe
     * that needs {@code opal + 2 grit} is tried before one that needs {@code opal + grit}, whatever the load order. Sorted once per
     * recipe type and recipe manager (a reload makes a new manager).
     */
    protected List<RecipeHolder<R>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        RecipeType<R> type = recipeType();
        // The client keeps one manager and swaps its recipes on /reload, so nothing is cached there.
        if (level.isClientSide)
            return mostSpecificFirst(manager.getAllRecipesFor(type));
        synchronized (SORTED) {
            @SuppressWarnings("unchecked")
            List<RecipeHolder<R>> sorted = (List<RecipeHolder<R>>) (List<?>) SORTED
                .computeIfAbsent(manager, m -> new HashMap<>())
                .computeIfAbsent(type, t -> mostSpecificFirst(manager.getAllRecipesFor(type)));
            return sorted;
        }
    }

    private static <T extends ProcessingRecipe<SingleRecipeInput, ?>> List<RecipeHolder<T>> mostSpecificFirst(List<RecipeHolder<T>> recipes) {
        List<RecipeHolder<T>> sorted = new ArrayList<>(recipes);
        sorted.sort(Comparator
            .comparingInt((RecipeHolder<T> holder) -> -(holder.value().getIngredients().size() + holder.value().getFluidIngredients().size()))
            .thenComparing(holder -> holder.id().toString()));
        return List.copyOf(sorted);
    }

    /** Completes as many runs as the inputs, the output room and {@link MachineLayout#maxRuns()} allow. */
    protected int complete(R recipe) {
        int runs = 0;
        while (runs < layout.maxRuns() && matches(recipe)) {
            List<ItemStack> items = new ArrayList<>(rollItemResults(recipe));
            items.addAll(remainders(recipe));
            FluidStack[] tanks = routeFluids(fluidResults(recipe));
            if (tanks == null || !itemsFit(routeOutput(items, true)))
                break;
            consume(recipe);
            for (int i = 0; i < tanks.length; i++)
                outputTanks.get(i).setFluid(tanks[i]);
            for (ItemStack stack : routeOutput(items, false))
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            runs++;
        }
        if (runs > 0)
            markDirty();
        return runs;
    }

    /** The output tanks' contents after adding the results, or null if they don't all fit. */
    private FluidStack @Nullable [] routeFluids(List<FluidStack> results) {
        FluidStack[] tanks = new FluidStack[outputTanks.size()];
        for (int i = 0; i < tanks.length; i++)
            tanks[i] = outputTanks.get(i).getFluid().copy();
        for (FluidStack result : results) {
            if (result.isEmpty())
                continue;
            int target = -1;
            for (int i = 0; i < tanks.length && target < 0; i++)
                if (!tanks[i].isEmpty() && FluidStack.isSameFluidSameComponents(tanks[i], result))
                    target = i;
            for (int i = 0; i < tanks.length && target < 0; i++)
                if (tanks[i].isEmpty())
                    target = i;
            if (target < 0 || tanks[target].getAmount() + result.getAmount() > outputTanks.get(target).getCapacity())
                return null;
            if (tanks[target].isEmpty())
                tanks[target] = result.copy();
            else
                tanks[target].grow(result.getAmount());
        }
        return tanks;
    }

    /** True if every stack fits into the output buffer together (nothing is inserted). */
    protected boolean itemsFit(List<ItemStack> items) {
        if (items.isEmpty())
            return true;
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ItemStack stack : items)
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copy(), false).isEmpty())
                return false;
        return true;
    }

    /** How many items each input slot gives to the ingredients, or null if some ingredient can't be satisfied. */
    protected int @Nullable [] plan(List<Ingredient> ingredients) {
        int slots = inputInv.getSlots();
        int[] left = new int[slots];
        int[] used = new int[slots];
        for (int slot = 0; slot < slots; slot++)
            left[slot] = inputInv.getStackInSlot(slot).getCount();
        for (Ingredient ingredient : ingredients) {
            int found = -1;
            for (int slot = 0; slot < slots && found < 0; slot++)
                if (left[slot] > 0 && ingredient.test(inputInv.getStackInSlot(slot)))
                    found = slot;
            if (found < 0)
                return null;
            left[found]--;
            used[found]++;
        }
        return used;
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    /** Saves the block entity and schedules a client sync (at most every 5 ticks). */
    protected void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    /** The fitted upgrades changed (server): save, sync, and make the network count the new stress. */
    public void onUpgradesChanged() {
        if (!upgrades.hasEffect(CrystalEffect.SIGNAL))
            signalPaused = false;
        markDirty();
        if (level != null && !level.isClientSide && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    /** Stress per RPM of the machine's block, times the fitted upgrades' factors. */
    @Override
    public float calculateStressApplied() {
        float impact = super.calculateStressApplied() * upgrades.stressFactor();
        this.lastStressApplied = impact;
        return impact;
    }

    @Override
    public void destroy() {
        super.destroy();
        fittings.drop();
        for (ItemStack upgrade : upgrades.drops())
            net.minecraft.world.Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5,
                worldPosition.getZ() + 0.5, upgrade);
        ItemHelper.dropContents(level, worldPosition, inputInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.put("Inputs", inputInv.serializeNBT(registries));
        compound.put("Outputs", outputInv.serializeNBT(registries));
        upgrades.write(compound, registries);
        fittings.write(compound, registries);
        if (inputTank != null)
            compound.put("InputTank", inputTank.writeToNBT(registries, new CompoundTag()));
        if (secondTank != null)
            compound.put("SecondTank", secondTank.writeToNBT(registries, new CompoundTag()));
        for (int i = 0; i < outputTanks.size(); i++)
            compound.put("OutputTank" + i, outputTanks.get(i).writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            compound.putInt("State", state().ordinal());
            compound.putInt("Time", currentRecipe == null ? 0 : processingTime(currentRecipe));
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        readInventory(inputInv, compound.getCompound("Inputs"), registries);
        readInventory(outputInv, compound.getCompound("Outputs"), registries);
        upgrades.read(compound, registries);
        fittings.read(compound, registries);
        if (inputTank != null)
            inputTank.readFromNBT(registries, compound.getCompound("InputTank"));
        if (secondTank != null)
            secondTank.readFromNBT(registries, compound.getCompound("SecondTank"));
        for (int i = 0; i < outputTanks.size(); i++)
            outputTanks.get(i).readFromNBT(registries, compound.getCompound("OutputTank" + i));
        if (clientPacket) {
            State[] states = State.values();
            clientState = states[Math.floorMod(compound.getInt("State"), states.length)];
            clientTime = compound.getInt("Time");
        }
        inputsChanged = true;
        super.read(compound, registries, clientPacket);
    }

    /** Loads an inventory saved with any slot count (a layout change keeps what fits). */
    private static void readInventory(ItemStackHandler inventory, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            inventory.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        State state = state();
        Component status = statusText(state);
        tooltip.add(Component.literal("    ").append(status));
        compressionTier.addGoggleLine(tooltip);
        if (compressed && layout.maxRuns() > 1)
            tooltip.add(Component.literal("    ").append(Component.translatable(
                "createevenmorerecipes.workshop.batch", layout.maxRuns())).withStyle(ChatFormatting.DARK_GRAY));
        if (fluidHandler != null)
            containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        upgrades.addGoggleLines(tooltip);
        fittings.goggles(tooltip);
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Slots [0, inputSlots) are the input, the rest the output buffer. */
    private class MachineItems implements IItemHandler {

        private boolean isInput(int slot) {
            return slot < inputInv.getSlots();
        }

        @Override
        public int getSlots() {
            return inputInv.getSlots() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return isInput(slot) ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - inputInv.getSlots());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (!isInput(slot) || !canInsert(slot, stack))
                return stack;
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (!isInput(slot))
                return outputInv.extractItem(slot - inputInv.getSlots(), amount, simulate);
            // An input nothing can use any more (e.g. after a data pack reload) may be taken back.
            ItemStack inSlot = inputInv.getStackInSlot(slot);
            if (inSlot.isEmpty() || canInsert(slot, inSlot))
                return ItemStack.EMPTY;
            return inputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return isInput(slot) ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - inputInv.getSlots());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isInput(slot) && canInsert(slot, stack);
        }
    }

    private boolean usedTogether(FluidStack a, FluidStack b) {
        if (level == null)
            return false;
        for (RecipeHolder<R> holder : recipes()) {
            List<SizedFluidIngredient> fluids = holder.value().getFluidIngredients();
            if (fluids.size() == 2 && (fluids.get(0).ingredient().test(a) && fluids.get(1).ingredient().test(b)
                || fluids.get(0).ingredient().test(b) && fluids.get(1).ingredient().test(a)))
                return true;
        }
        return false;
    }

    /** Tanks: [input] (if any), then the output tanks. */
    private class MachineFluids implements IFluidHandler {

        private List<FluidTank> tanks() {
            List<FluidTank> all = new ArrayList<>(outputTanks.size() + 1);
            if (inputTank != null)
                all.add(inputTank);
            if (secondTank != null)
                all.add(secondTank);
            all.addAll(outputTanks);
            return all;
        }

        /**
         * With two input tanks: the one already holding this fluid, else an empty one, but next to another fluid only when
         * some recipe uses both (so a wrong fluid cannot block the second tank).
         */
        private @Nullable FluidTank tankFor(FluidStack stack) {
            if (inputTank == null || secondTank == null || stack.isEmpty())
                return null;
            if (FluidStack.isSameFluidSameComponents(inputTank.getFluid(), stack))
                return inputTank;
            if (FluidStack.isSameFluidSameComponents(secondTank.getFluid(), stack))
                return secondTank;
            if (inputTank.isEmpty())
                return (secondTank.isEmpty() ? acceptsFluid(stack) : usedTogether(stack, secondTank.getFluid())) ? inputTank : null;
            return secondTank.isEmpty() && usedTogether(stack, inputTank.getFluid()) ? secondTank : null;
        }

        private boolean secondStuck() {
            return secondTank != null && !secondTank.isEmpty() && !acceptsFluid(secondTank.getFluid());
        }

        private boolean accepts(FluidStack stack) {
            if (secondTank != null)
                return tankFor(stack) != null;
            if (inputTank == null || stack.isEmpty())
                return false;
            if (!inputTank.isEmpty())
                return FluidStack.isSameFluidSameComponents(inputTank.getFluid(), stack);
            return acceptsFluid(stack);
        }

        /** Input the machine can't use (no recipe takes it, e.g. after a reload) can be drained so it never jams. */
        private boolean inputStuck() {
            return inputTank != null && !inputTank.isEmpty() && !acceptsFluid(inputTank.getFluid());
        }

        @Override
        public int getTanks() {
            return (inputTank != null ? 1 : 0) + (secondTank != null ? 1 : 0) + outputTanks.size();
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks().get(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tanks().get(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return inputTank != null && tank < (secondTank != null ? 2 : 1) && accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (secondTank != null) {
                FluidTank target = tankFor(resource);
                return target == null ? 0 : target.fill(resource, action);
            }
            return accepts(resource) ? inputTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : outputTanks) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            FluidStack stuck = inputStuck() ? inputTank.drain(resource, action) : FluidStack.EMPTY;
            return stuck.isEmpty() && secondStuck() ? secondTank.drain(resource, action) : stuck;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : outputTanks) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            FluidStack stuck = inputStuck() ? inputTank.drain(maxDrain, action) : FluidStack.EMPTY;
            return stuck.isEmpty() && secondStuck() ? secondTank.drain(maxDrain, action) : stuck;
        }
    }
}
