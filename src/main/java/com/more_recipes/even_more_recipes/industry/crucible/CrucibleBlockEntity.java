package com.more_recipes.even_more_recipes.industry.crucible;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fluids.oxygen_injector.OxygenBoostTarget;
import com.more_recipes.even_more_recipes.foundry.heat.Temperature;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.more_recipes.even_more_recipes.ore_processing.autoclave.AutoclaveHeat;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
 * The Steel Crucible: a heated, non-kinetic vessel that smelts items (and optionally a fluid) into items and fluids
 * (recipe type {@code createevenmorerecipes:crucible_smelting}).
 * <p>
 * <b>Heat.</b> The block below is read on lazy ticks and neighbour changes ({@link AutoclaveHeat}, as the Autoclave
 * does). A recipe runs only if the heat meets its {@code heat_requirement}. A recipe whose heat is missing never
 * progresses and never consumes anything: the state is {@link State#NEEDS_HEAT}. When several recipes match the
 * inputs, one whose heat is met is preferred.
 * <p>
 * <b>Progress</b> is 1 per tick (the Compressed one 2), so {@code processing_time} is in ticks.
 * <p>
 * <b>Stall rule.</b> When a run completes, its input is consumed and its outputs inserted only if ALL of them fit
 * (items in the output buffer, fluids in the two output tanks); otherwise the machine stalls with full progress until
 * something is taken out.
 * <p>
 * Pipes see three tanks: fill goes only into the input tank (only fluids some recipe takes), drain only comes out of
 * the output tanks. The item handler inserts into the input slots (only items some recipe uses) and extracts from
 * the output buffer.
 * <p>
 * The Compressed Crucible is the same class with the {@code compressed} flag: {@value CompressedMachine#SPEED_MULTIPLIER}x
 * faster, up to {@value #COMPRESSED_RUNS} runs per cycle, 8x the tank size, 8 input and 18 output slots.
 */
public class CrucibleBlockEntity extends SmartBlockEntity
    implements CompressedMachine, IHaveGoggleInformation, HeatDemander, OxygenBoostTarget {

    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int INPUT_SLOTS = 4;
    public static final int COMPRESSED_INPUT_SLOTS = 8;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_RUNS = 16;

    // These are assigned after super(): nothing here may be needed by Create's constructor.
    private final boolean compressed;
    public final ItemStackHandler inputInv;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new CrucibleFluidHandler();
    private final IItemHandler itemHandler;
    /** Client: the fill of the fluid the renderer draws, smoothed. */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);

    private boolean levelInit;
    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    /** I8 Smokestacks: the column above (recounted every 20 ticks, synced for goggles). Speeds up progress; no fuel here. */
    private SmokestackDraft.Draft draft = SmokestackDraft.Draft.NONE;
    private int draftCooldown;
    private boolean recheck = true;
    private @Nullable CrucibleSmeltingRecipe lastRecipe;
    private long oxygenTick = Long.MIN_VALUE / 2;
    private float oxygenSpeedBonus;

    public CrucibleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        this(type, pos, state, compressed, compressed ? COMPRESSED_INPUT_SLOTS : INPUT_SLOTS,
            compressed ? COMPRESSED_OUTPUT_SLOTS : OUTPUT_SLOTS, compressed ? COMPRESSED_TANK_CAPACITY : TANK_CAPACITY);
    }

    /** Industry II: a smaller vessel (the Cast Iron Smelter Pot) with its own slot counts and tank size. */
    protected CrucibleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed,
        int inputSlots, int outputSlots, int capacity) {
        super(type, pos, state);
        this.compressed = compressed;
        setLazyTickRate(10);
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
        input = tank(capacity, true);
        outputA = tank(capacity, false);
        outputB = tank(capacity, false);
        outputInv = new ItemStackHandler(outputSlots) {
            @Override
            protected void onContentsChanged(int slot) {
                dirty = true;
                setChanged();
            }
        };
        itemHandler = new CrucibleItems();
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
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Progress per tick before draft and oxygen (1, the Compressed one 2; the Smelter Pot overrides). */
    protected float baseSpeed() {
        return compressed ? SPEED_MULTIPLIER : 1;
    }

    /** Whether this vessel may run the recipe at all (the Smelter Pot refuses recipes that need more than Heated). */
    protected boolean allows(CrucibleSmeltingRecipe recipe) {
        return true;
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

    /** True while the Crucible is making progress (server and, through sync, client). */
    public boolean isRunning() {
        return running;
    }

    /** The heat under the Crucible as last scanned (synced to the client). */
    public AutoclaveHeat heat() {
        return heat;
    }

    /** What the machine is doing, for goggles and Display Links. */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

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

    @Override
    public void onOxygenBoost(int tempBoost, float speedBonus) {
        if (level == null)
            return;
        long time = level.getGameTime();
        oxygenSpeedBonus = time == oxygenTick ? Math.max(oxygenSpeedBonus, speedBonus) : speedBonus;
        oxygenTick = time;
    }

    @Override
    public boolean needsOxygen() {
        return active && !stalled;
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
        if (draftCooldown-- <= 0) {
            draftCooldown = 19;
            SmokestackDraft.Draft found = SmokestackDraft.of(level, worldPosition.above(), compressed);
            if (!found.equals(draft)) {
                draft = found;
                dirty = true;
            }
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        CrucibleSmeltingRecipe recipe = findRecipe();
        if (recipe == null) {
            setNeedsHeat(false);
            setStalled(false);
            setRunning(false);
            return;
        }
        setNeedsHeat(!recipe.heatSatisfied(heat));
        if (needsHeat) {
            setStalled(false);
            setRunning(false);
            return;
        }

        int time = recipe.time();
        float ox = level.getGameTime() - oxygenTick <= Temperature.AIR_TIMEOUT ? 1f + oxygenSpeedBonus : 1f;
        if (progress < time)
            progress = Math.min(time, progress + baseSpeed() * draft.heat() * ox); // I8 Smokestacks + Oxygen Injector
        if (progress < time) {
            setRunning(true);
            return;
        }

        if (complete(recipe) > 0) {
            progress = 0;
            setStalled(false);
            setRunning(true);
        } else {
            // Output is full: keep the progress and try again every tick.
            setStalled(true);
            setRunning(false);
        }
    }

    /** Embers and sparks over the vessel while it works, and the odd crackle. */
    private void clientTick() {
        fluidLevel.tickChaser();
        if (!running)
            return;
        var random = level.random;
        if (level.getGameTime() % 4 == 0) {
            double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
            double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
            level.addParticle(random.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMALL_FLAME, x,
                worldPosition.getY() + 14 / 16.0, z, 0, 0.02, 0);
        }
        if (random.nextInt(80) == 0)
            level.playLocalSound(worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.4f, 0.8f + random.nextFloat() * 0.4f, false);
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

    private boolean inputItemsEmpty() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private void setRecipe(@Nullable CrucibleSmeltingRecipe recipe) {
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
     * The recipe the input slots and tank satisfy, preferring one whose heat is met. Searches again only after the
     * inputs or the heat changed, or while the current recipe doesn't match anymore.
     */
    private @Nullable CrucibleSmeltingRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (inputItemsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(inputInv, fluid) && (!recheck || lastRecipe.heatSatisfied(heat)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        CrucibleSmeltingRecipe found = null;
        for (RecipeHolder<CrucibleSmeltingRecipe> holder : recipes()) {
            CrucibleSmeltingRecipe candidate = holder.value();
            if (!allows(candidate) || !candidate.matches(inputInv, fluid))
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
    private static List<RecipeHolder<CrucibleSmeltingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<CrucibleSmeltingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Crucibles.SMELTING.<SingleRecipeInput, CrucibleSmeltingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null)
            return false;
        for (RecipeHolder<CrucibleSmeltingRecipe> holder : recipes())
            if (allows(holder.value()) && holder.value().hasFluidInput() && holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    /** True if some recipe has an ingredient that takes this item. */
    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<CrucibleSmeltingRecipe> holder : recipes())
            if (allows(holder.value()) && holder.value().usesItem(stack))
                return true;
        return false;
    }

    /** Runs the recipe as often as the input and the output room allow (once, or up to 16 times compressed). */
    private int complete(CrucibleSmeltingRecipe recipe) {
        int runs = 0;
        int max = compressed ? COMPRESSED_RUNS : 1;
        while (runs < max && recipe.matches(inputInv, input.getFluid())) {
            List<ItemStack> items = recipe.rollResults(level.random);
            FluidStack[] fluids = ProcessingOutputs.routeFluids(outputA, outputB, recipe.getFluidResults());
            if (fluids == null || !ProcessingOutputs.itemsFit(outputInv, items))
                break;
            recipe.consume(inputInv);
            if (recipe.hasFluidInput())
                input.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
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
        compound.putInt("Draft", draft.pack());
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
        needsHeat = compound.getBoolean("NeedsHeat");
        draft = SmokestackDraft.Draft.unpack(compound.getInt("Draft"));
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
        if (clientPacket) {
            FluidTank shown = shownTank();
            float target = shown.getFluidAmount() / (float) shown.getCapacity();
            if (levelInit)
                fluidLevel.chase(target, 0.3, Chaser.EXP);
            else
                fluidLevel.startWithValue(target);
            levelInit = true;
        }
    }

    /** The tank the renderer draws as the pool in the vessel: the first output with something in it, else the input. */
    public FluidTank shownTank() {
        if (!outputA.isEmpty())
            return outputA;
        if (!outputB.isEmpty())
            return outputB;
        return input;
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.state",
            Component.translatable("createevenmorerecipes.crucible.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())), ChatFormatting.GRAY));
        if (active && needsHeat)
            tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.needs_heat"), ChatFormatting.RED));
        draft.addGoggles(tooltip, true, false);
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.stalled"), ChatFormatting.RED));
        return true;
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

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Three tanks: [0] input, [1] and [2] outputs (the Autoclave's behaviour). */
    private class CrucibleFluidHandler implements IFluidHandler {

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
    private class CrucibleItems implements IItemHandler {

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
