package com.more_recipes.even_more_recipes.ore_processing.autoclave;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.lubrication.LubricatedMachine;
import com.more_recipes.even_more_recipes.lubrication.Lubrications;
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
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Autoclave: a pressure vessel that cooks items and a fluid into items and fluids (recipe type
 * {@code createevenmorerecipes:autoclaving}). It is the Flotation Cell's heated, kinetic cousin.
 * <p>
 * <b>Power.</b> A shaft from the top (the Blaze Burner heating it sits below). It only runs at {@link #MIN_RPM} or
 * more; progress per tick is RPM / 64 (x2 compressed), so a recipe's {@code processing_time} is its length at 64 RPM.
 * <p>
 * <b>Heat.</b> The block below is read on lazy ticks and neighbour changes ({@link AutoclaveHeat}). A recipe runs only
 * if the burner's heat meets its {@code heat_requirement} and, for {@code "ultra": true} recipes, the burner is an
 * Ultra-heated Extreme Blaze Burner. A recipe whose heat is missing never consumes anything: the state is
 * {@link State#NEEDS_HEAT}. When several recipes match the inputs, one whose heat is met is preferred.
 * <p>
 * <b>Stall rule.</b> When a run completes, its input is consumed and its outputs inserted only if ALL of them fit
 * (items in the output buffer, fluids in the two output tanks); otherwise the machine stalls with full progress until
 * something is taken out.
 * <p>
 * Pipes see three tanks: fill goes only into the input tank, drain only comes out of the output tanks. The item
 * handler inserts into the input slots (only items some recipe uses) and extracts from the output buffer.
 * <p>
 * The Compressed Autoclave is the same class with the {@code compressed} flag: {@value CompressedMachine#SPEED_MULTIPLIER}x
 * faster, up to {@value #COMPRESSED_RUNS} runs per cycle, 8x the tank size, 8 input and 18 output slots.
 */
public class AutoclaveBlockEntity extends KineticBlockEntity implements CompressedMachine, HeatDemander, LubricatedMachine {

    public static final int MIN_RPM = 64;
    /** Stress per RPM (like Create's Mechanical Press); the compressed one multiplies it. */
    public static final double STRESS_IMPACT = 8;
    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int INPUT_SLOTS = 2;
    public static final int COMPRESSED_INPUT_SLOTS = 8;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_RUNS = 16;

    // These are assigned after super(): Create's constructor runs addBehaviours before this class's fields exist.
    private final boolean compressed;
    public final ItemStackHandler inputInv;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new AutoclaveFluidHandler();
    private final IItemHandler itemHandler;

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    /** 0 if the active recipe's heat is met, 1 if it needs more heat, 2 if it needs Ultra heat. */
    private int needsHeat;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable AutoclaveRecipe lastRecipe;

    public AutoclaveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        setLazyTickRate(10);
        int capacity = compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY;
        inputInv = new ItemStackHandler(compressed ? COMPRESSED_INPUT_SLOTS : INPUT_SLOTS) {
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
        input = tank(capacity, true);
        outputA = tank(capacity, false);
        outputB = tank(capacity, false);
        outputInv = new ItemStackHandler(compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new AutoclaveItems();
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

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public boolean isStalled() {
        return stalled;
    }

    /** True while the Autoclave is making progress (server and, through sync, client). */
    public boolean isRunning() {
        return running;
    }

    /** The heat under the Autoclave as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** What the machine is doing, for goggles and Display Links. */
    public enum State { IDLE, RUNNING, STALLED, TOO_SLOW, NEEDS_HEAT }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        if (needsHeat != 0)
            return State.NEEDS_HEAT;
        return Math.abs(getSpeed()) < MIN_RPM ? State.TOO_SLOW : State.RUNNING;
    }

    /** True if the heat the active recipe is missing is Ultra heat (not just more heat). */
    public boolean needsUltra() {
        return needsHeat == 2;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /**
     * What a Heat Exchanger below should provide: the active recipe's heat while the Autoclave turns fast enough to
     * work (nothing while stalled, too slow, or for an Ultra recipe, which no exchanger can serve).
     */
    @Override
    public HeatCondition heatDemand() {
        if (lastRecipe == null || stalled || lastRecipe.ultra() || Math.abs(getSpeed()) < MIN_RPM)
            return HeatCondition.NONE;
        return lastRecipe.heat();
    }

    /** Asks for a new look at the burner below (a neighbour changed). Done on the next tick. */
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

        AutoclaveRecipe recipe = findRecipe();
        if (recipe == null) {
            setNeedsHeat(0);
            setStalled(false);
            setRunning(false);
            return;
        }
        setNeedsHeat(recipe.heatSatisfied(heat) ? 0 : recipe.ultra() ? 2 : 1);
        if (needsHeat != 0) {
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
            progress = Math.min(time, progress + speed / MIN_RPM * (compressed ? SPEED_MULTIPLIER : 1)
                * Lubrications.speedFactor(this));
        if (progress < time) {
            setRunning(true);
            return;
        }

        int runs = complete(recipe);
        if (runs > 0) {
            if (recipe.ultra())
                awardUltraGrowth(recipe);
            progress = 0;
            setStalled(false);
            setRunning(true);
        } else {
            // Output is full: keep the progress and try again every tick.
            setStalled(true);
            setRunning(false);
        }
    }

    /** Light puffs of steam from the top edge while it works. */
    private void clientTick() {
        if (!running || level.getGameTime() % 6 != 0)
            return;
        var random = level.random;
        double angle = random.nextDouble() * Math.PI * 2;
        double x = worldPosition.getX() + 0.5 + Math.cos(angle) * 0.34;
        double z = worldPosition.getZ() + 0.5 + Math.sin(angle) * 0.34;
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

    private boolean inputItemsEmpty() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private void setRecipe(@Nullable AutoclaveRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    /**
     * The recipe the input slots and tank satisfy, preferring one whose heat is met (so the same inputs can have a
     * plain and an Ultra recipe). Searches again only after the inputs or the heat changed, or while the current
     * recipe doesn't match anymore.
     */
    private @Nullable AutoclaveRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty() || inputItemsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(inputInv, fluid) && (!recheck || lastRecipe.heatSatisfied(heat)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        AutoclaveRecipe found = null;
        for (RecipeHolder<AutoclaveRecipe> holder : recipes()) {
            AutoclaveRecipe candidate = holder.value();
            if (!candidate.matches(inputInv, fluid))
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
    private static List<RecipeHolder<AutoclaveRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<AutoclaveRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(BulkRecipeTypes.AUTOCLAVING.<SingleRecipeInput, AutoclaveRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null)
            return false;
        for (RecipeHolder<AutoclaveRecipe> holder : recipes())
            if (holder.value().input().ingredient().test(fluid))
                return true;
        return false;
    }

    /** True if some recipe has an ingredient that takes this item. */
    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<AutoclaveRecipe> holder : recipes())
            if (holder.value().usesItem(stack))
                return true;
        return false;
    }

    /** Runs the recipe as often as the input and the output room allow (once, or up to 16 times compressed). */
    private int complete(AutoclaveRecipe recipe) {
        int runs = 0;
        int max = compressed ? COMPRESSED_RUNS : 1;
        while (runs < max && recipe.matches(inputInv, input.getFluid())) {
            List<ItemStack> items = recipe.rollResults(level.random);
            FluidStack[] fluids = ProcessingOutputs.routeFluids(outputA, outputB, recipe.getFluidResults());
            if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
                break;
            recipe.consume(inputInv);
            input.drain(recipe.input().amount(), IFluidHandler.FluidAction.EXECUTE);
            outputA.setFluid(fluids[0]);
            outputB.setFluid(fluids[1]);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            runs++;
        }
        if (runs > 0) {
            dirty = true;
            setChanged();
        }
        return runs;
    }

    /** Fires the Tenfold trigger for the players within 16 blocks (only when an Ultra run completes). */
    private void awardUltraGrowth(AutoclaveRecipe recipe) {
        ItemStack main = recipe.getRollableResults().isEmpty() ? ItemStack.EMPTY
            : recipe.getRollableResults().get(0).getStack();
        for (ServerPlayer player : level.getEntitiesOfClass(ServerPlayer.class, new AABB(worldPosition).inflate(16)))
            Autoclaves.ULTRA_GROWTH_TRIGGER.get().trigger(player, main);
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
        compound.putInt("NeedsHeat", needsHeat);
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputA", outputA.writeToNBT(registries, new CompoundTag()));
        compound.put("OutputB", outputB.writeToNBT(registries, new CompoundTag()));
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
        needsHeat = compound.getInt("NeedsHeat");
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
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
        tooltip.add(line(Component.translatable("createevenmorerecipes.autoclave.heat",
            Component.translatable("createevenmorerecipes.autoclave.heat." + heat.key())), ChatFormatting.GRAY));
        if (Math.abs(getSpeed()) < MIN_RPM)
            tooltip.add(line(Component.translatable("createevenmorerecipes.autoclave.too_slow", MIN_RPM), ChatFormatting.RED));
        if (active && needsHeat != 0)
            tooltip.add(line(Component.translatable(needsUltra() ? "createevenmorerecipes.autoclave.needs_ultra"
                : "createevenmorerecipes.autoclave.needs_heat"), ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.autoclave.stalled"), ChatFormatting.RED));
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Three tanks: [0] input, [1] and [2] outputs (the Centrifuge's behaviour). */
    private class AutoclaveFluidHandler implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        /** Input the machine can't use (no recipe takes it, e.g. after a reload) can be drained so it never jams. */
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

    /**
     * Slots [0, n) are the input slots (insert only items some recipe uses; an item no recipe uses, left over after
     * a reload, may be taken back out), the rest are the output buffer (extract only).
     */
    private class AutoclaveItems implements IItemHandler {

        private int inputs() {
            return inputInv.getSlots();
        }

        @Override
        public int getSlots() {
            return inputs() + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < inputs() ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - inputs());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot < inputs() ? inputInv.insertItem(slot, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot >= inputs())
                return outputInv.extractItem(slot - inputs(), amount, simulate);
            return isRecipeItem(inputInv.getStackInSlot(slot)) ? ItemStack.EMPTY : inputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < inputs() ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - inputs());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < inputs() && inputInv.isItemValid(slot, stack);
        }
    }
}
