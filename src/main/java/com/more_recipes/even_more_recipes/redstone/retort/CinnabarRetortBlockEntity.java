package com.more_recipes.even_more_recipes.redstone.retort;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.heat.BlastGrade;
import com.more_recipes.even_more_recipes.foundry.heat.HotBlastTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureBand;
import com.more_recipes.even_more_recipes.foundry.heat.TemperatureSource;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.more_recipes.even_more_recipes.redstone.recipe.RetortingRecipe;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Cinnabar Retort (R1 of the Redstone Synthesis update): a cast iron vessel that cooks Purified Cinnabar into
 * Quicksilver and Sulfur (recipe type {@code retorting}).
 * <p>
 * <b>Fuel.</b> The fuel slot takes Coke ({@code #c:coal_coke}); 1 Coke burns {@value #COKE_TICKS} ticks. It lights a new
 * Coke only while some recipe has its ingredients, the outputs are not stalled and no redstone signal is given.
 * <p>
 * <b>Temperature.</b> Every {@value Temperature#UPDATE_INTERVAL} ticks, while a Coke burns, the target is
 * {@value #BASE_TARGET} with no air, {@value #AIR_TARGET} with Bellows air (strength at least 0.5 within
 * {@link Temperature#AIR_TIMEOUT}) and {@value #BLAST_TARGET} with a hot blast too (a blast of strength at least 0.5
 * counts as air); otherwise ambient. {@link Temperature#step} moves toward it.
 * <p>
 * <b>Recipes.</b> Of the recipes the six input slots satisfy, the hottest one the temperature reaches runs (else the
 * coolest unreached one is shown); re-picked every {@value #PICK_INTERVAL} ticks and when the inputs change. Progress
 * only counts at or above the recipe's {@code min_temperature}; above {@value #FAST_ABOVE} it is x{@value #FAST_FACTOR}.
 * A finished cycle waits (stalled) until its outputs fit.
 * <p>
 * <b>Tiers.</b> {@code speed} (progress multiplier), {@code batch} (cycles run at once), the slot counts and the tank
 * size are constructor arguments (Compressed Cinnabar Retort). The Parallel / Routed rows ({@link RetortTiers}) use
 * this class for the master AND the two lane blocks: a lane has its own inventories and tank but no fuel, air or hot
 * blast, and reads its master's temperature ({@link #temperature()} forwards). The master burns for the whole row.
 * A Routed one ({@code routed}) also takes packages its lane's route accepts and retorts them as a job.
 */
public class CinnabarRetortBlockEntity extends SmartBlockEntity
    implements BellowsTarget, HotBlastTarget, TemperatureSource, IHaveGoggleInformation, RoutedMachine {

    public static final int INPUT_SLOTS = 6;
    public static final int OUTPUT_SLOTS = 2;
    public static final int TANK_CAPACITY = 4000;
    public static final int COKE_TICKS = 1600;
    public static final int BASE_TARGET = 600;
    public static final int AIR_TARGET = 950;
    public static final int BLAST_TARGET = 1150;
    public static final float MIN_AIR = 0.5f;
    public static final int FAST_ABOVE = 1100;
    public static final float FAST_FACTOR = 1.5f;
    public static final int PICK_INTERVAL = 10;

    public static final TagKey<Item> COKE = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:coal_coke"));

    public enum State { IDLE, TOO_COLD, RETORTING, STALLED, NO_FUEL }

    public final ItemStackHandler inputInv;
    public final ItemStackHandler fuelInv;
    public final ItemStackHandler outputInv;
    public final FluidTank tank;
    private final IFluidHandler fluidHandler = new DrainOnly();
    private final IItemHandler topHandler = new InHandler();
    private final IItemHandler bottomHandler = new OutHandler();

    private final float speed;
    private final int batch;
    private final int tankCapacity;
    private final boolean routed;
    private LaneRoutes routes;
    // A package job (Routed): the input slot of the package, with the plan's needed temperature and time in needs / recipeTime.
    private boolean job;
    private int jobSlot = -1;

    private long airTick = Long.MIN_VALUE / 2;
    private float airSum;
    private long blastTick = Long.MIN_VALUE / 2;
    private float blastStrength;

    private int temperature = Temperature.AMBIENT;
    private int target = Temperature.AMBIENT;
    private int burnLeft;
    private float progress;
    private boolean stalled;
    private boolean reselect = true;
    private boolean dirty;
    private @Nullable RetortRecipes.Entry current;
    // Synced for the goggles.
    private int needs;
    private int recipeTime;
    private boolean airShown;
    private boolean blastShown;

    public CinnabarRetortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, float speed, int batch) {
        this(type, pos, state, speed, batch, INPUT_SLOTS, OUTPUT_SLOTS, TANK_CAPACITY, false);
    }

    public CinnabarRetortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, float speed, int batch,
                                     int inputSlots, int outputSlots, int tankCapacity, boolean routed) {
        super(type, pos, state);
        this.speed = speed;
        this.batch = batch;
        this.tankCapacity = tankCapacity;
        this.routed = routed;
        inputInv = new ItemStackHandler(inputSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                reselect = true;
                markDirty();
            }
        };
        fuelInv = new ItemStackHandler(1) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return stack.is(COKE);
            }

            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(outputSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        tank = new FluidTank(tankCapacity) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Public API -------------------------------------------------------------------------------------------

    /** The master's temperature for a lane (so the Pyrometer reads any of the row), else this retort's own. */
    @Override
    public int temperature() {
        return temp();
    }

    @Override
    public int targetTemperature() {
        CinnabarRetortBlockEntity source = heatSource();
        return source.target;
    }

    // ---- Rows (Parallel / Routed) -----------------------------------------------------------------------------

    /** Whether this is a side lane of a row (it has no fuel, air or hot blast of its own). */
    public boolean isLane() {
        return getBlockState().getBlock() instanceof RetortLaneBlock;
    }

    private boolean isRowMaster() {
        return getBlockState().getBlock() instanceof RetortRowBlock;
    }

    private BlockPos masterPos() {
        return isLane() ? RetortLaneBlock.masterPos(getBlockState(), worldPosition) : worldPosition;
    }

    /** The master's block entity (this one for the master), or null while it isn't there. */
    private @Nullable CinnabarRetortBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(masterPos()) instanceof CinnabarRetortBlockEntity m ? m : null;
    }

    /** The retort whose fire heats this one: the master for a lane, this one else. */
    private CinnabarRetortBlockEntity heatSource() {
        CinnabarRetortBlockEntity m = master();
        return m == null ? this : m;
    }

    private int temp() {
        if (!isLane())
            return temperature;
        CinnabarRetortBlockEntity m = master();
        return m == null ? Temperature.AMBIENT : m.temperature;
    }

    private int laneIndex() {
        return isLane() ? RetortLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    /** The fuel slot Coke goes into: the master's for a lane. */
    public ItemStackHandler fuelTarget() {
        return heatSource().fuelInv;
    }

    /** Whether this retort has work it is not stalled on (a master burns while any of the row does). */
    private boolean wantsHeat() {
        return (current != null || job) && !stalled;
    }

    private boolean rowWantsHeat() {
        if (wantsHeat())
            return true;
        if (!isRowMaster())
            return false;
        Direction.Axis axis = getBlockState().getValue(RetortRowBlock.ROW);
        for (int side : new int[] {-1, 1})
            if (level.getBlockEntity(worldPosition.relative(axis, side)) instanceof CinnabarRetortBlockEntity lane
                && lane.isLane() && lane.wantsHeat())
                return true;
        return false;
    }

    public boolean isBurning() {
        return burnLeft > 0;
    }

    public boolean isStalled() {
        return stalled;
    }

    public float speed() {
        return speed;
    }

    public int batch() {
        return batch;
    }

    public int progressPercent() {
        return recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    public int tankCapacity() {
        return tankCapacity;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    /** Below gives the output slots; every other side the input and fuel slots. */
    public IItemHandler itemHandler(@Nullable Direction side) {
        return side == Direction.DOWN ? bottomHandler : topHandler;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (recipeTime <= 0)
            return State.IDLE;
        CinnabarRetortBlockEntity source = heatSource();
        if (source.burnLeft <= 0 && source.fuelInv.getStackInSlot(0).isEmpty())
            return State.NO_FUEL;
        return temp() < needs ? State.TOO_COLD : State.RETORTING;
    }

    // ---- Air and hot blast ------------------------------------------------------------------------------------

    @Override
    public void onBellows(float strength) {
        if (level == null || isLane())
            return;
        long time = level.getGameTime();
        if (time != airTick) {
            airTick = time;
            airSum = 0;
        }
        airSum += strength;
    }

    @Override
    public void onHotBlast(float strength, BlastGrade grade) {
        if (level == null || strength <= 0 || isLane())
            return;
        blastTick = level.getGameTime();
        blastStrength = strength;
    }

    private boolean airNow(long time) {
        return time - airTick <= Temperature.AIR_TIMEOUT && airSum >= MIN_AIR - 0.001f;
    }

    private boolean blastNow(long time) {
        return time - blastTick <= Temperature.AIR_TIMEOUT && blastStrength >= MIN_AIR - 0.001f;
    }

    // ---- Tick -------------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        long time = level.getGameTime();
        if (reselect || time % PICK_INTERVAL == 0)
            pick();
        if (!isLane()) {
            if (time % Temperature.UPDATE_INTERVAL == 0)
                updateTemperature(time);
            burn();
        }
        retort();
        if (dirty && time % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    private void updateTemperature(long time) {
        boolean blast = blastNow(time);
        boolean air = blast || airNow(time);
        int goal = burnLeft <= 0 ? Temperature.AMBIENT : blast ? BLAST_TARGET : air ? AIR_TARGET : BASE_TARGET;
        int next = Temperature.step(temperature, goal);
        if (next != temperature || goal != target || air != airShown || blast != blastShown) {
            temperature = next;
            target = goal;
            airShown = air;
            blastShown = blast;
            markDirty();
        }
    }

    /** Burns the current Coke; lights a new one when there is work, no stall and no redstone signal. */
    private void burn() {
        if (burnLeft > 0) {
            burnLeft--;
            if (burnLeft == 0)
                updateLit();
            return;
        }
        if (!rowWantsHeat() || level.hasNeighborSignal(worldPosition))
            return;
        ItemStack fuel = fuelInv.getStackInSlot(0);
        if (fuel.isEmpty())
            return;
        fuelInv.extractItem(0, 1, false);
        burnLeft = COKE_TICKS;
        updateLit();
        markDirty();
    }

    private void updateLit() {
        BlockState state = getBlockState();
        boolean lit = burnLeft > 0;
        if (state.getBlock() instanceof CinnabarRetortBlock && state.getValue(CinnabarRetortBlock.LIT) != lit)
            level.setBlock(worldPosition, state.setValue(CinnabarRetortBlock.LIT, lit), 3);
        markDirty();
    }

    private double rate() {
        return speed * (temp() > FAST_ABOVE ? FAST_FACTOR : 1f);
    }

    private void retort() {
        if (job) {
            retortJob();
            return;
        }
        if (current == null) {
            if (progress > 0)
                progress = 0;
            setStalled(false);
            return;
        }
        RetortingRecipe recipe = current.recipe();
        int total = recipe.time();
        if (progress < total) {
            if (temp() < recipe.minTemperature())
                return;
            int before = progressPercent();
            progress = (float) Math.min(total, progress + rate());
            if (progressPercent() != before)
                markDirty();
        }
        // A finished cycle is delivered whatever the temperature, so a stall can always clear.
        if (progress >= total && (!stalled || level.getGameTime() % 5 == 0)) {
            if (complete(current) > 0) {
                progress = 0;
                setStalled(false);
                reselect = true;
                markDirty();
            } else
                setStalled(true);
        }
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    // ---- Recipes ----------------------------------------------------------------------------------------------

    private List<ItemStack> inputs() {
        List<ItemStack> slots = new ArrayList<>(inputInv.getSlots());
        for (int i = 0; i < inputInv.getSlots(); i++)
            slots.add(inputInv.getStackInSlot(i));
        return slots;
    }

    /** Chooses the recipe to run: the hottest satisfied one, else the coolest unsatisfied one. */
    private @Nullable RetortRecipes.Entry choose(List<ItemStack> slots) {
        RetortRecipes.Entry best = null;
        boolean bestSatisfied = false;
        int temp = temp();
        for (RetortRecipes.Entry entry : RetortRecipes.all(level)) {
            if (entry.maxRuns(slots, 1) < 1)
                continue;
            int min = entry.recipe().minTemperature();
            boolean satisfied = temp >= min;
            boolean better;
            if (best == null)
                better = true;
            else if (satisfied != bestSatisfied)
                better = satisfied;
            else if (satisfied)
                better = min > best.recipe().minTemperature();
            else
                better = min < best.recipe().minTemperature();
            if (better) {
                best = entry;
                bestSatisfied = satisfied;
            }
        }
        return best;
    }

    private void pick() {
        reselect = false;
        if (routed) {
            int slot = packageSlot();
            if (slot >= 0 && pickJob(slot))
                return;
        }
        if (job) {
            job = false;
            jobSlot = -1;
            progress = 0;
            stalled = false;
            needs = 0;
            recipeTime = 0;
            markDirty();
        }
        List<ItemStack> slots = inputs();
        RetortRecipes.Entry best = choose(slots);
        boolean changed = best == null ? current != null : current == null || !best.holder().id().equals(current.holder().id());
        if (changed) {
            // The first pick after a load keeps the saved progress if it is the same recipe.
            boolean saved = current == null && best != null && best.recipe().minTemperature() == needs
                && best.recipe().time() == recipeTime;
            if (!saved) {
                progress = 0;
                stalled = false;
            }
            current = best;
            needs = best == null ? 0 : best.recipe().minTemperature();
            recipeTime = best == null ? 0 : best.recipe().time();
            markDirty();
        }
    }

    /** Runs as many cycles as the batch, the inputs and the room allow; returns how many (0: nothing fits). */
    private int complete(RetortRecipes.Entry entry) {
        RetortingRecipe recipe = entry.recipe();
        List<ItemStack> slots = inputs();
        for (int runs = entry.maxRuns(slots, batch); runs >= 1; runs--) {
            if (!fits(recipe, runs))
                continue;
            entry.take(slots, runs);
            for (int i = 0; i < inputInv.getSlots(); i++)
                inputInv.setStackInSlot(i, slots.get(i));
            for (int i = 0; i < runs; i++)
                for (ItemStack stack : recipe.rollResults(level.random))
                    ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            FluidStack fluid = recipe.fluidResult();
            if (!fluid.isEmpty())
                tank.fill(fluid.copyWithAmount(fluid.getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
            return runs;
        }
        return 0;
    }

    private boolean fits(RetortingRecipe recipe, int runs) {
        FluidStack fluid = recipe.fluidResult();
        if (!fluid.isEmpty()) {
            if (!tank.isEmpty() && !FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid))
                return false;
            if (tank.getFluidAmount() + (long) fluid.getAmount() * runs > tank.getCapacity())
                return false;
        }
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ProcessingOutput output : recipe.getRollableResults()) {
            ItemStack stack = output.getStack();
            if (stack.isEmpty())
                continue;
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copyWithCount(stack.getCount() * runs), false).isEmpty())
                return false;
        }
        return true;
    }

    // ---- Packages (Routed) ------------------------------------------------------------------------------------

    /** The first input slot holding a package this lane's route accepts, or -1. */
    private int packageSlot() {
        if (!routed || level == null)
            return -1;
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (PackageItem.isPackage(stack) && acceptsPackage(stack))
                return slot;
        }
        return -1;
    }

    private boolean acceptsPackage(ItemStack stack) {
        CinnabarRetortBlockEntity master = master();
        if (master == null)
            return false;
        // A job that is already running keeps its package (the marks decide what is left to do).
        return PackageProcessing.accepts(stack, master.route(laneIndex()), master.worldPosition, processor(copyOfTank()));
    }

    private FluidTank copyOfTank() {
        FluidTank copy = new FluidTank(tankCapacity);
        copy.setFluid(tank.getFluid().copy());
        return copy;
    }

    /** The recipe a whole stack runs under: the hottest one whose every ingredient it can supply, or null. */
    private @Nullable RetortRecipes.Entry bestEntry(ItemStack stack) {
        RetortRecipes.Entry best = null;
        List<ItemStack> one = List.of(stack);
        for (RetortRecipes.Entry entry : RetortRecipes.all(level))
            if (entry.maxRuns(one, 1) >= 1 && (best == null || entry.recipe().minTemperature() > best.recipe().minTemperature()))
                best = entry;
        return best;
    }

    /** Runs of {@code entry} the stack and the scratch tank allow (0 if none). */
    private int jobRuns(RetortRecipes.Entry entry, ItemStack stack, FluidTank scratch) {
        int runs = entry.maxRuns(List.of(stack), stack.getCount());
        FluidStack fluid = entry.recipe().fluidResult();
        if (runs > 0 && !fluid.isEmpty()) {
            if (!scratch.isEmpty() && !FluidStack.isSameFluidSameComponents(scratch.getFluid(), fluid))
                return 0;
            runs = Math.min(runs, (scratch.getCapacity() - scratch.getFluidAmount()) / Math.max(1, fluid.getAmount()));
        }
        return runs;
    }

    /** One stack's retorting for {@link PackageProcessing}; the fluid goes into {@code scratch}. */
    private PackageProcessing.Processor processor(FluidTank scratch) {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                RetortRecipes.Entry entry = bestEntry(stack);
                return entry != null && jobRuns(entry, stack, scratch) >= 1;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                RetortRecipes.Entry entry = bestEntry(stack);
                int runs = entry == null ? 0 : jobRuns(entry, stack, scratch);
                if (runs < 1)
                    return new PackageProcessing.Processed(List.of(), stack);
                List<ItemStack> inputs = new ArrayList<>(List.of(stack.copy()));
                entry.take(inputs, runs);
                List<ItemStack> results = new ArrayList<>();
                for (int i = 0; i < runs; i++)
                    for (ItemStack result : entry.recipe().rollResults(level.random))
                        merge(results, result);
                FluidStack fluid = entry.recipe().fluidResult();
                if (!fluid.isEmpty())
                    scratch.fill(fluid.copyWithAmount(fluid.getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
                return new PackageProcessing.Processed(results, inputs.get(0));
            }
        };
    }

    private static void merge(List<ItemStack> into, ItemStack stack) {
        if (stack.isEmpty())
            return;
        for (ItemStack present : into)
            if (ItemStack.isSameItemSameComponents(present, stack)) {
                present.grow(stack.getCount());
                return;
            }
        into.add(stack.copy());
    }

    /**
     * Plans the job for the package in {@code slot} and sets it as the current work; false if nothing in it can be
     * retorted. The plan (time = the runs' times added up, needed temperature = the hottest recipe) depends only on the
     * package, so it stays the same while the job runs.
     */
    private boolean pickJob(int slot) {
        int time = 0;
        int min = 0;
        for (ItemStack stack : PackageProcessing.contents(inputInv.getStackInSlot(slot))) {
            if (PackageItem.isPackage(stack))
                continue;
            RetortRecipes.Entry entry = bestEntry(stack);
            if (entry == null)
                continue;
            int runs = entry.maxRuns(List.of(stack), stack.getCount());
            time += runs * entry.recipe().time();
            min = Math.max(min, entry.recipe().minTemperature());
        }
        if (time <= 0)
            return false;
        if (!(job && recipeTime == time && needs == min)) {
            progress = 0;
            stalled = false;
        }
        job = true;
        jobSlot = slot;
        current = null;
        if (needs != min || recipeTime != time) {
            needs = min;
            recipeTime = time;
            markDirty();
        }
        return true;
    }

    private void retortJob() {
        if (progress < recipeTime) {
            if (temp() < needs)
                return;
            int before = progressPercent();
            progress = (float) Math.min(recipeTime, progress + rate());
            if (progressPercent() != before)
                markDirty();
        }
        if (progress >= recipeTime && (!stalled || level.getGameTime() % 5 == 0)) {
            if (completeJob()) {
                progress = 0;
                job = false;
                jobSlot = -1;
                setStalled(false);
                reselect = true;
                markDirty();
            } else
                setStalled(true);
        }
    }

    /** Retorts the whole package: the repacked package(s) go to the output slots, the fluid to the tank. */
    private boolean completeJob() {
        ItemStack box = jobSlot >= 0 && jobSlot < inputInv.getSlots() ? inputInv.getStackInSlot(jobSlot) : ItemStack.EMPTY;
        CinnabarRetortBlockEntity master = master();
        if (!PackageItem.isPackage(box) || master == null) {
            return true;
        }
        FluidTank scratch = copyOfTank();
        List<ItemStack> results = PackageProcessing.stroke(box, master.route(laneIndex()), master.worldPosition,
            processor(scratch), true);
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ItemStack result : results)
            if (!ItemHandlerHelper.insertItemStacked(test, result.copy(), false).isEmpty())
                return false;
        inputInv.setStackInSlot(jobSlot, ItemStack.EMPTY);
        for (ItemStack result : results)
            ItemHandlerHelper.insertItemStacked(outputInv, result, false);
        tank.setFluid(scratch.getFluid());
        return true;
    }

    // ---- Routes -----------------------------------------------------------------------------------------------

    /** Created lazily (the master holds them). */
    private LaneRoutes routes() {
        if (routes == null)
            routes = new LaneRoutes(LaneBasins.LANES);
        return routes;
    }

    @Override
    public boolean isRouted() {
        return routed;
    }

    @Override
    public int routeCount() {
        return LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int index) {
        CinnabarRetortBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        CinnabarRetortBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.setChanged();
        master.sendData();
    }

    /** Whether an inserted stack is a package this lane's route takes. */
    private boolean takesPackage(ItemStack stack) {
        return routed && PackageItem.isPackage(stack) && acceptsPackage(stack);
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
        ItemHelper.dropContents(level, worldPosition, fuelInv);
        ItemHelper.dropContents(level, worldPosition, outputInv);
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Temperature", temperature);
        compound.putInt("Target", target);
        compound.putInt("BurnLeft", burnLeft);
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putInt("Needs", needs);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Air", airShown);
        compound.putBoolean("Blast", blastShown);
        compound.putBoolean("Job", job);
        if (!isLane() && routed)
            routes().write(compound);
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("Inputs", inputInv.serializeNBT(registries));
        compound.put("Fuel", fuelInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        temperature = compound.contains("Temperature") ? compound.getInt("Temperature") : Temperature.AMBIENT;
        target = compound.contains("Target") ? compound.getInt("Target") : Temperature.AMBIENT;
        burnLeft = compound.getInt("BurnLeft");
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        needs = compound.getInt("Needs");
        recipeTime = compound.getInt("RecipeTime");
        airShown = compound.getBoolean("Air");
        blastShown = compound.getBoolean("Blast");
        job = compound.getBoolean("Job");
        if (routed && !isLane())
            routes().read(compound);
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        inputInv.deserializeNBT(registries, compound.getCompound("Inputs"));
        fuelInv.deserializeNBT(registries, compound.getCompound("Fuel"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        // The inventories above change the inputs; the recipe is picked again on the next server tick.
        reselect = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        State state = state();
        Component status = switch (state) {
            case TOO_COLD -> Component.translatable("createevenmorerecipes.retort.state.too_cold", needs);
            case RETORTING -> Component.translatable("createevenmorerecipes.retort.state.retorting", progressPercent());
            default -> Component.translatable("createevenmorerecipes.retort.state." + state.name().toLowerCase());
        };
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.status", status.copy().withStyle(stateColour(state))),
            ChatFormatting.GRAY));
        CinnabarRetortBlockEntity source = heatSource();
        int shown = temp();
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.temperature", shown,
            Component.translatable(TemperatureBand.of(shown).langKey())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.target", source.target), ChatFormatting.DARK_GRAY));
        ItemStack fuel = source.fuelInv.getStackInSlot(0);
        tooltip.add(line(Component.translatable("createevenmorerecipes.retort.fuel", fuel.getCount(), source.burnLeft / 20),
            source.burnLeft > 0 || !fuel.isEmpty() ? ChatFormatting.GRAY : ChatFormatting.RED));
        tooltip.add(line(Component.translatable(source.airShown ? "createevenmorerecipes.retort.air.yes"
            : "createevenmorerecipes.retort.air.no"), source.airShown ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        tooltip.add(line(Component.translatable(source.blastShown ? "createevenmorerecipes.retort.blast.yes"
            : "createevenmorerecipes.retort.blast.no"), source.blastShown ? ChatFormatting.GREEN : ChatFormatting.GOLD));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    private static ChatFormatting stateColour(State state) {
        return switch (state) {
            case RETORTING -> ChatFormatting.GOLD;
            case STALLED, NO_FUEL -> ChatFormatting.RED;
            case TOO_COLD -> ChatFormatting.YELLOW;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** The output tank, drain-only, every face. */
    private class DrainOnly implements IFluidHandler {

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return CinnabarRetortBlockEntity.this.tank.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tankCapacity;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }

    /** Top and sides: slots 0-5 take recipe ingredients, slot 6 takes only Coke. Nothing comes out. */
    private class InHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return inputInv.getSlots() + 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < inputInv.getSlots() ? inputInv.getStackInSlot(slot) : fuelTarget().getStackInSlot(0);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= inputInv.getSlots())
                return fuelTarget().insertItem(0, stack, simulate);
            if (level == null || !(RetortRecipes.isIngredient(level, stack) || takesPackage(stack)))
                return stack;
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < inputInv.getSlots() ? inputInv.getSlotLimit(slot) : fuelInv.getSlotLimit(0);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot >= inputInv.getSlots())
                return fuelInv.isItemValid(0, stack);
            return level != null && (RetortRecipes.isIngredient(level, stack) || takesPackage(stack));
        }
    }

    /** Below: the two output slots, extract only. */
    private class OutHandler implements IItemHandler {

        @Override
        public int getSlots() {
            return outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return outputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }
}
