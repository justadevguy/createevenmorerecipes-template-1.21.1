package com.more_recipes.even_more_recipes.redstone.bath;

import java.util.List;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics_node.LogisticsNodes;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.parallel.LaneBasins;
import com.more_recipes.even_more_recipes.parallel.ParallelTier;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoute;
import com.more_recipes.even_more_recipes.parallel.routing.LaneRoutes;
import com.more_recipes.even_more_recipes.parallel.routing.PackageProcessing;
import com.more_recipes.even_more_recipes.parallel.routing.RouteMark;
import com.more_recipes.even_more_recipes.parallel.routing.RoutedMachine;
import com.more_recipes.even_more_recipes.redstone.recipe.StabilizingRecipe;
import com.simibubi.create.content.logistics.box.PackageItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Block entity of the Parallel and Routed Stabilizing Baths, for the master AND the two {@link StabilizingBathLaneBlock}
 * lanes: each is a whole bath with its own input and output slot and its own cycle. The three tubs share ONE set of
 * tanks, the master's: a lane's {@link #tanks} elements are the master's tank objects (bound before every use), it saves
 * none, and its fluid capability is the master's. The master also holds the three {@link LaneRoute}s.
 * <p>
 * <b>Routed tier</b>: a package whose address the lane's route accepts can be inserted into the input slot. The lane
 * then runs a package cycle: each cycle it dips up to {@link Params#batch()} parts of the next stack it can stabilize
 * (the same recipe time, fluids and results as a loose part: routing adds no speed), keeps the package in the input
 * slot with its progress recorded ({@link PackageProcessing#stroke}), and when everything is done moves the repacked
 * package, addressed by the route, to the output slot. A cycle waits while fluids or room are missing.
 */
public class ParallelStabilizingBathBlockEntity extends StabilizingBathBlockEntity implements RoutedMachine {

    /** A row's tanks are shared by three tubs, so they are three times a Steel bath's. */
    public static final Params ROW = new Params(6000, 1, 1f);

    private final ParallelTier tier;
    private LaneRoutes routes;
    /** True while a package cycle runs (the package stays in the input slot; {@link #dipping} is only its display). */
    private boolean pkgActive;
    /** What the processor decided for the stack being stroked (set by {@link #processor()}). */
    private @Nullable Plan plan;

    private record Plan(StabilizingRecipe recipe, int count) {}

    public ParallelStabilizingBathBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ParallelTier tier) {
        super(type, pos, state, ROW);
        this.tier = tier;
    }

    public ParallelTier tier() {
        return tier;
    }

    // ---- Lanes ----------------------------------------------------------------------------------------------------

    private boolean isLane() {
        return getBlockState().getBlock() instanceof StabilizingBathLaneBlock;
    }

    private @Nullable ParallelStabilizingBathBlockEntity master() {
        if (!isLane())
            return this;
        return level != null && level.getBlockEntity(StabilizingBathLaneBlock.masterPos(getBlockState(), worldPosition))
            instanceof ParallelStabilizingBathBlockEntity m ? m : null;
    }

    private int laneIndex() {
        return isLane() ? StabilizingBathLaneBlock.laneIndex(getBlockState()) : LaneBasins.MIDDLE;
    }

    @Override
    protected boolean ownsTanks() {
        return !isLane();
    }

    @Override
    protected void bindTanks() {
        if (!isLane())
            return;
        ParallelStabilizingBathBlockEntity master = master();
        if (master != null && master != this)
            for (int i = 0; i < TANKS; i++)
                tanks[i] = master.tanks[i];
    }

    @Override
    public StabilizingBathBlockEntity tankHolder() {
        ParallelStabilizingBathBlockEntity master = master();
        return master == null ? this : master;
    }

    // ---- Packages (Routed) ----------------------------------------------------------------------------------------

    private boolean acceptsPackage(ItemStack stack) {
        ParallelStabilizingBathBlockEntity master = master();
        return tier.routed() && level != null && master != null && PackageItem.isPackage(stack)
            && PackageProcessing.accepts(stack, master.route(laneIndex()), master.worldPosition, processor());
    }

    @Override
    protected boolean canTakeInput(ItemStack stack) {
        if (PackageItem.isPackage(stack))
            return acceptsPackage(stack);
        return super.canTakeInput(stack);
    }

    private PackageProcessing.Processor processor() {
        return new PackageProcessing.Processor() {
            @Override
            public boolean canProcess(ItemStack stack) {
                return recipeFor(stack) != null;
            }

            @Override
            public PackageProcessing.Processed process(ItemStack stack) {
                plan = null;
                StabilizingRecipe recipe = recipeFor(stack);
                if (recipe == null)
                    return new PackageProcessing.Processed(List.of(), stack);
                int count = Math.min(stack.getCount(), params.batch());
                while (count > 0 && !canRun(recipe, count))
                    count--;
                if (count == 0)
                    return new PackageProcessing.Processed(List.of(), stack);
                plan = new Plan(recipe, count);
                ItemStack result = recipe.getRollableResults().get(0).getStack();
                return new PackageProcessing.Processed(List.of(result.copyWithCount(result.getCount() * count)),
                    stack.copyWithCount(stack.getCount() - count));
            }
        };
    }

    /** Whether the tanks hold the fluids for {@code count} parts and the output tank has room for what they leave. */
    private boolean canRun(StabilizingRecipe recipe, int count) {
        if (missingFluid(recipe, count) != null)
            return false;
        for (FluidStack out : recipe.getFluidResults())
            if (tanks[OUT_TANK].fill(out.copyWithAmount(out.getAmount() * count), IFluidHandler.FluidAction.SIMULATE)
                < out.getAmount() * count)
                return false;
        return true;
    }

    @Override
    protected boolean tickPackage() {
        if (!tier.routed())
            return false;
        ItemStack box = inputInv.getStackInSlot(0);
        if (!pkgActive) {
            if (!dipping.isEmpty() || !PackageItem.isPackage(box) || !acceptsPackage(box))
                return false;
            if (!startCycle(box))
                return true;
        }
        if (!PackageItem.isPackage(box)) {
            // The package is gone (cannot normally happen): drop the cycle.
            pkgActive = false;
            dipping = ItemStack.EMPTY;
            progress = 0;
            markDirty();
            return true;
        }
        if (progress < time) {
            progress += params.speed();
            setState(State.STABILIZING, "");
            if (level.getGameTime() % 10 == 0)
                markDirty();
            if (progress < time)
                return true;
        }
        // Waiting for fluid or room: look again twice a second, not every tick.
        if ((state() == State.MISSING_FLUID || state() == State.STALLED) && level.getGameTime() % 10 != 0)
            return true;
        finishCycle(box);
        return true;
    }

    /** Picks the stack of this cycle and checks the fluids; false (and a Missing Fluid status) if they aren't there. */
    private boolean startCycle(ItemStack box) {
        ItemStack first = ItemStack.EMPTY;
        StabilizingRecipe recipe = null;
        for (ItemStack stack : PackageProcessing.contents(box)) {
            if (PackageItem.isPackage(stack))
                continue;
            recipe = recipeFor(stack);
            if (recipe != null) {
                first = stack;
                break;
            }
        }
        if (recipe == null) {
            // Only repacking is left.
            dipping = ItemStack.EMPTY;
            time = 1;
        } else {
            int count = Math.min(first.getCount(), params.batch());
            SizedFluidIngredient lacking = missingFluid(recipe, count);
            if (lacking != null) {
                if (count > 1 && missingFluid(recipe, 1) == null)
                    count = 1;
                else {
                    setState(State.MISSING_FLUID, fluidKey(lacking));
                    return false;
                }
            }
            dipping = first.copyWithCount(count);
            time = recipe.time();
        }
        progress = 0;
        pkgActive = true;
        markDirty();
        return true;
    }

    private void finishCycle(ItemStack box) {
        ParallelStabilizingBathBlockEntity master = master();
        if (master == null)
            return;
        plan = null;
        List<ItemStack> out = PackageProcessing.stroke(box, master.route(laneIndex()), master.worldPosition, processor(), false);
        Plan used = plan;
        plan = null;
        boolean progressPackage = out.size() == 1 && out.get(0).get(LogisticsNodes.ROUTE_MARK.get()) instanceof RouteMark mark
            && !mark.done();
        if (used == null && progressPackage) {
            // Nothing could be dipped (fluid missing or the output tank full): wait at full progress.
            StabilizingRecipe recipe = firstRecipe(box);
            SizedFluidIngredient lacking = recipe == null ? null : missingFluid(recipe, 1);
            if (lacking != null)
                setState(State.MISSING_FLUID, fluidKey(lacking));
            else
                setState(State.STALLED, "");
            return;
        }
        if (!progressPackage && !ProcessingOutputs.itemsFit(outputInv, out)) {
            setState(State.STALLED, "");
            return;
        }
        if (used != null) {
            for (SizedFluidIngredient ing : used.recipe().getFluidIngredients()) {
                FluidTank tank = tankFor(ing, ing.amount() * used.count());
                if (tank != null)
                    tank.drain(ing.amount() * used.count(), IFluidHandler.FluidAction.EXECUTE);
            }
            for (FluidStack fluid : used.recipe().getFluidResults())
                tanks[OUT_TANK].fill(fluid.copyWithAmount(fluid.getAmount() * used.count()), IFluidHandler.FluidAction.EXECUTE);
            level.playSound(null, worldPosition, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.4f,
                1.2f + level.random.nextFloat() * 0.2f);
        }
        if (progressPackage)
            inputInv.setStackInSlot(0, out.get(0));
        else {
            inputInv.setStackInSlot(0, ItemStack.EMPTY);
            for (ItemStack stack : out)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        }
        pkgActive = false;
        dipping = ItemStack.EMPTY;
        progress = 0;
        markDirty();
        setState(State.IDLE, "");
    }

    private @Nullable StabilizingRecipe firstRecipe(ItemStack box) {
        for (ItemStack stack : PackageProcessing.contents(box)) {
            StabilizingRecipe recipe = PackageItem.isPackage(stack) ? null : recipeFor(stack);
            if (recipe != null)
                return recipe;
        }
        return null;
    }

    @Override
    public void destroy() {
        // While a package cycle runs the dipping stack is only a display copy.
        if (pkgActive)
            dipping = ItemStack.EMPTY;
        super.destroy();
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
        ParallelStabilizingBathBlockEntity master = master();
        return master == null ? LaneRoute.EMPTY : master.routes().get(index);
    }

    @Override
    public void setRoute(int index, LaneRoute route) {
        ParallelStabilizingBathBlockEntity master = master();
        if (master == null)
            return;
        master.routes().set(index, route);
        master.notifyUpdate();
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putBoolean("PackageCycle", pkgActive);
        if (!isLane())
            routes().write(compound);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        pkgActive = compound.getBoolean("PackageCycle");
        if (!isLane())
            routes().read(compound);
    }
}
