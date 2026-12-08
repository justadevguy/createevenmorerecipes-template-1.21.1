package com.more_recipes.even_more_recipes.redstone.infuser;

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
import com.more_recipes.even_more_recipes.redstone.recipe.ChargeInfusingParams;
import com.more_recipes.even_more_recipes.redstone.recipe.ChargeInfusingRecipe;
import com.simibubi.create.content.logistics.box.PackageItem;

import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity of the Parallel and Routed Charge Infusers, for the master AND the two {@link ChargeInfuserLaneBlock}
 * lanes: each is a full {@link ChargeInfuserBlockEntity}. A lane's speed is its master's, so it is checked against the
 * recipe's {@code min_speed} at the master's RPM. The master also holds the three {@link LaneRoute}s.
 * <p>
 * <b>Routed tier</b>: a package whose address the lane's route accepts can be inserted into the input slot. The lane
 * then charges it as a job (one synthetic recipe): every item in it that a charge infusing recipe takes is charged (the
 * job takes the sum of those runs' times, so routing adds no speed, and needs the highest {@code min_speed} among them),
 * the results go back into the package ({@link PackageProcessing#stroke}) and the repacked package lands in the output.
 */
public class ParallelChargeInfuserBlockEntity extends ChargeInfuserBlockEntity implements RoutedMachine {

    private static ChargeInfusingRecipe job;
    private static RecipeHolder<ChargeInfusingRecipe> jobHolder;

    private final ParallelTier tier;
    private LaneRoutes routes;
    private int jobSlot = -1;
    private int jobTime = 1;
    private float jobMinRpm;
    private float shownSpeed;

    public ParallelChargeInfuserBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, false, LAYOUT, 1);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof ChargeInfuserLaneBlock;
    }

    private BlockPos masterPos() {
        return isLane() ? ChargeInfuserLaneBlock.masterPos(getBlockState(), worldPosition) : worldPosition;
    }

    /** The master's block entity (this one for the master), or null while it isn't there. */
    private @Nullable ParallelChargeInfuserBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(masterPos()) instanceof ParallelChargeInfuserBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? ChargeInfuserLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    // ---- Stress ---------------------------------------------------------------------------------------------------

    /**
     * Only the master is on the kinetic network and it registers all of the row's stress, so each lane contributes a
     * third of it, scaled by that lane's own upgrades: registered / 3 x (sum of the three lanes' stress factors).
     */
    @Override
    public float calculateStressApplied() {
        float own = super.calculateStressApplied();
        if (isLane() || level == null)
            return own;
        float registered = own / upgrades.stressFactor();
        float factors = upgrades.stressFactor();
        Axis row = ParallelChargeInfuserBlock.rowAxis(getBlockState());
        for (int side : new int[] {-1, 1}) {
            float factor = level.getBlockEntity(worldPosition.relative(row, side)) instanceof ParallelChargeInfuserBlockEntity lane
                && lane.isLane() ? lane.upgrades.stressFactor() : 1;
            factors += factor;
        }
        float impact = registered / LaneBasins.LANES * factors;
        this.lastStressApplied = impact;
        return impact;
    }

    private void pushStress() {
        if (level != null && !level.isClientSide && hasNetwork())
            getOrCreateNetwork().updateStressFor(this, calculateStressApplied());
    }

    @Override
    public void onUpgradesChanged() {
        super.onUpgradesChanged();
        if (isLane()) {
            ParallelChargeInfuserBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        if (isLane() && !upgrades.isEmpty()) {
            ParallelChargeInfuserBlockEntity master = master();
            if (master != null && master != this)
                master.pushStress();
        }
    }

    /** A lane turns at its master's speed. */
    @Override
    public float getSpeed() {
        if (!isLane())
            return super.getSpeed();
        ParallelChargeInfuserBlockEntity master = master();
        return master == null ? 0 : master.getSpeed();
    }

    @Override
    public float getTheoreticalSpeed() {
        if (!isLane())
            return super.getTheoreticalSpeed();
        ParallelChargeInfuserBlockEntity master = master();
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

    /** The stand-in recipe of a package job (never matched by a data pack recipe: see {@link #matches}). */
    private static ChargeInfusingRecipe job() {
        if (job == null) {
            job = new ChargeInfusingRecipe(new ChargeInfusingParams());
            jobHolder = new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath(CreateEvenMoreRecipes.MODID, "package_job"), job);
        }
        return job;
    }

    private List<RecipeHolder<ChargeInfusingRecipe>> realRecipes() {
        return super.recipes();
    }

    @Override
    protected List<RecipeHolder<ChargeInfusingRecipe>> recipes() {
        List<RecipeHolder<ChargeInfusingRecipe>> real = realRecipes();
        if (!tier.routed() || packageSlot() < 0)
            return real;
        job();
        List<RecipeHolder<ChargeInfusingRecipe>> all = new ArrayList<>(real.size() + 1);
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
        ParallelChargeInfuserBlockEntity master = master();
        return master != null && PackageProcessing.accepts(stack, master.route(laneIndex()), master.worldPosition, processor());
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        if (PackageItem.isPackage(stack))
            return tier.routed() && acceptsPackage(stack);
        return super.canInsert(slot, stack);
    }

    @Override
    protected boolean matches(ChargeInfusingRecipe recipe) {
        if (recipe != job)
            return super.matches(recipe);
        int slot = packageSlot();
        if (slot < 0)
            return false;
        jobSlot = slot;
        jobTime = 0;
        jobMinRpm = 0;
        ItemStack box = inputInv.getStackInSlot(slot);
        for (ItemStack stack : PackageProcessing.contents(box)) {
            ChargeInfusingRecipe each = PackageItem.isPackage(stack) ? null : recipeFor(stack);
            if (each == null)
                continue;
            jobTime += stack.getCount() * super.processingTime(each);
            jobMinRpm = Math.max(jobMinRpm, each.minSpeed());
        }
        jobTime = Math.max(1, jobTime);
        return true;
    }

    @Override
    protected int processingTime(ChargeInfusingRecipe recipe) {
        return recipe == job ? jobTime : super.processingTime(recipe);
    }

    /** A package job needs the highest {@code min_speed} of what is in the package. */
    @Override
    public float requiredRpm() {
        return currentRecipe != null && currentRecipe == job ? jobMinRpm : super.requiredRpm();
    }

    @Override
    protected List<ItemStack> rollItemResults(ChargeInfusingRecipe recipe) {
        if (recipe != job)
            return super.rollItemResults(recipe);
        ParallelChargeInfuserBlockEntity master = master();
        if (master == null || jobSlot < 0)
            return List.of();
        return PackageProcessing.stroke(inputInv.getStackInSlot(jobSlot), master.route(laneIndex()), master.worldPosition,
            processor(), true);
    }

    @Override
    protected List<ItemStack> consume(ChargeInfusingRecipe recipe) {
        if (recipe != job)
            return super.consume(recipe);
        inputInv.setStackInSlot(jobSlot, ItemStack.EMPTY);
        return List.of();
    }

    /** The charge infusing recipe that takes this stack, or null. */
    private @Nullable ChargeInfusingRecipe recipeFor(ItemStack stack) {
        for (RecipeHolder<ChargeInfusingRecipe> holder : realRecipes())
            if (holder.value().ingredient().test(stack))
                return holder.value();
        return null;
    }

    /** One stack's charging: every item in it. */
    private PackageProcessing.Processor processor() {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return recipeFor(stack) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                ChargeInfusingRecipe recipe = recipeFor(stack);
                if (recipe == null)
                    return new PackageProcessing.Processed(List.of(), stack);
                List<ItemStack> results = new ArrayList<>();
                ItemStack remainder = stack.getCraftingRemainingItem();
                for (int i = 0; i < stack.getCount(); i++) {
                    for (ItemStack result : recipe.rollResults(level.random))
                        merge(results, result);
                    if (!remainder.isEmpty())
                        merge(results, remainder.copy());
                }
                return new PackageProcessing.Processed(results, ItemStack.EMPTY);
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
        ParallelChargeInfuserBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        ParallelChargeInfuserBlockEntity master = master();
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
