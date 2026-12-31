package com.more_recipes.even_more_recipes.parallel.assembly;

import com.more_recipes.even_more_recipes.maintenance.MachineBuffs;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.fluids.transfer.FillingRecipe;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerApplicationRecipe;
import com.simibubi.create.content.kinetics.press.PressingRecipe;
import com.simibubi.create.content.kinetics.saw.CuttingRecipe;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe.SequencedAssembly;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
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
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

/**
 * Assembly Station: runs a whole Create Sequenced Assembly recipe on its own, on up to {@value #WORK_SLOTS} items at
 * once, instead of a belt line of deployers, spouts, presses and saws.
 * <ul>
 * <li>The filter slot on top picks the result; the recipe is the first {@code create:sequenced_assembly} (by id)
 * whose main result is that item.</li>
 * <li>Funnels, belts, pipes and arms supply it: the recipe's base item goes to a work slot, items a deploying step
 * uses go to the supplies, fluids a filling step uses go to the tanks. Only finished items can be taken out.</li>
 * <li>Each work item does its next step once it has the step's supplies; a step takes {@value #WORK_PER_STEP} / RPM
 * ticks. Deploying uses up (or damages) a supply item, filling drains the tanks, pressing and cutting need nothing.
 * Step types from other mods stall the item.</li>
 * <li>Steps advance with our own copy of Create's (private) sequenced-assembly logic rather than Create's
 * {@code enforceNextResult}, which is shared state and not safe with several items in flight.</li>
 * </ul>
 * The Routed and Compressed stations have {@value #ROUTED_LANES} lanes, each with its own work slots and its own
 * route: the item it makes (empty uses the filter on top), the packages it opens, and where the results are sent.
 * Supplies, tanks and outputs are shared. A package a lane accepts is opened into that lane: its base items feed the
 * lane's work slots, its supplies the shared supplies, and anything else passes through. When the lane has nothing
 * left to do, its results (and any unused supplies from the package) are packed and addressed for the lane's output.
 */
public class AssemblyStationBlockEntity extends KineticBlockEntity implements CompressedMachine, RoutedMachine, LubricatedMachine {

    /** Work slots per lane. */
    public static final int WORK_SLOTS = 4;
    public static final int SUPPLY_SLOTS = 9;
    public static final int OUTPUT_SLOTS = 9;
    public static final int TANK_CAPACITY = 4000;
    /** RPM × ticks per step: 10 ticks at 256 RPM, 160 at 16 RPM. */
    public static final int WORK_PER_STEP = 2560;
    /** Most of one supply item the station takes. */
    public static final int SUPPLY_LIMIT = 64;
    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 12;

    /** Routed (and Compressed): three lanes, twice the outputs. */
    public static final int ROUTED_LANES = 3;
    public static final int ROUTED_OUTPUT_SLOTS = 18;

    // The Compressed Assembly Station: 6 work slots per lane, 3x the outputs, 2x the speed, 10x the tanks (like
    // compressed fluid tanks), 4x the supply limit; 8x the stress (CompressedMachine).
    public static final int COMPRESSED_WORK_SLOTS = 6;
    public static final int COMPRESSED_OUTPUT_SLOTS = 27;
    public static final int COMPRESSED_TANK_CAPACITY = 40000;
    public static final int COMPRESSED_WORK_PER_STEP = WORK_PER_STEP / SPEED_MULTIPLIER;
    public static final int COMPRESSED_SUPPLY_LIMIT = 256;

    private final ParallelTier tier;
    /** This station's sizes: the constants above, or their ROUTED_ / COMPRESSED_ versions. */
    public final int lanes, laneSlots, workSlots, outputSlots, workPerStep, supplyLimit;

    public final ItemStackHandler workInv;
    public final ItemStackHandler supplyInv;
    public final ItemStackHandler outputInv;
    public final FluidTank[] tanks;
    public final IItemHandler itemCapability;
    public final IFluidHandler fluidCapability;

    private final float[] progress;
    /** A work slot holding a finished item that didn't fit in the output yet. */
    private final boolean[] done;
    private FilteringBehaviour filtering;
    private boolean syncPending;

    // Per lane: the recipe, cached by the result filter it was resolved for and the recipe manager it came from.
    private final RecipeHolder<SequencedAssemblyRecipe>[] recipes;
    private final ItemStack[] recipeFilters;
    private final RecipeManager[] recipeFrom;

    // Per lane, while it works on an opened package: where the results go (null when not packing), the package
    // style, the package's contents not taken in yet, and the results so far.
    private final LaneRoutes routes;
    private final String[] address;
    private final ItemStack[] style;
    private final List<ItemStack>[] pending;
    private final List<ItemStack>[] results;

    /** Nothing here is used by Create's constructor (addBehaviours only sets {@link #filtering}), so it can wait. */
    @SuppressWarnings("unchecked")
    public AssemblyStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state);
        this.tier = tier;
        lanes = tier.routed() ? ROUTED_LANES : 1;
        laneSlots = tier.compressed() ? COMPRESSED_WORK_SLOTS : WORK_SLOTS;
        workSlots = lanes * laneSlots;
        outputSlots = tier.pick(OUTPUT_SLOTS, ROUTED_OUTPUT_SLOTS, COMPRESSED_OUTPUT_SLOTS);
        workPerStep = tier.compressed() ? COMPRESSED_WORK_PER_STEP : WORK_PER_STEP;
        supplyLimit = tier.compressed() ? COMPRESSED_SUPPLY_LIMIT : SUPPLY_LIMIT;
        int tankCapacity = tier.compressed() ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;

        workInv = new ItemStackHandler(workSlots) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        supplyInv = new ItemStackHandler(SUPPLY_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        outputInv = new ItemStackHandler(outputSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                inventoryChanged();
            }
        };
        tanks = new FluidTank[] {tank(tankCapacity), tank(tankCapacity)};
        itemCapability = new StationInventory();
        fluidCapability = new StationTanks();
        progress = new float[workSlots];
        done = new boolean[workSlots];

        recipes = new RecipeHolder[lanes];
        recipeFilters = new ItemStack[lanes];
        recipeFrom = new RecipeManager[lanes];
        routes = new LaneRoutes(lanes);
        address = new String[lanes];
        style = new ItemStack[lanes];
        pending = new List[lanes];
        results = new List[lanes];
        for (int lane = 0; lane < lanes; lane++) {
            style[lane] = ItemStack.EMPTY;
            pending[lane] = new ArrayList<>();
            results[lane] = new ArrayList<>();
        }
    }

    @Override
    public boolean isCompressed() {
        return tier.compressed();
    }

    public ParallelTier tier() {
        return tier;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event, BlockEntityType<AssemblyStationBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.itemCapability);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, type, (be, side) -> be.fluidCapability);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == Direction.UP));
        behaviours.add(filtering);
        behaviours.add(new DirectBeltInputBehaviour(this));
        super.addBehaviours(behaviours);
    }

    // --- recipe ---------------------------------------------------------------------------------------------------

    public int laneOf(int workSlot) {
        return workSlot / laneSlots;
    }

    /** The item lane {@code lane} makes: its route's result, or the filter on top. */
    public ItemStack resultFilter(int lane) {
        if (tier.routed()) {
            Item result = route(lane).result();
            if (result != Items.AIR)
                return new ItemStack(result);
        }
        return filtering == null ? ItemStack.EMPTY : filtering.getFilter();
    }

    /**
     * The sequenced assembly recipe whose main result is the lane's result item (or is accepted by the lane's filter item), or null. Cached by filter stack
     * rather than by Create's filter callback, which only fires on the server: the client gets its filter through
     * {@code read}. The client never caches, because its recipe manager is the same object across {@code /reload}.
     */
    @Nullable
    @SuppressWarnings({"unchecked", "rawtypes"})
    public RecipeHolder<SequencedAssemblyRecipe> recipe(int lane) {
        if (level == null)
            return null;
        RecipeManager manager = level.getRecipeManager();
        ItemStack filter = resultFilter(lane);
        if (level.isClientSide || recipeFrom[lane] != manager || recipeFilters[lane] == null
            || !ItemStack.isSameItemSameComponents(recipeFilters[lane], filter)) {
            recipeFrom[lane] = manager;
            recipeFilters[lane] = filter.copy();
            recipes[lane] = null;
            if (!filter.isEmpty()) {
                List<RecipeHolder<SequencedAssemblyRecipe>> all = manager.getAllRecipesFor(
                    (RecipeType<SequencedAssemblyRecipe>) (RecipeType) AllRecipeTypes.SEQUENCED_ASSEMBLY.getType());
                // A Create filter item (List, Attribute, Package) is a matcher, not a result: it picks the first recipe
                // whose main result it accepts. Any other item must be the main result itself.
                FilterItemStack matcher = filter.getItem() instanceof FilterItem ? FilterItemStack.of(filter) : null;
                recipes[lane] = all.stream()
                    .filter(r -> !r.value().resultPool.isEmpty()
                        && (matcher != null ? matcher.test(level, r.value().resultPool.getFirst().getStack())
                            : ItemStack.isSameItem(r.value().resultPool.getFirst().getStack(), filter)))
                    .min(Comparator.comparing(r -> r.id().toString()))
                    .orElse(null);
            }
        }
        return recipes[lane];
    }

    /** Steps done on this item so far, or -1 if it isn't (a stage of) the current recipe. */
    private int stepOf(ItemStack stack, RecipeHolder<SequencedAssemblyRecipe> recipe) {
        SequencedAssembly progress = stack.get(AllDataComponents.SEQUENCED_ASSEMBLY);
        if (progress != null)
            return progress.id().equals(recipe.id()) && ItemStack.isSameItem(stack, recipe.value().getTransitionalItem())
                ? progress.step() : -1;
        return recipe.value().getIngredient().test(stack) ? 0 : -1;
    }

    private static ProcessingRecipe<?, ?> step(SequencedAssemblyRecipe recipe, int step) {
        List<SequencedRecipe<?>> sequence = recipe.getSequence();
        return sequence.get(step % sequence.size()).getRecipe();
    }

    private static int totalSteps(SequencedAssemblyRecipe recipe) {
        return recipe.getSequence().size() * Math.max(1, recipe.getLoops());
    }

    // --- work -----------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (syncPending) {
            syncPending = false;
            sendData();
        }

        flushDone();
        for (int lane = 0; lane < lanes; lane++)
            if (address[lane] != null) {
                feed(lane);
                if (laneFinished(lane))
                    finishLane(lane);
            }

        float speed = Math.abs(getSpeed());
        if (speed == 0)
            return;
        for (int slot = 0; slot < workSlots; slot++) {
            ItemStack item = workInv.getStackInSlot(slot);
            if (item.isEmpty() || done[slot])
                continue;
            int lane = laneOf(slot);
            RecipeHolder<SequencedAssemblyRecipe> recipe = recipe(lane);
            int step = recipe == null ? -1 : stepOf(item, recipe);
            // A packing lane keeps its byproducts, so it doesn't need room in the output.
            if (step < 0 || missing(recipe.value(), step) != null || address[lane] == null && !outputRoom()) {
                progress[slot] = 0;
                continue;
            }
            progress[slot] += speed * Lubrications.speedFactor(this);
            if (progress[slot] >= workPerStep) {
                progress[slot] = 0;
                perform(slot, item, step, recipe);
            }
        }
    }

    /** What step {@code step} still needs (a supply item or fluid), or null if it can run now. */
    @Nullable
    private Component missing(SequencedAssemblyRecipe recipe, int step) {
        ProcessingRecipe<?, ?> r = step(recipe, step);
        if (r instanceof DeployerApplicationRecipe deploying)
            return supplySlot(deploying.getRequiredHeldItem()) < 0 ? name(deploying.getRequiredHeldItem()) : null;
        if (r instanceof FillingRecipe filling)
            return tankFor(filling.getRequiredFluid()) == null ? fluidName(filling.getRequiredFluid()) : null;
        if (r instanceof PressingRecipe || r instanceof CuttingRecipe)
            return null;
        return Component.translatable("createevenmorerecipes.assembly_station.unsupported_step");
    }

    private void perform(int slot, ItemStack item, int step, RecipeHolder<SequencedAssemblyRecipe> holder) {
        SequencedAssemblyRecipe recipe = holder.value();
        ProcessingRecipe<?, ?> r = step(recipe, step);
        RandomSource random = level.random;
        int lane = laneOf(slot);

        if (r instanceof DeployerApplicationRecipe deploying)
            useSupply(lane, supplySlot(deploying.getRequiredHeldItem()), deploying.shouldKeepHeldItem());
        if (r instanceof FillingRecipe filling) {
            FluidTank tank = tankFor(filling.getRequiredFluid());
            if (tank != null)
                tank.drain(filling.getRequiredFluid().amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        // Step byproducts (result 0 is the transitional item, replaced below).
        List<ProcessingOutput> outputs = r.getRollableResults();
        for (int i = 1; i < outputs.size(); i++)
            toOutput(lane, outputs.get(i).rollOutput(random));

        int size = recipe.getSequence().size();
        ItemStack next;
        if ((step + 1f) / size >= Math.max(1, recipe.getLoops())) {
            next = rollResult(recipe, random);
            done[slot] = true;
        } else {
            next = recipe.getTransitionalItem().copyWithCount(1);
            next.set(AllDataComponents.SEQUENCED_ASSEMBLY,
                new SequencedAssembly(holder.id(), step + 1, (step + 1f) / totalSteps(recipe)));
        }
        workInv.setStackInSlot(slot, next);
        flushDone();
    }

    /** Create's private {@code SequencedAssemblyRecipe.rollResult}: one weighted pick from the result pool. */
    private static ItemStack rollResult(SequencedAssemblyRecipe recipe, RandomSource random) {
        float total = 0;
        for (ProcessingOutput entry : recipe.resultPool)
            total += entry.getChance();
        float roll = random.nextFloat() * total;
        for (ProcessingOutput entry : recipe.resultPool) {
            roll -= entry.getChance();
            if (roll < 0)
                return entry.getStack().copy();
        }
        return ItemStack.EMPTY;
    }

    private void useSupply(int lane, int slot, boolean keep) {
        if (slot < 0)
            return;
        ItemStack supply = supplyInv.getStackInSlot(slot);
        if (supply.isDamageableItem()) {
            if (MachineBuffs.wearDamage(this, 1, level.random) <= 0)
                return; // Maintenance Cutting Fluid
            ItemStack used = supply.copy();
            used.hurtAndBreak(1, (ServerLevel) level, null, item -> {});
            supplyInv.setStackInSlot(slot, used);
            return;
        }
        if (keep)
            return;
        ItemStack remainder = supply.getCraftingRemainingItem();
        supplyInv.extractItem(slot, 1, false);
        if (!remainder.isEmpty())
            toOutput(lane, remainder);
    }

    /** A lane's byproduct: into its results while it is packing, otherwise into the output. */
    private void toOutput(int lane, ItemStack stack) {
        if (stack.isEmpty())
            return;
        if (address[lane] != null) {
            results[lane].add(stack);
            setChanged();
            return;
        }
        ItemStack left = ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        if (!left.isEmpty())
            Block.popResource(level, worldPosition.above(), left);
    }

    /** Finished items move from their work slot to the output (or the lane's results) as soon as there's room. */
    private void flushDone() {
        for (int slot = 0; slot < workSlots; slot++) {
            if (!done[slot])
                continue;
            ItemStack item = workInv.getStackInSlot(slot);
            if (item.isEmpty()) {
                done[slot] = false;
                continue;
            }
            int lane = laneOf(slot);
            if (address[lane] != null) {
                results[lane].add(item.copy());
            } else {
                if (!ItemHandlerHelper.insertItemStacked(outputInv, item.copy(), true).isEmpty())
                    continue;
                ItemHandlerHelper.insertItemStacked(outputInv, item.copy(), false);
            }
            done[slot] = false;
            workInv.setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    /** Room for a step's byproducts: at least two free output slots. */
    private boolean outputRoom() {
        return freeOutputSlots() >= 2;
    }

    private int freeOutputSlots() {
        int free = 0;
        for (int i = 0; i < outputSlots; i++)
            if (outputInv.getStackInSlot(i).isEmpty())
                free++;
        return free;
    }

    void clearDone() {
        for (int slot = 0; slot < workSlots; slot++)
            if (workInv.getStackInSlot(slot).isEmpty())
                done[slot] = false;
    }

    private int supplySlot(Ingredient ingredient) {
        for (int slot = 0; slot < SUPPLY_SLOTS; slot++) {
            ItemStack stack = supplyInv.getStackInSlot(slot);
            if (!stack.isEmpty() && ingredient.test(stack))
                return slot;
        }
        return -1;
    }

    @Nullable
    private FluidTank tankFor(SizedFluidIngredient fluid) {
        for (FluidTank tank : tanks)
            if (fluid.test(tank.getFluid()))
                return tank;
        return null;
    }

    // --- packages (Routed and Compressed) -------------------------------------------------------------------------

    private boolean laneEmpty(int lane) {
        for (int slot = lane * laneSlots; slot < (lane + 1) * laneSlots; slot++)
            if (!workInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    /** Opens {@code box} into the first idle lane whose route accepts it. Returns whether one did. */
    private boolean acceptPackage(ItemStack box, boolean simulate) {
        if (!tier.routed() || PackageProcessing.isDone(box, worldPosition))
            return false;
        for (int lane = 0; lane < lanes; lane++) {
            LaneRoute route = route(lane);
            if (address[lane] != null || !route.accepts(box) || !laneEmpty(lane))
                continue;
            if (!simulate) {
                pending[lane].clear();
                for (ItemStack stack : PackageProcessing.contents(box))
                    pending[lane].add(stack.copy());
                results[lane].clear();
                address[lane] = route.outputFor(PackageItem.getAddress(box));
                style[lane] = box.copyWithCount(1);
                inventoryChanged();
            }
            return true;
        }
        return false;
    }

    /**
     * Moves an opened package's contents into the station: base items into the lane's free work slots, supplies
     * into the shared supplies (as far as the limit allows), and anything the recipe doesn't use into the results.
     */
    private void feed(int lane) {
        RecipeHolder<SequencedAssemblyRecipe> recipe = recipe(lane);
        List<ItemStack> list = pending[lane];
        boolean changed = false;
        for (int i = 0; i < list.size(); i++) {
            ItemStack stack = list.get(i);
            int before = stack.getCount();
            if (recipe == null) {
                results[lane].add(stack.copy());
                stack.setCount(0);
            } else if (stepOf(stack, recipe) >= 0) {
                for (int slot = lane * laneSlots; slot < (lane + 1) * laneSlots && !stack.isEmpty(); slot++)
                    if (workInv.getStackInSlot(slot).isEmpty() && !done[slot])
                        workInv.setStackInSlot(slot, stack.split(1));
            } else if (isSupply(stack, recipe.value())) {
                int allowed = Math.min(stack.getCount(), supplyRoom(stack));
                if (allowed > 0) {
                    ItemStack left = ItemHandlerHelper.insertItemStacked(supplyInv, stack.copyWithCount(allowed), false);
                    stack.shrink(allowed - left.getCount());
                }
            } else {
                results[lane].add(stack.copy());
                stack.setCount(0);
            }
            changed |= stack.getCount() != before;
        }
        list.removeIf(ItemStack::isEmpty);
        if (changed)
            setChanged();
    }

    /** No base items left to take in and nothing in the lane's work slots. */
    private boolean laneFinished(int lane) {
        RecipeHolder<SequencedAssemblyRecipe> recipe = recipe(lane);
        if (recipe != null)
            for (ItemStack stack : pending[lane])
                if (stepOf(stack, recipe) >= 0)
                    return false;
        return laneEmpty(lane);
    }

    /** Packs the lane's results and unused supplies into the output, if there is room for every package. */
    private void finishLane(int lane) {
        List<ItemStack> all = new ArrayList<>(results[lane]);
        all.addAll(pending[lane]);
        List<ItemStack> packages = all.isEmpty() ? List.of()
            : PackageProcessing.pack(all, style[lane], address[lane], worldPosition);
        if (freeOutputSlots() < packages.size())
            return;
        for (ItemStack box : packages)
            ItemHandlerHelper.insertItem(outputInv, box, false);
        address[lane] = null;
        style[lane] = ItemStack.EMPTY;
        pending[lane].clear();
        results[lane].clear();
        inventoryChanged();
    }

    // --- what the station accepts ---------------------------------------------------------------------------------

    private boolean isSupply(ItemStack stack, SequencedAssemblyRecipe recipe) {
        for (SequencedRecipe<?> step : recipe.getSequence())
            if (step.getRecipe() instanceof DeployerApplicationRecipe deploying && deploying.getRequiredHeldItem().test(stack))
                return true;
        return false;
    }

    private boolean isStepFluid(FluidStack fluid, SequencedAssemblyRecipe recipe) {
        for (SequencedRecipe<?> step : recipe.getSequence())
            if (step.getRecipe() instanceof FillingRecipe filling && filling.getRequiredFluid().ingredient().test(fluid))
                return true;
        return false;
    }

    /** A supply of some lane's recipe that isn't any lane's base item. */
    private boolean isAnySupply(ItemStack stack) {
        boolean supply = false;
        for (int lane = 0; lane < lanes; lane++) {
            RecipeHolder<SequencedAssemblyRecipe> recipe = recipe(lane);
            if (recipe == null)
                continue;
            if (stepOf(stack, recipe) >= 0)
                return false;
            supply |= isSupply(stack, recipe.value());
        }
        return supply;
    }

    private int supplyRoom(ItemStack stack) {
        int held = 0;
        for (int slot = 0; slot < SUPPLY_SLOTS; slot++)
            if (ItemStack.isSameItemSameComponents(supplyInv.getStackInSlot(slot), stack))
                held += supplyInv.getStackInSlot(slot).getCount();
        return Math.max(0, supplyLimit - held);
    }

    private FluidTank tank(int capacity) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                inventoryChanged();
            }
        };
    }

    private void inventoryChanged() {
        setChanged();
        syncPending = true;
    }

    // --- routes ---------------------------------------------------------------------------------------------------

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return lanes;
    }

    @Override
    public LaneRoute route(int index) {
        return routes.get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        routes.set(index, route);
        notifyUpdate();
    }

    @Override
    public boolean routesResult() {
        return true;
    }

    // --- saving, dropping, goggles --------------------------------------------------------------------------------

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, workInv);
        ItemHelper.dropContents(level, worldPosition, supplyInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
        // An opened package's contents and results come back as they are.
        for (int lane = 0; lane < lanes; lane++) {
            for (ItemStack stack : pending[lane])
                Block.popResource(level, worldPosition, stack);
            for (ItemStack stack : results[lane])
                Block.popResource(level, worldPosition, stack);
        }
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.put("Work", workInv.serializeNBT(registries));
        compound.put("Supplies", supplyInv.serializeNBT(registries));
        compound.put("Output", outputInv.serializeNBT(registries));
        for (int i = 0; i < tanks.length; i++)
            compound.put("Tank" + i, tanks[i].writeToNBT(registries, new CompoundTag()));
        for (int i = 0; i < workSlots; i++) {
            compound.putFloat("Progress" + i, progress[i]);
            compound.putBoolean("Done" + i, done[i]);
        }
        if (tier.routed()) {
            routes.write(compound);
            ListTag lanesTag = new ListTag();
            for (int lane = 0; lane < lanes; lane++) {
                CompoundTag entry = new CompoundTag();
                if (address[lane] != null) {
                    entry.putString("Address", address[lane]);
                    if (!style[lane].isEmpty())
                        entry.put("Style", style[lane].save(registries));
                    entry.put("Pending", saveList(pending[lane], registries));
                    entry.put("Results", saveList(results[lane], registries));
                }
                lanesTag.add(entry);
            }
            compound.put("LanePacking", lanesTag);
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        load(workInv, compound.getCompound("Work"), registries);
        load(supplyInv, compound.getCompound("Supplies"), registries);
        load(outputInv, compound.getCompound("Output"), registries);
        for (int i = 0; i < tanks.length; i++)
            tanks[i].readFromNBT(registries, compound.getCompound("Tank" + i));
        for (int i = 0; i < workSlots; i++) {
            progress[i] = compound.getFloat("Progress" + i);
            done[i] = compound.getBoolean("Done" + i);
        }
        if (tier.routed()) {
            routes.read(compound);
            ListTag lanesTag = compound.getList("LanePacking", Tag.TAG_COMPOUND);
            for (int lane = 0; lane < lanes; lane++) {
                CompoundTag entry = lane < lanesTag.size() ? lanesTag.getCompound(lane) : new CompoundTag();
                address[lane] = entry.contains("Address") ? entry.getString("Address") : null;
                style[lane] = ItemStack.parseOptional(registries, entry.getCompound("Style"));
                readList(pending[lane], entry.getList("Pending", Tag.TAG_COMPOUND), registries);
                readList(results[lane], entry.getList("Results", Tag.TAG_COMPOUND), registries);
            }
        }
        super.read(compound, registries, clientPacket);
    }

    /** Loads an inventory saved with a different size (the Compressed station had 16 work and 18 output slots). */
    private static void load(ItemStackHandler inv, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inv.getSlots(); slot++)
            inv.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    private static ListTag saveList(List<ItemStack> stacks, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (ItemStack stack : stacks)
            if (!stack.isEmpty())
                list.add(stack.save(registries));
        return list;
    }

    private static void readList(List<ItemStack> into, ListTag list, HolderLookup.Provider registries) {
        into.clear();
        for (int i = 0; i < list.size(); i++)
            ItemStack.parse(registries, list.getCompound(i)).ifPresent(into::add);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable(getBlockState().getBlock().getDescriptionId())));
        for (int lane = 0; lane < lanes; lane++) {
            ItemStack filter = resultFilter(lane);
            RecipeHolder<SequencedAssemblyRecipe> holder = recipe(lane);
            Component head;
            ChatFormatting colour;
            if (filter.isEmpty()) {
                head = Component.translatable("createevenmorerecipes.assembly_station.no_filter");
                colour = ChatFormatting.GRAY;
            } else if (holder == null) {
                head = Component.translatable("createevenmorerecipes.assembly_station.no_recipe", filter.getHoverName());
                colour = ChatFormatting.RED;
            } else {
                head = Component.translatable("createevenmorerecipes.assembly_station.making", filter.getHoverName());
                colour = ChatFormatting.GRAY;
            }
            if (lanes > 1)
                head = Component.translatable("createevenmorerecipes.assembly_station.lane", lane + 1, head);
            tooltip.add(line(head, colour));
            if (address[lane] != null)
                tooltip.add(line(Component.translatable("createevenmorerecipes.assembly_station.packing",
                    address[lane].isEmpty() ? "-" : "#" + address[lane]), ChatFormatting.AQUA));
            if (holder == null)
                continue;
            SequencedAssemblyRecipe recipe = holder.value();
            for (int slot = lane * laneSlots; slot < (lane + 1) * laneSlots; slot++) {
                ItemStack item = workInv.getStackInSlot(slot);
                if (item.isEmpty() || done[slot])
                    continue;
                int step = stepOf(item, holder);
                if (step < 0)
                    continue;
                Component need = missing(recipe, step);
                Component status = Component.translatable("createevenmorerecipes.assembly_station.step", step + 1, totalSteps(recipe));
                if (need != null)
                    status = status.copy().append(" ").append(Component.translatable("createevenmorerecipes.assembly_station.needs", need));
                tooltip.add(line(status, need == null ? ChatFormatting.GREEN : ChatFormatting.GOLD));
            }
        }
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component name(Ingredient ingredient) {
        ItemStack[] options = ingredient.getItems();
        return options.length > 0 ? options[0].getHoverName() : Component.literal("?");
    }

    private static Component fluidName(SizedFluidIngredient fluid) {
        FluidStack[] options = fluid.getFluids();
        return options.length > 0
            ? Component.literal(fluid.amount() + " mB ").append(options[0].getHoverName())
            : Component.literal(fluid.amount() + " mB");
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // --- capabilities ---------------------------------------------------------------------------------------------

    /**
     * Work slots (the recipe's base or in-progress item), then supplies, then outputs (the only extractable ones). On
     * the Routed stations a package goes in through the first slot when a lane opens it.
     */
    private class StationInventory extends CombinedInvWrapper {

        StationInventory() {
            super(workInv, supplyInv, outputInv);
        }

        private IItemHandler part(int slot) {
            return getHandlerFromIndex(getIndexForSlot(slot));
        }

        private boolean accepts(int slot, ItemStack stack) {
            if (stack.isEmpty())
                return false;
            IItemHandler part = part(slot);
            if (part == workInv) {
                int work = getSlotFromIndex(slot, getIndexForSlot(slot));
                int lane = laneOf(work);
                RecipeHolder<SequencedAssemblyRecipe> holder = recipe(lane);
                // A lane working on a package only takes that package's items.
                return holder != null && address[lane] == null && stepOf(stack, holder) >= 0 && !done[work];
            }
            if (part == supplyInv)
                return isAnySupply(stack);
            return false;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (tier.routed() && PackageItem.isPackage(stack))
                return slot == 0 && acceptPackage(stack, true);
            return accepts(slot, stack) && super.isItemValid(slot, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (tier.routed() && PackageItem.isPackage(stack)) {
                if (slot != 0 || stack.getCount() != 1 || !acceptPackage(stack, simulate))
                    return stack;
                return ItemStack.EMPTY;
            }
            if (!accepts(slot, stack))
                return stack;
            if (part(slot) == supplyInv) {
                int allowed = Math.min(stack.getCount(), supplyRoom(stack));
                if (allowed <= 0)
                    return stack;
                ItemStack leftover = super.insertItem(slot, stack.copyWithCount(allowed), simulate);
                return stack.copyWithCount(stack.getCount() - allowed + leftover.getCount());
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (part(slot) != outputInv)
                return ItemStack.EMPTY;
            return super.extractItem(slot, amount, simulate);
        }
    }

    /** Two tanks that take only fluids a filling step of a lane's recipe uses. */
    private class StationTanks implements IFluidHandler {

        @Override
        public int getTanks() {
            return tanks.length;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tanks[tank].getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tanks[tank].getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            for (int lane = 0; lane < lanes; lane++) {
                RecipeHolder<SequencedAssemblyRecipe> holder = recipe(lane);
                if (holder != null && isStepFluid(stack, holder.value()))
                    return true;
            }
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || !isFluidValid(0, resource))
                return 0;
            // Top up a tank of the same fluid first, then use an empty one.
            for (FluidTank tank : tanks)
                if (FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                    return tank.fill(resource, action);
            for (FluidTank tank : tanks)
                if (tank.isEmpty())
                    return tank.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            for (FluidTank tank : tanks)
                if (FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                    return tank.drain(resource, action);
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : tanks)
                if (!tank.isEmpty())
                    return tank.drain(maxDrain, action);
            return FluidStack.EMPTY;
        }
    }
}
