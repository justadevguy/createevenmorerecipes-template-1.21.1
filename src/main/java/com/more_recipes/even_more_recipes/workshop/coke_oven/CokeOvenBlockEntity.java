package com.more_recipes.even_more_recipes.workshop.coke_oven;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import com.more_recipes.even_more_recipes.growing.FanAdvancements;
import com.more_recipes.even_more_recipes.infrastructure.smokestack.SmokestackDraft;
import com.more_recipes.even_more_recipes.workshop.WorkshopFluids;
import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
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
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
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
 * The brain of a Coke Oven (and, with {@code compressed}, a Compressed Coke Oven). It needs no power or fuel: while the
 * multiblock around it is complete ({@link CokeOvenStructure}) it bakes the stack in its input slot into coke, charcoal
 * and Creosote ({@code createevenmorerecipes:coking}).
 * <p>
 * <b>Batch</b>: a cycle bakes up to {@link #BATCH} items of the input stack at once (Compressed {@link #COMPRESSED_BATCH}),
 * in one recipe time. <b>Speed</b>: x1; x2 while Plant Oil is in the input tank (1 mB per {@value #OIL_TICKS_PER_MB} ticks
 * of baking); a Bellows blowing into the controller (or a Valve) multiplies it by {@code 1 + strength} (up to x2 more,
 * x4 in all). <b>Stall rule</b>: a batch finishes only if its items and Creosote fit; otherwise the oven waits at full
 * progress, shrinking the batch to what fits. An unformed oven does nothing.
 */
public class CokeOvenBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, BellowsTarget {

    public static final int BATCH = 8;
    public static final int COMPRESSED_BATCH = 32;
    public static final int OIL_TICKS_PER_MB = 4;
    public static final int CHECK_INTERVAL = 20;
    public static final int OIL_CAPACITY = 2000;
    public static final int COMPRESSED_OIL_CAPACITY = 8000;
    public static final int CREOSOTE_CAPACITY = 8000;
    public static final int COMPRESSED_CREOSOTE_CAPACITY = 32000;
    public static final int GAS_CAPACITY = 2000;
    public static final int COMPRESSED_GAS_CAPACITY = 16000;

    /** What the oven is doing (goggles, Display Source). */
    public enum State { UNFORMED, IDLE, BAKING, STALLED }

    // Assigned after super(): Create's constructor runs addBehaviours first.
    public final boolean compressed;
    /** NONE, COMPRESSED, or SUPER (a Supercompressed controller on the same 5x5x5 shell of Compressed bricks and valves). */
    public final CompressionTier tier;
    public final ItemStackHandler inputInv;
    public final ItemStackHandler outputInv;
    public final FluidTank oilTank;
    public final FluidTank creosoteTank;
    /** The recipe's second fluid (Coke Oven Gas), drain-only. */
    public final FluidTank gasTank;
    private final IItemHandler itemHandler;
    private final IFluidHandler fluidHandler;

    private boolean formed;
    /** I8 Smokestacks: the best column over the top layer (recounted with the structure check, synced for goggles). Speed only: no fuel. */
    private SmokestackDraft.Draft draft = SmokestackDraft.Draft.NONE;
    private boolean checkNow = true;
    private int checkCooldown;
    private @Nullable CokingRecipe current;
    private boolean inputsChanged = true;
    private float progress;
    private boolean stalled;
    private int oilTicks;
    private long bellowsTime = Long.MIN_VALUE / 2;
    private float bellowsStrength;
    private boolean dirty;
    // Client copies.
    private State clientState = State.UNFORMED;
    private int clientTime;
    private int clientSpeedTenths = 10;

    public CokeOvenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.tier = WorkshopMachines.tierOf(compressed, state);
        formed = state.getValue(CokeOvenControllerBlock.FORMED);
        inputInv = new ItemStackHandler(1) {
            @Override
            protected void onContentsChanged(int slot) {
                inputsChanged = true;
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(compressed ? tier.slots(18) : 9) {
            @Override
            protected void onContentsChanged(int slot) {
                markDirty();
            }
        };
        oilTank = new FluidTank(compressed ? tier.tanks(COMPRESSED_OIL_CAPACITY) : OIL_CAPACITY, CokeOvenBlockEntity::isPlantOil) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        creosoteTank = new FluidTank(compressed ? tier.tanks(COMPRESSED_CREOSOTE_CAPACITY) : CREOSOTE_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        gasTank = new FluidTank(compressed ? tier.tanks(COMPRESSED_GAS_CAPACITY) : GAS_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                markDirty();
            }
        };
        itemHandler = new OvenItems();
        fluidHandler = new OvenFluids();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        // Belts and chutes facing the oven insert through the item handler.
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    static boolean isPlantOil(FluidStack stack) {
        return stack.getFluid().isSame(WorkshopFluids.PLANT_OIL.source().get());
    }

    // ---- Public API ---------------------------------------------------------------------------------------------

    public boolean isFormed() {
        return formed;
    }

    public int batch() {
        return compressed ? tier.batch(COMPRESSED_BATCH) : BATCH;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public Direction front() {
        return getBlockState().getValue(CokeOvenControllerBlock.FACING);
    }

    /** Check the structure on the next tick. */
    public void requestCheck() {
        checkNow = true;
    }

    /** True if some coking recipe takes this stack. */
    public boolean canInsertStack(ItemStack stack) {
        return level != null && !stack.isEmpty() && recipeFor(stack) != null;
    }

    /** Puts a stack into the input slot (only items a recipe takes, and only into an empty or same-item slot); returns what is left. */
    public ItemStack insertInput(ItemStack stack, boolean simulate) {
        if (!formed || !canInsertStack(stack))
            return stack;
        return inputInv.insertItem(0, stack, simulate);
    }

    public State state() {
        if (level != null && level.isClientSide)
            return clientState;
        if (!formed)
            return State.UNFORMED;
        if (stalled)
            return State.STALLED;
        return current == null ? State.IDLE : State.BAKING;
    }

    public int progressPercent() {
        int time = level != null && level.isClientSide ? clientTime : current == null ? 0 : processingTime(current);
        return time <= 0 ? 0 : Math.min(100, (int) (progress * 100 / time));
    }

    /** Speed multiplier now (1 to 4). On the client, as of the last sync. */
    public float speed() {
        if (level != null && level.isClientSide)
            return clientSpeedTenths / 10f;
        return computeSpeed();
    }

    private float computeSpeed() {
        float speed = 1;
        if (oilTank.getFluidAmount() > 0)
            speed *= 2;
        if (level != null && level.getGameTime() - bellowsTime <= 2)
            speed *= 1 + bellowsStrength;
        if (tier == CompressionTier.SUPER)
            speed *= (float) CompressionTier.SUPER_SPEED_FACTOR; // Supercompressed: 1.5x the Compressed oven
        return speed * draft.heat(); // I8 Smokestacks: draft speed
    }

    @Override
    public void onBellows(float strength) {
        if (level == null)
            return;
        bellowsTime = level.getGameTime();
        bellowsStrength = Math.max(0, Math.min(1, strength));
    }

    private int processingTime(CokingRecipe recipe) {
        int time = recipe.getProcessingDuration();
        return time > 0 ? time : 100;
    }

    private List<RecipeHolder<CokingRecipe>> recipes() {
        RecipeType<CokingRecipe> type = CokeOvens.COKING.<SingleRecipeInput, CokingRecipe>getType();
        return level.getRecipeManager().getAllRecipesFor(type);
    }

    private @Nullable CokingRecipe recipeFor(ItemStack stack) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        for (RecipeHolder<CokingRecipe> holder : recipes())
            if (holder.value().matches(input, level))
                return holder.value();
        return null;
    }

    // ---- Server tick --------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        long time = level.getGameTime();
        if (dirty && time % 5 == 0) {
            dirty = false;
            sendData();
        }
        if (checkNow || --checkCooldown <= 0) {
            checkNow = false;
            checkCooldown = CHECK_INTERVAL;
            revalidate();
        }
        if (!formed) {
            progress = 0;
            stalled = false;
            current = null;
            return;
        }
        bake(time);
    }

    private void revalidate() {
        CokeOvenStructure.Report report = CokeOvenStructure.check(level, worldPosition, front(), compressed);
        if (report.unloaded())
            return;
        boolean now = report.formed();
        if (now != formed) {
            formed = now;
            markDirty();
            if (now && level instanceof ServerLevel server) {
                FanAdvancements.awardNear(server, worldPosition.getCenter(), "workshop/coke_oven");
                if (compressed)
                    FanAdvancements.awardNear(server, worldPosition.getCenter(), "workshop/compressed_coke_oven");
            }
        }
        SmokestackDraft.Draft newDraft = now ? SmokestackDraft.best(level, SmokestackDraft.above(worldPosition, front(),
            CokeOvenStructure.size(compressed), CokeOvenStructure.size(compressed) / 2), compressed) : SmokestackDraft.Draft.NONE;
        if (!newDraft.equals(draft)) {
            draft = newDraft;
            markDirty();
        }
        BlockState state = getBlockState();
        if (state.getValue(CokeOvenControllerBlock.FORMED) != formed)
            level.setBlock(worldPosition, state.setValue(CokeOvenControllerBlock.FORMED, formed)
                .setValue(CokeOvenControllerBlock.LIT, false), 3);
    }

    private void bake(long time) {
        ItemStack input = inputInv.getStackInSlot(0);
        if (input.isEmpty()) {
            current = null;
            progress = 0;
            setStalled(false);
            setLit(false);
            return;
        }
        if (inputsChanged || current == null || !current.matches(new SingleRecipeInput(input), level)) {
            inputsChanged = false;
            CokingRecipe found = recipeFor(input);
            if (found != current) {
                progress = 0;
                markDirty();
            }
            current = found;
        }
        if (current == null) {
            progress = 0;
            setStalled(false);
            setLit(false);
            return;
        }

        int total = processingTime(current);
        if (progress < total) {
            float speed = computeSpeed();
            progress = Math.min(total, progress + speed);
            if (oilTank.getFluidAmount() > 0 && ++oilTicks >= OIL_TICKS_PER_MB) {
                oilTicks = 0;
                oilTank.drain(1, IFluidHandler.FluidAction.EXECUTE);
            }
            if (time % 10 == 0)
                dirty = true;
        }
        if (progress >= total) {
            if (complete() > 0) {
                progress = 0;
                setStalled(false);
            } else {
                setStalled(true);
            }
        }
        setLit(!stalled);
    }

    /** Bakes as many items as the batch, the input and the output room allow; returns how many (0: nothing fits). */
    private int complete() {
        ItemStack input = inputInv.getStackInSlot(0);
        for (int runs = Math.min(input.getCount(), batch()); runs >= 1; runs--) {
            if (!fits(runs))
                continue;
            List<ItemStack> items = new ArrayList<>();
            for (int i = 0; i < runs; i++)
                items.addAll(current.rollResults(level.random));
            inputInv.extractItem(0, runs, false);
            for (ItemStack stack : items)
                ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
            FluidStack fluid = current.fluidResult();
            if (!fluid.isEmpty())
                creosoteTank.fill(fluid.copyWithAmount(fluid.getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
            FluidStack gas = current.gasResult();
            if (!gas.isEmpty())
                gasTank.fill(gas.copyWithAmount(gas.getAmount() * runs), IFluidHandler.FluidAction.EXECUTE);
            markDirty();
            return runs;
        }
        return 0;
    }

    /** True if {@code runs} items' worth of the best-case results fit the output buffer and both fluid tanks. */
    private boolean fits(int runs) {
        if (!fluidFits(creosoteTank, current.fluidResult(), runs) || !fluidFits(gasTank, current.gasResult(), runs))
            return false;
        ItemStackHandler test = new ItemStackHandler(outputInv.getSlots());
        for (int slot = 0; slot < outputInv.getSlots(); slot++)
            test.setStackInSlot(slot, outputInv.getStackInSlot(slot).copy());
        for (ProcessingOutput output : current.getRollableResults()) {
            ItemStack stack = output.getStack();
            if (stack.isEmpty())
                continue;
            if (!ItemHandlerHelper.insertItemStacked(test, stack.copyWithCount(stack.getCount() * runs), false).isEmpty())
                return false;
        }
        return true;
    }

    private static boolean fluidFits(FluidTank tank, FluidStack fluid, int runs) {
        if (fluid.isEmpty())
            return true;
        if (!tank.isEmpty() && !FluidStack.isSameFluidSameComponents(tank.getFluid(), fluid))
            return false;
        return tank.getFluidAmount() + (long) fluid.getAmount() * runs <= tank.getCapacity();
    }

    private void setStalled(boolean value) {
        if (stalled == value)
            return;
        stalled = value;
        markDirty();
    }

    private void setLit(boolean lit) {
        BlockState state = getBlockState();
        if (state.getValue(CokeOvenControllerBlock.LIT) == lit)
            return;
        level.setBlock(worldPosition, state.setValue(CokeOvenControllerBlock.LIT, lit), 3);
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Client -------------------------------------------------------------------------------------------------

    /** Smoke out of the door and out of the top of the oven while it bakes. */
    private void clientTick() {
        if (!getBlockState().getValue(CokeOvenControllerBlock.LIT))
            return;
        RandomSource random = level.random;
        Direction front = front();
        if (random.nextInt(6) == 0)
            level.addParticle(ParticleTypes.SMOKE, worldPosition.getX() + .5 + front.getStepX() * .6 + (random.nextDouble() - .5) * .5,
                worldPosition.getY() + .35, worldPosition.getZ() + .5 + front.getStepZ() * .6 + (random.nextDouble() - .5) * .5,
                0, .02, 0);
        if (random.nextInt(compressed ? 5 : 8) == 0) {
            int half = CokeOvenStructure.size(compressed) / 2;
            BlockPos top = worldPosition.relative(front.getOpposite(), half).above(half + 1);
            level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, top.getX() + .5 + (random.nextDouble() - .5) * .4, top.getY() + .1,
                top.getZ() + .5 + (random.nextDouble() - .5) * .4, 0, .06, 0);
        }
    }

    // ---- Persistence --------------------------------------------------------------------------------------------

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
        compound.putBoolean("Formed", formed);
        compound.putFloat("Progress", progress);
        compound.putBoolean("Stalled", stalled);
        compound.putInt("Draft", draft.pack());
        compound.put("Inputs", inputInv.serializeNBT(registries));
        compound.put("Outputs", outputInv.serializeNBT(registries));
        compound.put("OilTank", oilTank.writeToNBT(registries, new CompoundTag()));
        compound.put("CreosoteTank", creosoteTank.writeToNBT(registries, new CompoundTag()));
        compound.put("GasTank", gasTank.writeToNBT(registries, new CompoundTag()));
        if (clientPacket) {
            compound.putInt("State", state().ordinal());
            compound.putInt("Time", current == null ? 0 : processingTime(current));
            compound.putInt("SpeedTenths", Math.round(computeSpeed() * 10));
        }
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        formed = compound.getBoolean("Formed");
        progress = compound.getFloat("Progress");
        stalled = compound.getBoolean("Stalled");
        draft = SmokestackDraft.Draft.unpack(compound.getInt("Draft"));
        readInventory(inputInv, compound.getCompound("Inputs"), registries);
        readInventory(outputInv, compound.getCompound("Outputs"), registries);
        oilTank.readFromNBT(registries, compound.getCompound("OilTank"));
        creosoteTank.readFromNBT(registries, compound.getCompound("CreosoteTank"));
        gasTank.readFromNBT(registries, compound.getCompound("GasTank"));
        if (clientPacket) {
            State[] states = State.values();
            clientState = states[Math.floorMod(compound.getInt("State"), states.length)];
            clientTime = compound.getInt("Time");
            clientSpeedTenths = compound.contains("SpeedTenths") ? compound.getInt("SpeedTenths") : 10;
        }
        inputsChanged = true;
        checkNow = true;
        super.read(compound, registries, clientPacket);
    }

    private static void readInventory(ItemStackHandler inventory, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inventory.getSlots(); slot++)
            inventory.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.workshop.coke_oven.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        State state = state();
        if (state == State.UNFORMED) {
            int size = CokeOvenStructure.size(compressed);
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "unformed", size, size, size))
                .withStyle(ChatFormatting.RED));
            CokeOvenStructure.Report report = CokeOvenStructure.check(level, worldPosition, front(), compressed);
            if (report.unloaded()) {
                tooltip.add(Component.literal("    ").append(Component.translatable(key + "unloaded")).withStyle(ChatFormatting.GRAY));
            } else {
                if (report.wrongShell() > 0)
                    tooltip.add(Component.literal("    ").append(Component.translatable(key + "missing_shell", report.wrongShell(),
                        CokeOvens.bricks(compressed).get().getName())).withStyle(ChatFormatting.GOLD));
                if (report.blockedInterior() > 0)
                    tooltip.add(Component.literal("    ").append(Component.translatable(key + "blocked_inside", report.blockedInterior()))
                        .withStyle(ChatFormatting.GOLD));
                BlockPos bad = report.firstBad();
                if (bad != null)
                    tooltip.add(Component.literal("    ").append(Component.translatable(key + "first_bad", bad.getX(), bad.getY(), bad.getZ()))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
            return true;
        }
        Component status = switch (state) {
            case IDLE -> Component.translatable(key + "idle").withStyle(ChatFormatting.GRAY);
            case BAKING -> Component.translatable(key + "baking", progressPercent()).withStyle(ChatFormatting.GREEN);
            default -> Component.translatable(key + "stalled").withStyle(ChatFormatting.RED);
        };
        tooltip.add(Component.literal("    ").append(status));
        tier.addGoggleLine(tooltip);
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "batch", batch())).withStyle(ChatFormatting.DARK_GRAY));
        float speed = speed();
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "speed", String.format("%.1f", speed)))
            .withStyle(speed > 1 ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        draft.addGoggles(tooltip, true, false);
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** Slot 0 takes bakeable items (only while formed); slots 1.. are the output buffer (extract only). */
    private class OvenItems implements IItemHandler {

        @Override
        public int getSlots() {
            return 1 + outputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? inputInv.getStackInSlot(0) : outputInv.getStackInSlot(slot - 1);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return slot == 0 ? insertInput(stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            if (slot > 0)
                return outputInv.extractItem(slot - 1, amount, simulate);
            // An input nothing can bake any more may be taken back so it never jams.
            ItemStack inSlot = inputInv.getStackInSlot(0);
            if (inSlot.isEmpty() || (level != null && canInsertStack(inSlot)))
                return ItemStack.EMPTY;
            return inputInv.extractItem(0, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? inputInv.getSlotLimit(0) : outputInv.getSlotLimit(slot - 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && formed && canInsertStack(stack);
        }
    }

    /**
     * Tank 0 is the Plant Oil input (fill only, only while formed), tank 1 the Creosote output and tank 2 the Coke Oven
     * Gas output (both drain only). Draining by fluid takes from the tank holding it; by amount, Creosote first, then gas.
     */
    private class OvenFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 3;
        }

        private FluidTank tankAt(int tank) {
            return tank == 0 ? oilTank : tank == 1 ? creosoteTank : gasTank;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tankAt(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tankAt(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && isPlantOil(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return formed && isPlantOil(resource) ? oilTank.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            FluidStack drained = creosoteTank.drain(resource, action);
            return drained.isEmpty() ? gasTank.drain(resource, action) : drained;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            FluidStack drained = creosoteTank.drain(maxDrain, action);
            return drained.isEmpty() ? gasTank.drain(maxDrain, action) : drained;
        }
    }
}
