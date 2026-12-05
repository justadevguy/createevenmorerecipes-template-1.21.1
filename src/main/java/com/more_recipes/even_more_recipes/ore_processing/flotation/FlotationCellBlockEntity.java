package com.more_recipes.even_more_recipes.ore_processing.flotation;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.bulk_processing.BulkRecipeTypes;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.fan_extension.FanBoost;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.EncasedFanBlockEntity;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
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
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Flotation Cell: a froth-flotation vat that turns items and a fluid into items and fluids (recipe type
 * {@code createevenmorerecipes:flotation}). It is not kinetic. Its power is the air current of an Encased Fan blowing
 * into it, and a Fan Extension on that fan speeds it up.
 * <p>
 * <b>Aeration.</b> A fan's current extends from the fan along {@code current.direction} for {@code current.maxDistance}
 * blocks and ends at the first block with a full collision shape ({@code AirCurrent.getFlowLimit} returns the number
 * of free blocks in front of the fan). The cell is such a block, so a fan whose current ends exactly at the cell has
 * {@code maxDistance == distance - 1}. Every lazy tick and neighbour change the server scans the six directions out to
 * the longest fan range; a fan aerates the cell when its current points at the cell, reaches it
 * ({@code maxDistance >= distance - 1}) and the fan turns. Only the first air current source in a direction counts
 * (it shadows the ones behind it). The best fan (speed x Fan Extension multiplier) is used; fans don't stack.
 * <p>
 * Progress per tick is airSpeed / 64 x boost (x2 compressed), so a recipe's {@code processing_time} is its length at
 * 64 RPM with no extension. When a run completes, its input is consumed and its outputs inserted only if ALL of them
 * fit (items in the output buffer, fluids in the two output tanks); otherwise the machine stalls with full progress
 * until something is taken out. A pipe has to carry the Tailings away, or it stops.
 * <p>
 * Pipes see three tanks: fill goes only into the input tank, drain only comes out of the output tanks. The item
 * handler inserts into the input slots (only items some recipe uses) and extracts from the output buffer.
 * <p>
 * The Compressed Flotation Cell is the same class with the {@code compressed} flag: {@value CompressedMachine#SPEED_MULTIPLIER}x
 * faster, up to {@value #COMPRESSED_RUNS} runs per cycle, 8x the tank size, 8 input and 18 output slots.
 */
public class FlotationCellBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation {

    /** The air speed at which a recipe's {@code processing_time} is measured. */
    public static final int REFERENCE_RPM = 64;
    public static final int TANK_CAPACITY = 4000;
    public static final int COMPRESSED_TANK_CAPACITY = 32000;
    public static final int INPUT_SLOTS = 2;
    public static final int COMPRESSED_INPUT_SLOTS = 8;
    public static final int OUTPUT_SLOTS = 9;
    public static final int COMPRESSED_OUTPUT_SLOTS = 18;
    public static final int COMPRESSED_RUNS = 16;

    // These are assigned after super(), like the Centrifuge's: nothing here may be needed by Create's constructor.
    private final boolean compressed;
    public final ItemStackHandler inputInv;
    public final FluidTank input;
    public final FluidTank outputA;
    public final FluidTank outputB;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new FlotationFluidHandler();
    private final IItemHandler itemHandler;
    /** Client: the input tank's fill, smoothed for the renderer. */
    public final LerpedFloat fluidLevel = LerpedFloat.linear().startWithValue(0);

    private boolean levelInit;
    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean aerated;
    private float airSpeed;
    private int boost = 1;
    private boolean dirty;
    private boolean scanRequested;
    private boolean recheck = true;
    private @Nullable FlotationRecipe lastRecipe;

    public FlotationCellBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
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
        itemHandler = new FlotationItems();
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

    public boolean isAerated() {
        return aerated;
    }

    public boolean isStalled() {
        return stalled;
    }

    /** True while the cell is making progress (server and, through sync, client). */
    public boolean isRunning() {
        return running;
    }

    /** The air speed of the fan feeding the cell, in RPM (0 if none), and its Fan Extension multiplier. */
    public float airSpeed() {
        return airSpeed;
    }

    public int boost() {
        return boost;
    }

    /** What the machine is doing, for goggles and Display Links. */
    public enum State { IDLE, RUNNING, STALLED, NO_AIR }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        return aerated ? State.RUNNING : State.NO_AIR;
    }

    /** Progress of the current run, 0 to 100. */
    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /** Asks for a new look at the surrounding fans (a neighbour changed). Done on the next tick. */
    public void requestScan() {
        scanRequested = true;
    }

    // ---- Aeration ---------------------------------------------------------------------------------------------

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        scanRequested = true;
        recheck = true;
    }

    /** The farthest block a fan's current can reach, at the server's fan settings. */
    private static int scanRange() {
        var kinetics = AllConfigs.server().kinetics;
        return (int) Math.ceil(Math.max(kinetics.fanPushDistance.get(), kinetics.fanPullDistance.get()));
    }

    /**
     * Finds the best fan blowing into this cell, see the class comment. A current that ends at the cell has
     * {@code maxDistance == distance - 1} (the cell is the full block that stops it); the 0.01 is float slack.
     */
    private void scanAir() {
        float bestSpeed = 0;
        int bestBoost = 1;
        int range = scanRange();
        for (Direction toFan : Direction.values()) {
            for (int distance = 1; distance <= range; distance++) {
                BlockPos pos = worldPosition.relative(toFan, distance);
                if (!level.isLoaded(pos))
                    break;
                BlockEntity be = level.getBlockEntity(pos);
                if (!(be instanceof IAirCurrentSource source))
                    continue;
                AirCurrent current = source.getAirCurrent();
                float speed = Math.abs(source.getSpeed());
                if (current != null && current.direction == toFan.getOpposite() && speed != 0
                    && current.maxDistance >= distance - 1 - 0.01f) {
                    int multiplier = source instanceof EncasedFanBlockEntity fan ? FanBoost.multiplierFor(level, fan) : 1;
                    if (speed * multiplier > bestSpeed * bestBoost) {
                        bestSpeed = speed;
                        bestBoost = multiplier;
                    }
                }
                break; // the first air current source in a direction shadows the ones behind it
            }
        }
        boolean wasAerated = aerated;
        if (bestSpeed != airSpeed || bestBoost != boost || wasAerated != bestSpeed > 0) {
            airSpeed = bestSpeed;
            boost = bestBoost;
            aerated = bestSpeed > 0;
            dirty = true;
            setChanged();
        }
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
        if (scanRequested) {
            scanRequested = false;
            scanAir();
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }

        FlotationRecipe recipe = findRecipe();
        if (recipe == null) {
            setStalled(false);
            setRunning(false);
            return;
        }
        if (!aerated) {
            setRunning(false);
            return;
        }

        int time = recipe.time();
        if (progress < time)
            progress = Math.min(time, progress + airSpeed / REFERENCE_RPM * boost * (compressed ? SPEED_MULTIPLIER : 1));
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

    private void clientTick() {
        fluidLevel.tickChaser();
        if (!aerated || !running || level.getGameTime() % 4 != 0)
            return;
        var random = level.random;
        double x = worldPosition.getX() + 0.25 + random.nextDouble() * 0.5;
        double z = worldPosition.getZ() + 0.25 + random.nextDouble() * 0.5;
        level.addParticle(ParticleTypes.BUBBLE_POP, x, worldPosition.getY() + 14 / 16.0, z, 0, 0.02, 0);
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

    private boolean inputItemsEmpty() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private void setRecipe(@Nullable FlotationRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    /** The recipe the input slots and tank satisfy. Searches again only after the inputs changed. */
    private @Nullable FlotationRecipe findRecipe() {
        FluidStack fluid = input.getFluid();
        if (fluid.isEmpty() || inputItemsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(inputInv, fluid))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        FlotationRecipe found = null;
        for (RecipeHolder<FlotationRecipe> holder : recipes())
            if (holder.value().matches(inputInv, fluid)) {
                found = holder.value();
                break;
            }
        setRecipe(found);
        return found;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<FlotationRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<FlotationRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(BulkRecipeTypes.FLOTATION.<SingleRecipeInput, FlotationRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null)
            return false;
        for (RecipeHolder<FlotationRecipe> holder : recipes())
            if (holder.value().input().ingredient().test(fluid))
                return true;
        return false;
    }

    /** True if some recipe has an ingredient that takes this item. */
    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<FlotationRecipe> holder : recipes())
            if (holder.value().usesItem(stack))
                return true;
        return false;
    }

    /** Runs the recipe as often as the input and the output room allow (once, or up to 16 times compressed). */
    private int complete(FlotationRecipe recipe) {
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
        compound.putBoolean("Aerated", aerated);
        compound.putFloat("AirSpeed", airSpeed);
        compound.putInt("Boost", boost);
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
        aerated = compound.getBoolean("Aerated");
        airSpeed = compound.getFloat("AirSpeed");
        boost = Math.max(1, compound.getInt("Boost"));
        input.readFromNBT(registries, compound.getCompound("Input"));
        outputA.readFromNBT(registries, compound.getCompound("OutputA"));
        outputB.readFromNBT(registries, compound.getCompound("OutputB"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            float target = input.getFluidAmount() / (float) input.getCapacity();
            if (levelInit)
                fluidLevel.chase(target, 0.3, Chaser.EXP);
            else
                fluidLevel.startWithValue(target);
            levelInit = true;
        }
    }

    // ---- Goggles ----------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        if (aerated)
            tooltip.add(line(Component.translatable("createevenmorerecipes.flotation.aeration",
                Math.round(airSpeed), boost), ChatFormatting.GRAY));
        else
            tooltip.add(line(Component.translatable("createevenmorerecipes.flotation.no_air"), ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.flotation.stalled"), ChatFormatting.RED));
        return true;
    }

    private static Component line(Component text, ChatFormatting colour) {
        return Component.literal("    ").append(text).withStyle(colour);
    }

    // ---- Capabilities -----------------------------------------------------------------------------------------

    /** Three tanks: [0] input, [1] and [2] outputs (the Centrifuge's behaviour). */
    private class FlotationFluidHandler implements IFluidHandler {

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
    private class FlotationItems implements IItemHandler {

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
