package com.more_recipes.even_more_recipes.frontier.still;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.frontier.FrontierAdvancements;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Pot Still: a heated, non-kinetic still that distils one fluid into up to two fluids and an item (recipe type
 * {@code createevenmorerecipes:pot_distilling}).
 * <p>
 * <b>Heat.</b> The block below is read on lazy ticks and neighbour changes ({@link BlazeBurnerBlock#getHeatLevelOf}:
 * Heated is Kindled or better, Superheated is Seething). A recipe whose heat is missing never progresses and never
 * consumes anything: the state is {@link State#NEEDS_HEAT}. When several recipes match, one whose heat is met wins.
 * <p>
 * <b>Progress</b> is 1 per tick (the Compressed one 2), so {@code processing_time} is in ticks. The Compressed Still
 * also completes up to {@value #COMPRESSED_RUNS} runs per cycle.
 * <p>
 * <b>Stall rule.</b> When a run completes, its input is consumed and its outputs inserted only if ALL of them fit
 * (the item in the output buffer, fluids in the two output tanks); otherwise the Still stalls with full progress
 * until something is taken out.
 * <p>
 * Pipes see three tanks: fill goes only into the input tank (only fluids some recipe takes), drain only comes out of
 * the output tanks (and a stuck input). The item handler is the output buffer, extract only (a Mechanical Arm or funnel
 * takes the Spent Grain).
 */
public class PotStillBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int OUTPUT_SLOTS = 3;
    public static final int COMPRESSED_OUTPUT_SLOTS = 6;
    public static final int COMPRESSED_RUNS = 16;

    /** What the Still is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    // Assigned after super(): nothing here may be needed by Create's constructor.
    private final boolean compressed;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new StillFluidHandler();
    private final IItemHandler itemHandler = new StillItems();

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private HeatLevel heat = HeatLevel.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable PotDistillingRecipe lastRecipe;

    public PotStillBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        setLazyTickRate(10);
        int capacity = compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;
        input = tank(capacity, true);
        outputA = tank(capacity, false);
        outputB = tank(capacity, false);
        outputInv = new ItemStackHandler(compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
    }

    private FluidTank tank(int capacity, boolean isInput) {
        return new FluidTank(capacity) {
            @Override
            protected void onContentsChanged() {
                if (isInput)
                    recheck = true;
                markDirty();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        return needsHeat ? State.NEEDS_HEAT : State.RUNNING;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /** Asks for a new look at the heat below (a neighbour changed). Done on the next tick. */
    public void requestHeatScan() {
        heatScanRequested = true;
    }

    /** What a Heat Exchanger below should provide: the active recipe's heat (nothing while stalled or idle). */
    @Override
    public HeatCondition heatDemand() {
        return lastRecipe == null || stalled ? HeatCondition.NONE : lastRecipe.heat();
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Heat ---------------------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            heatScanRequested = true;
    }

    private void scanHeat() {
        HeatLevel found = BlazeBurnerBlock.getHeatLevelOf(level.getBlockState(worldPosition.below()));
        if (found == heat)
            return;
        heat = found;
        recheck = true;
        markDirty();
    }

    // ---- Processing ---------------------------------------------------------------------------------------------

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

        PotDistillingRecipe recipe = findRecipe();
        if (recipe == null) {
            setFlags(false, false, false);
            return;
        }
        if (!recipe.heatSatisfied(heat)) {
            setFlags(true, false, false);
            return;
        }

        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + (compressed ? SPEED_MULTIPLIER : 1)
                * com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.speed(level, worldPosition));
        if (progress < time) {
            setFlags(false, false, true);
            return;
        }

        if (complete(recipe) > 0) {
            progress = 0;
            setFlags(false, false, true);
            FrontierAdvancements.POT_STILL.get().triggerNear(level, worldPosition);
        } else {
            // Output is full: keep the progress and try again every tick.
            setFlags(false, true, false);
        }
    }

    /** Steam curls out of the swan-neck pipe's tip while the Still works. */
    private void clientTick() {
        if (!running || level.getGameTime() % 5 != 0)
            return;
        Direction facing = getBlockState().getValue(PotStillBlock.FACING);
        double x = worldPosition.getX() + 0.5 + facing.getStepX() * 0.45;
        double z = worldPosition.getZ() + 0.5 + facing.getStepZ() * 0.45;
        level.addParticle(ParticleTypes.CLOUD, x + (level.random.nextDouble() - 0.5) * 0.1,
            worldPosition.getY() + 0.75, z + (level.random.nextDouble() - 0.5) * 0.1, facing.getStepX() * 0.02, 0.03,
            facing.getStepZ() * 0.02);
    }

    private void setFlags(boolean needsHeat, boolean stalled, boolean running) {
        if (this.needsHeat == needsHeat && this.stalled == stalled && this.running == running)
            return;
        this.needsHeat = needsHeat;
        this.stalled = stalled;
        this.running = running;
        markDirty();
    }

    private void setRecipe(@Nullable PotDistillingRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        markDirty();
    }

    /**
     * The recipe the input tank satisfies, preferring one whose heat is met. Searches again only after the input or
     * the heat changed, or while the current recipe doesn't match anymore.
     */
    private @Nullable PotDistillingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matchesFluid(fluid) && (!recheck || lastRecipe.heatSatisfied(heat)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        PotDistillingRecipe found = null;
        for (RecipeHolder<PotDistillingRecipe> holder : recipes()) {
            PotDistillingRecipe candidate = holder.value();
            if (!candidate.matchesFluid(fluid))
                continue;
            if (candidate.heatSatisfied(heat)) {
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
    private static List<RecipeHolder<PotDistillingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<PotDistillingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(PotStills.POT_DISTILLING.<SingleRecipeInput, PotDistillingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<PotDistillingRecipe> holder : recipes())
            if (holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    /** Runs the recipe as often as the input and the output room allow (once, or up to 16 times compressed). */
    private int complete(PotDistillingRecipe recipe) {
        int runs = 0;
        int max = compressed ? COMPRESSED_RUNS : 1;
        while (runs < max && recipe.matchesFluid(input.getFluid())) {
            List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
            FluidStack[] fluids = ProcessingOutputs.routeFluids(outputA, outputB,
                com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.boostResults(level, worldPosition, recipe.getFluidResults()));
            if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
                break;
            input.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
            outputA.setFluid(fluids[0]);
            outputB.setFluid(fluids[1]);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            runs++;
        }
        if (runs > 0)
            markDirty();
        return runs;
    }

    // ---- Block entity plumbing ----------------------------------------------------------------------------------

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    public void destroy() {
        super.destroy();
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
        compound.putInt("HeatLevel", heat.ordinal());
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputA", outputA.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputB", outputB.writeToNBT(registries, new CompoundTag()));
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
        HeatLevel[] levels = HeatLevel.values();
        heat = levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))];
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, compound.getCompound("Items"));
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            outputInv.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
        recheck = true;
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.pot_still.state",
            Component.translatable("createevenmorerecipes.pot_still.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.pot_still.heat",
            Component.translatable("createevenmorerecipes.pot_still.heat." + heatKey())), ChatFormatting.GRAY));
        if (state() == State.RUNNING)
            tooltip.add(line(Component.translatable("createevenmorerecipes.pot_still.progress", progressPercent()),
                ChatFormatting.GREEN));
        if (active && needsHeat)
            tooltip.add(line(Component.translatable("createevenmorerecipes.pot_still.needs_heat"), ChatFormatting.RED));
        com.more_recipes.even_more_recipes.fluids.coil.CondensingCoils.addGoggleLine(tooltip, level, worldPosition, "pot_still");
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.pot_still.stalled"), ChatFormatting.RED));
        return true;
    }

    private String heatKey() {
        if (heat == HeatLevel.SEETHING)
            return "superheated";
        return HeatCondition.HEATED.testBlazeBurner(heat) ? "heated" : "none";
    }

    private ChatFormatting stateColour() {
        return switch (state()) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED, NEEDS_HEAT -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Three tanks: [0] input, [1] and [2] outputs. */
    private class StillFluidHandler implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        /** Input the Still can't use (no recipe takes it, e.g. after a reload) can be drained so it never jams. */
        private boolean inputStuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 3;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? input.getFluid() : tank == 1 ? outputA.getFluid() : outputB.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return input.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? input.fill(resource, action) : 0;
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
            return inputStuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {outputA, outputB}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return inputStuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    /** The output buffer: extract only. */
    private class StillItems implements IItemHandler {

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
