package com.more_recipes.even_more_recipes.redstone.amalgamator;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.more_recipes.even_more_recipes.redstone.recipe.AmalgamatingRecipe;
import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;

import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/**
 * Block entity of the Parallel and Routed Amalgamators, for the master AND the two {@link AmalgamatorLaneBlock} lanes:
 * each is a full {@link AmalgamatorBlockEntity} (own inventory and tank). A lane's speed is its master's. The master
 * also holds the three {@link LaneRoute}s.
 * <p>
 * <b>Routed tier</b> ({@link ParallelTier#routed()}): a package whose address the lane's route accepts can be inserted
 * into an input slot. The lane then works it as a job (one synthetic recipe, {@link #job()}): the contents of the box
 * are pooled and amalgamating recipes are run on the pool, with the fluid taken from the lane's tank, as often as the
 * pool and the tank allow (at most {@value #MAX_JOB_RUNS} runs). The job takes the sum of those runs' times, so routing
 * adds no speed. What is left of the pool and the results are repacked (addressed by the route, marked done) into the
 * output buffer. A package waits in the slot while the tank can't pay for a run. Like every machine it stalls,
 * keeping its progress, while the output buffer has no room.
 */
public class ParallelAmalgamatorBlockEntity extends AmalgamatorBlockEntity implements RoutedMachine {

    /** Most runs one package job does. */
    public static final int MAX_JOB_RUNS = 64;

    private static AmalgamatingRecipe job;
    private static RecipeHolder<AmalgamatingRecipe> jobHolder;

    private final ParallelTier tier;
    private LaneRoutes routes;
    private int jobSlot = -1;
    private int jobTime = 1;
    private float shownSpeed;

    public ParallelAmalgamatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, AmalgamatorBlockEntity.LAYOUT, AmalgamatorBlockEntity.SPEED_FACTOR);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof AmalgamatorLaneBlock;
    }

    private BlockPos masterPos() {
        return isLane() ? AmalgamatorLaneBlock.masterPos(getBlockState(), worldPosition) : worldPosition;
    }

    /** The master's block entity (this one for the master), or null while it isn't there. */
    private @Nullable ParallelAmalgamatorBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(masterPos()) instanceof ParallelAmalgamatorBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? AmalgamatorLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    // ---- Stress ---------------------------------------------------------------------------------------------------

    /**
     * Only the master is on the kinetic network and it registers all of the row's stress, so each lane contributes a
     * third of it, scaled by that lane's own upgrades: registered / 3 x (sum of the three lanes' stress factors).
     * A lane has no network, so it just reports its own (base) value.
     */
    @Override
    public float calculateStressApplied() {
        float own = super.calculateStressApplied();
        if (isLane() || level == null)
            return own;
        float registered = own / upgrades.stressFactor();
        float factors = upgrades.stressFactor();
        Direction.Axis axis = getBlockState().getValue(ParallelAmalgamatorBlock.ROW);
        for (int side : new int[] {-1, 1}) {
            float factor = level.getBlockEntity(worldPosition.relative(axis, side)) instanceof ParallelAmalgamatorBlockEntity lane
                && lane.isLane() ? lane.upgrades.stressFactor() : 1;
            factors += factor;
        }
        float impact = registered / LaneBasins.LANES * factors;
        this.lastStressApplied = impact;
        return impact;
    }

    /** Lets the network count the stress again (server, master only). */
    private void pushStress() {
        if (level != null && !level.isClientSide && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    /** A lane's upgrades changed: its master recomputes the row's stress. A lane without a master does nothing more. */
    @Override
    public void onUpgradesChanged() {
        super.onUpgradesChanged();
        if (isLane()) {
            ParallelAmalgamatorBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane that loaded with upgrades tells its master once, as the master may have counted before it was there. */
    @Override
    public void initialize() {
        super.initialize();
        if (isLane() && !upgrades.isEmpty()) {
            ParallelAmalgamatorBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        ParallelAmalgamatorBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        ParallelAmalgamatorBlockEntity master = master();
        return master == null ? 0 : master.getTheoreticalSpeed();
    }

    /** A lane's visual doesn't hear about the master's speed changes, so it is told. */
    @Override
    protected void clientTick() {
        super.clientTick();
        if (isLane()) {
            float speed = getSpeed();
            if (speed != shownSpeed) {
                shownSpeed = speed;
                VisualizationHelper.queueUpdate(this);
            }
        }
    }

    // ---- Packages (Routed) ----------------------------------------------------------------------------------------

    /** What a package job does: the runs, the fluid they take, and the pool left over (with crafting remainders). */
    private record JobPlan(List<AmalgamatingRecipe> runs, int fluid, List<ItemStack> pool, List<ItemStack> remainders) {}

    /** The stand-in recipe of a package job (never matched by a data pack recipe: see {@link #matches}). */
    private static AmalgamatingRecipe job() {
        if (job == null) {
            job = new AmalgamatingRecipe(new ProcessingRecipeParams() {});
            jobHolder = new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "package_job"), job);
        }
        return job;
    }

    private List<RecipeHolder<AmalgamatingRecipe>> realRecipes() {
        return super.recipes();
    }

    @Override
    protected List<RecipeHolder<AmalgamatingRecipe>> recipes() {
        List<RecipeHolder<AmalgamatingRecipe>> real = realRecipes();
        if (!tier.routed() || packageSlot() < 0)
            return real;
        job();
        List<RecipeHolder<AmalgamatingRecipe>> all = new ArrayList<>(real.size() + 1);
        all.add(jobHolder);
        all.addAll(real);
        return all;
    }

    /** The first input slot holding a package this lane's route accepts, or -1. */
    private int packageSlot() {
        if (!tier.routed() || level == null)
            return -1;
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (PackageItem.isPackage(stack) && acceptsPackage(stack))
                return slot;
        }
        return -1;
    }

    /** The route lets it in, this machine hasn't finished it, and at least one run of some recipe fits its items. */
    private boolean acceptsPackage(ItemStack stack) {
        ParallelAmalgamatorBlockEntity master = master();
        if (master == null || !master.route(laneIndex()).accepts(stack) || PackageProcessing.isDone(stack, master.worldPosition))
            return false;
        return jobPlan(stack, false) != null;
    }

    /**
     * Plans the job for {@code box}: runs recipes on a pool of its contents, taking fluid from a copy of the tank
     * ({@code withFluid}) or not at all. Null if not even one run is possible. Deterministic (chances are rolled later).
     */
    private @Nullable JobPlan jobPlan(ItemStack box, boolean withFluid) {
        List<ItemStack> pool = new ArrayList<>();
        for (ItemStack stack : PackageProcessing.contents(box))
            if (!PackageItem.isPackage(stack))
                pool.add(stack.copy());
        if (pool.isEmpty())
            return null;
        FluidStack tank = inputTank == null ? FluidStack.EMPTY : inputTank.getFluid();
        int amount = tank.getAmount();
        List<AmalgamatingRecipe> runs = new ArrayList<>();
        List<ItemStack> remainders = new ArrayList<>();
        int fluid = 0;
        while (runs.size() < MAX_JOB_RUNS) {
            AmalgamatingRecipe found = null;
            for (RecipeHolder<AmalgamatingRecipe> holder : realRecipes()) {
                AmalgamatingRecipe recipe = holder.value();
                SizedFluidIngredient need = recipe.fluidInput();
                if (withFluid && (amount < need.amount() || !need.ingredient().test(tank)))
                    continue;
                if (take(pool, recipe.getIngredients(), remainders)) {
                    found = recipe;
                    if (withFluid) {
                        amount -= need.amount();
                        fluid += need.amount();
                    }
                    break;
                }
            }
            if (found == null)
                break;
            runs.add(found);
            if (!withFluid)
                break;
        }
        return runs.isEmpty() ? null : new JobPlan(runs, fluid, pool, remainders);
    }

    /** Takes one run's ingredients out of {@code pool} (nothing changes if some can't be met). */
    private static boolean take(List<ItemStack> pool, List<Ingredient> ingredients, List<ItemStack> remainders) {
        int[] left = new int[pool.size()];
        for (int i = 0; i < left.length; i++)
            left[i] = pool.get(i).getCount();
        int[] used = new int[pool.size()];
        for (Ingredient ingredient : ingredients) {
            int found = -1;
            for (int i = 0; i < left.length && found < 0; i++)
                if (left[i] > 0 && ingredient.test(pool.get(i)))
                    found = i;
            if (found < 0)
                return false;
            left[found]--;
            used[found]++;
        }
        for (int i = 0; i < used.length; i++) {
            if (used[i] == 0)
                continue;
            ItemStack remainder = pool.get(i).getCraftingRemainingItem();
            if (!remainder.isEmpty())
                merge(remainders, remainder.copyWithCount(remainder.getCount() * used[i]));
            pool.get(i).shrink(used[i]);
        }
        pool.removeIf(ItemStack::isEmpty);
        return true;
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (PackageItem.isPackage(stack))
            return tier.routed() && acceptsPackage(stack);
        return super.canInsert(slot, stack);
    }

    @Override
    protected boolean matches(AmalgamatingRecipe recipe) {
        if (recipe != job)
            return super.matches(recipe);
        int slot = packageSlot();
        if (slot < 0)
            return false;
        JobPlan plan = jobPlan(inputInv.getStackInSlot(slot), true);
        if (plan == null)
            return false;
        jobSlot = slot;
        int time = 0;
        for (AmalgamatingRecipe run : plan.runs())
            time += super.processingTime(run);
        jobTime = Math.max(1, time);
        return true;
    }

    @Override
    protected int processingTime(AmalgamatingRecipe recipe) {
        return recipe == job ? jobTime : super.processingTime(recipe);
    }

    @Override
    protected List<ItemStack> rollItemResults(AmalgamatingRecipe recipe) {
        if (recipe != job)
            return super.rollItemResults(recipe);
        ParallelAmalgamatorBlockEntity master = master();
        JobPlan plan = jobSlot < 0 ? null : jobPlan(inputInv.getStackInSlot(jobSlot), true);
        if (master == null || plan == null)
            return List.of();
        ItemStack box = inputInv.getStackInSlot(jobSlot);
        List<ItemStack> all = new ArrayList<>(plan.pool());
        for (AmalgamatingRecipe run : plan.runs())
            for (ItemStack result : run.rollResults(level.random))
                merge(all, result);
        for (ItemStack remainder : plan.remainders())
            merge(all, remainder);
        return PackageProcessing.pack(all, box, master.route(laneIndex()).outputFor(PackageItem.getAddress(box)),
            master.worldPosition);
    }

    @Override
    protected List<ItemStack> consume(AmalgamatingRecipe recipe) {
        if (recipe != job)
            return super.consume(recipe);
        JobPlan plan = jobPlan(inputInv.getStackInSlot(jobSlot), true);
        if (plan != null && inputTank != null)
            inputTank.drain(plan.fluid(), net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction.EXECUTE);
        inputInv.setStackInSlot(jobSlot, ItemStack.EMPTY);
        return List.of();
    }

    /** Adds {@code stack} into {@code into}, joining a stack it can stack with (the splitting is the package's). */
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

    // ---- Routes ---------------------------------------------------------------------------------------------------

    /** Created lazily: Create calls into this before subclass fields are initialised. */
    private LaneRoutes routes() {
        if (routes == null)
            routes = new LaneRoutes(LaneBasins.LANES);
        return routes;
    }

    @Override
    public boolean isRouted() {
        return tier.routed();
    }

    @Override
    public int routeCount() {
        return LaneBasins.LANES;
    }

    @Override
    public LaneRoute route(int index) {
        ParallelAmalgamatorBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        ParallelAmalgamatorBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        if (!isLane())
            routes().write(compound);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        if (!isLane())
            routes().read(compound);
    }
}
