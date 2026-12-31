package com.more_recipes.even_more_recipes.workshop.machine.kit;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.CreateEvenMoreRecipes;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.MasterRoutedMachine;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopRecipeType;
import com.simibubi.create.content.logistics.box.PackageItem;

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

/**
 * Every block of a {@link RowKit} row (the master and both lanes): a whole kit machine of its own. Only the master is on the
 * kinetic network; it registers the row's stress and holds the three {@link LaneRoute}s. In a routed row a package the lane's
 * route accepts is taken in as a job: every stack in it that an item-only recipe can use is worked as many times as it holds the
 * ingredients (taking the sum of those runs' times), and the results go back into packages addressed by the route.
 */
public final class KitRowBlockEntity extends KitMachineBlockEntity implements MasterRoutedMachine<KitRowBlockEntity> {

    /** The stand-in recipe of a package job and its holder (never a data pack recipe: see {@link #matches}). */
    private KitRecipe job;
    private RecipeHolder<KitRecipe> jobHolder;

    private final ParallelTier tier;
    private LaneRoutes routes;
    private int jobSlot = -1;
    private int jobTime = 1;
    private float shownSpeed;

    KitRowBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier, MachineLayout layout) {
        super(type, pos, state, tier.compressed(), layout);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof KitLaneBlock;
    }

    private BlockPos masterPos() {
        return isLane() ? KitLaneBlock.masterPos(getBlockState(), worldPosition) : worldPosition;
    }

    /** The master's block entity (this one for the master), or null while it isn't there. */
    @Override
    public @Nullable KitRowBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(masterPos()) instanceof KitRowBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? KitLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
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
        Direction.Axis axis = getBlockState().getValue(KitRowBlock.ROW);
        for (int side : new int[] {-1, 1}) {
            float factor = level.getBlockEntity(worldPosition.relative(axis, side)) instanceof KitRowBlockEntity lane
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
            KitRowBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane that loaded with upgrades tells its master once, as the master may have counted before it was there. */
    @Override
    public void initialize() {
        super.initialize();
        if (isLane() && !upgrades.isEmpty()) {
            KitRowBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        KitRowBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        KitRowBlockEntity master = master();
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

    private KitRecipe job() {
        if (job == null) {
            job = new KitRecipe((WorkshopRecipeType) recipeTypeInfo(), new KitParams(), layout);
            jobHolder = new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "package_job"), job);
        }
        return job;
    }

    private List<RecipeHolder<KitRecipe>> realRecipes() {
        return super.recipes();
    }

    @Override
    protected List<RecipeHolder<KitRecipe>> recipes() {
        List<RecipeHolder<KitRecipe>> real = realRecipes();
        if (!tier.routed() || packageSlot() < 0)
            return real;
        job();
        List<RecipeHolder<KitRecipe>> all = new ArrayList<>(real.size() + 1);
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

    private boolean acceptsPackage(ItemStack stack) {
        KitRowBlockEntity master = master();
        return master != null && PackageProcessing.accepts(stack, master.route(laneIndex()), master.worldPosition, processor());
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (PackageItem.isPackage(stack))
            return tier.routed() && acceptsPackage(stack);
        return super.canInsert(slot, stack);
    }

    @Override
    protected boolean matches(KitRecipe recipe) {
        if (recipe != job)
            return super.matches(recipe);
        int slot = packageSlot();
        if (slot < 0)
            return false;
        jobSlot = slot;
        jobTime = Math.max(1, jobTime(inputInv.getStackInSlot(slot)));
        return true;
    }

    @Override
    protected int processingTime(KitRecipe recipe) {
        return recipe == job ? jobTime : super.processingTime(recipe);
    }

    @Override
    protected List<ItemStack> rollItemResults(KitRecipe recipe) {
        if (recipe != job)
            return super.rollItemResults(recipe);
        KitRowBlockEntity master = master();
        if (master == null || jobSlot < 0)
            return List.of();
        return PackageProcessing.stroke(inputInv.getStackInSlot(jobSlot), master.route(laneIndex()), master.worldPosition,
            processor(), true);
    }

    @Override
    protected List<ItemStack> consume(KitRecipe recipe) {
        if (recipe != job)
            return super.consume(recipe);
        inputInv.setStackInSlot(jobSlot, ItemStack.EMPTY);
        return List.of();
    }

    /** The item-only recipe that can use this whole stack (every ingredient entry matches it) with the heat here, or null. */
    private @Nullable KitRecipe recipeFor(ItemStack stack) {
        for (RecipeHolder<KitRecipe> holder : realRecipes()) {
            List<Ingredient> ingredients = holder.value().getIngredients();
            if (ingredients.isEmpty() || stack.getCount() < ingredients.size() || !satisfied(holder.value())
                || !holder.value().getFluidIngredients().isEmpty() || !holder.value().getFluidResults().isEmpty())
                continue;
            boolean all = true;
            for (Ingredient ingredient : ingredients)
                if (!ingredient.test(stack)) {
                    all = false;
                    break;
                }
            if (all)
                return holder.value();
        }
        return null;
    }

    /** Ticks at 16 RPM to work every stack in the package: the sum of its runs. */
    private int jobTime(ItemStack box) {
        int time = 0;
        for (ItemStack stack : PackageProcessing.contents(box)) {
            if (PackageItem.isPackage(stack))
                continue;
            KitRecipe recipe = recipeFor(stack);
            if (recipe != null)
                time += stack.getCount() / recipe.getIngredients().size() * super.processingTime(recipe);
        }
        return time;
    }

    /** One stack's work: every run the stack holds the ingredients for. */
    private PackageProcessing.Processor processor() {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return recipeFor(stack) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                KitRecipe recipe = recipeFor(stack);
                if (recipe == null)
                    return new PackageProcessing.Processed(List.of(), stack);
                int per = recipe.getIngredients().size();
                int runs = stack.getCount() / per;
                List<ItemStack> results = new ArrayList<>();
                ItemStack remainder = stack.getCraftingRemainingItem();
                for (int i = 0; i < runs; i++) {
                    for (ItemStack result : recipe.rollResults(level.random))
                        merge(results, result);
                    if (!remainder.isEmpty())
                        merge(results, remainder.copyWithCount(remainder.getCount() * per));
                }
                return new PackageProcessing.Processed(results, stack.copyWithCount(stack.getCount() - runs * per));
            }
        };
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
    @Override
    public LaneRoutes routes() {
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
