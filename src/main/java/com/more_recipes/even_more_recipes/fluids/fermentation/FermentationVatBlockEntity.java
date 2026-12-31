package com.more_recipes.even_more_recipes.fluids.fermentation;

import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines;
import com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier;
import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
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
 * The Fermentation Vat: slow, unpowered brewing. Two 8000 mB input tanks (fill-only, only fluids some recipe takes),
 * four input slots, a 4000 mB fluid output tank, a 2000 mB gas output tank (the carbon dioxide) and nine output slots.
 * <p>
 * A recipe whose items and fluids are all present starts a run of {@code processing_time} ticks (1 per tick); the run
 * keeps going while the inputs stay there. When it is done the inputs are consumed and the outputs inserted only if ALL
 * of them fit, otherwise the Vat stalls with full progress until something is taken out. Pipes see four tanks
 * (fill into the first two, drain from the last two); the item handler takes input items in slots 0-3 and gives
 * output items from slots 4-12.
 */
public class FermentationVatBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation {

    public static final int INPUT_CAPACITY = 8000;
    public static final int FLUID_OUT_CAPACITY = 4000;
    public static final int GAS_OUT_CAPACITY = 2000;
    public static final int INPUT_SLOTS = 4;
    public static final int OUTPUT_SLOTS = 9;

    /** What the Vat is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED }

    /** Tank size factor of the Compressed Vat. */
    public static final int COMPRESSED_FACTOR = 8;

    private final boolean compressed;
    private final CompressionTier compressionTier;
    public final FluidTank[] inputs;
    public final FluidTank fluidOut;
    public final FluidTank gasOut;
    public final ItemStackHandler inputInv = new ItemStackHandler(INPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            recheck = true;
            markDirty();
        }
    };
    public final ItemStackHandler outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
    private final IFluidHandler fluidHandler = new VatFluids();
    private final IItemHandler itemHandler = new VatItems();

    private float progress;
    private int recipeTime;
    private boolean stalled;
    private boolean running;
    private boolean dirty;
    private boolean recheck = true;
    private int lastSignal;
    private @Nullable FermentingRecipe recipe;

    public FermentationVatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        this(type, pos, state, false);
    }

    /** {@code compressed}: 8x tanks and {@value CompressedMachine#SPEED_MULTIPLIER}x speed (F10a). */
    public FermentationVatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.compressionTier = WorkshopMachines.tierOf(compressed, state);
        int factor = (compressed ? COMPRESSED_FACTOR : 1)
            * (compressionTier == CompressionTier.SUPER ? CompressionTier.SUPER_TANK_FACTOR : 1);
        inputs = new FluidTank[] {tank(INPUT_CAPACITY * factor, true), tank(INPUT_CAPACITY * factor, true)};
        fluidOut = tank(FLUID_OUT_CAPACITY * factor, false);
        gasOut = tank(GAS_OUT_CAPACITY * factor, false);
    }

    @Override
    public boolean isCompressed() {
        return compressed;
    }

    @Override
    public CompressionTier compressionTier() {
        return compressionTier;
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

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    public State state() {
        return stalled ? State.STALLED : running ? State.RUNNING : State.IDLE;
    }

    public int progressPercent() {
        return recipe == null || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    /** The fluid output tank's fill level, 0 to 15 (at least 1 with anything in it). */
    public int comparatorSignal() {
        int amount = fluidOut.getFluidAmount();
        return amount <= 0 ? 0 : Math.max(1, amount * 15 / fluidOut.getCapacity());
    }

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    // ---- Recipes --------------------------------------------------------------------------------------------------

    private List<RecipeHolder<FermentingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(FermentationVats.FERMENTING.<SingleRecipeInput, FermentingRecipe>getType());
    }

    /** True if some recipe takes this fluid. */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            for (var ingredient : holder.value().fluidInputs())
                if (ingredient.ingredient().test(fluid))
                    return true;
        return false;
    }

    /** True if some recipe takes this item. */
    public boolean acceptsItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            if (holder.value().acceptsItem(stack))
                return true;
        return false;
    }

    private void findRecipe() {
        recheck = false;
        if (recipe != null && recipe.canRun(inputInv, inputs))
            return;
        FermentingRecipe found = null;
        for (RecipeHolder<FermentingRecipe> holder : recipes())
            if (holder.value().canRun(inputInv, inputs)) {
                found = holder.value();
                break;
            }
        setRecipe(found);
    }

    private void setRecipe(@Nullable FermentingRecipe next) {
        if (next == recipe)
            return;
        // After a reload the recipe is null but the saved progress belongs to the run that was going: keep it.
        boolean restore = recipe == null && next != null && (running || stalled);
        recipe = next;
        if (!restore) {
            progress = 0;
            stalled = false;
            running = false;
        }
        recipeTime = next == null ? 0 : next.time();
        markDirty();
    }

    // ---- Processing -----------------------------------------------------------------------------------------------

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            clientTick();
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
            int signal = comparatorSignal();
            if (signal != lastSignal) {
                lastSignal = signal;
                level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            }
        }
        if (recheck)
            findRecipe();
        if (recipe == null) {
            setFlags(false, false);
            return;
        }
        if (progress < recipeTime)
            progress += (int) compressionTier.speedFactor();
        if (progress < recipeTime) {
            setFlags(true, false);
            return;
        }
        if (complete(recipe)) {
            progress = 0;
            recheck = true;
            setFlags(true, false);
        } else {
            setFlags(false, true);
        }
    }

    private void setFlags(boolean running, boolean stalled) {
        if (this.running == running && this.stalled == stalled)
            return;
        this.running = running;
        this.stalled = stalled;
        markDirty();
    }

    /** Runs the recipe once if every output fits. */
    private boolean complete(FermentingRecipe recipe) {
        if (!recipe.canRun(inputInv, inputs)) {
            recheck = true;
            return false;
        }
        List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
        FluidTank fluidTest = copy(fluidOut);
        FluidTank gasTest = copy(gasOut);
        for (FluidStack result : recipe.getFluidResults()) {
            FluidTank target = isGas(result) ? gasTest : fluidTest;
            if (target.fill(result, IFluidHandler.FluidAction.EXECUTE) < result.getAmount())
                return false;
        }
        if (!ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        recipe.consume(inputInv, inputs);
        for (FluidStack result : recipe.getFluidResults())
            (isGas(result) ? gasOut : fluidOut).fill(result, IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        markDirty();
        return true;
    }

    private static boolean isGas(FluidStack stack) {
        return stack.getFluidType().isLighterThanAir();
    }

    private static FluidTank copy(FluidTank tank) {
        FluidTank copy = new FluidTank(tank.getCapacity());
        copy.setFluid(tank.getFluid().copy());
        return copy;
    }

    /** Bubbles rise from the lid while it ferments. */
    private void clientTick() {
        if (!running || level.getGameTime() % 4 != 0)
            return;
        level.addParticle(ParticleTypes.BUBBLE_POP, worldPosition.getX() + 0.3 + level.random.nextDouble() * 0.4,
            worldPosition.getY() + 1.05, worldPosition.getZ() + 0.3 + level.random.nextDouble() * 0.4, 0, 0.02, 0);
    }

    // ---- Block entity plumbing ------------------------------------------------------------------------------------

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
        compound.putBoolean("Stalled", stalled);
        compound.putBoolean("Running", running);
        compound.put("InputA", inputs[0].writeToNBT(registries, new CompoundTag()));
        compound.put("InputB", inputs[1].writeToNBT(registries, new CompoundTag()));
        compound.put("FluidOut", fluidOut.writeToNBT(registries, new CompoundTag()));
        compound.put("GasOut", gasOut.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
        compound.put("OutputItems", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        recipeTime = compound.getInt("RecipeTime");
        stalled = compound.getBoolean("Stalled");
        running = compound.getBoolean("Running");
        inputs[0].readFromNBT(registries, compound.getCompound("InputA"));
        inputs[1].readFromNBT(registries, compound.getCompound("InputB"));
        fluidOut.readFromNBT(registries, compound.getCompound("FluidOut"));
        gasOut.readFromNBT(registries, compound.getCompound("GasOut"));
        readInv(inputInv, compound.getCompound("InputItems"), registries);
        readInv(outputInv, compound.getCompound("OutputItems"), registries);
        recheck = true;
        super.read(compound, registries, clientPacket);
    }

    private static void readInv(ItemStackHandler inv, CompoundTag tag, HolderLookup.Provider registries) {
        ItemStackHandler saved = new ItemStackHandler();
        saved.deserializeNBT(registries, tag);
        for (int slot = 0; slot < inv.getSlots(); slot++)
            inv.setStackInSlot(slot, slot < saved.getSlots() ? saved.getStackInSlot(slot) : ItemStack.EMPTY);
    }

    // ---- Goggles --------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        compressionTier.addGoggleLine(tooltip);
        ChatFormatting colour = switch (state()) {
            case RUNNING -> ChatFormatting.GOLD;
            case STALLED -> ChatFormatting.RED;
            case IDLE -> ChatFormatting.GREEN;
        };
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fermentation_vat.state",
            Component.translatable("createevenmorerecipes.fermentation_vat.state." + state().name().toLowerCase())
                .withStyle(colour))).withStyle(ChatFormatting.GRAY));
        if (state() == State.RUNNING)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fermentation_vat.progress",
                progressPercent())).withStyle(ChatFormatting.GREEN));
        if (stalled)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fermentation_vat.stalled"))
                .withStyle(ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    // ---- Capabilities ---------------------------------------------------------------------------------------------

    /** Four tanks: [0] and [1] inputs (fill), [2] fluid output and [3] gas output (drain). */
    private class VatFluids implements IFluidHandler {

        private FluidTank tank(int index) {
            return switch (index) {
                case 0 -> inputs[0];
                case 1 -> inputs[1];
                case 2 -> fluidOut;
                default -> gasOut;
            };
        }

        @Override
        public int getTanks() {
            return 4;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank(tank).getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank(tank).getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank < 2 && isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (!isRecipeFluid(resource))
                return 0;
            for (FluidTank tank : inputs)
                if (!tank.isEmpty() && FluidStack.isSameFluidSameComponents(tank.getFluid(), resource))
                    return tank.fill(resource, action);
            for (FluidTank tank : inputs)
                if (tank.isEmpty())
                    return tank.fill(resource, action);
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty())
                return FluidStack.EMPTY;
            for (FluidTank tank : new FluidTank[] {fluidOut, gasOut}) {
                FluidStack drained = tank.drain(resource, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            for (FluidTank tank : new FluidTank[] {fluidOut, gasOut}) {
                FluidStack drained = tank.drain(maxDrain, action);
                if (!drained.isEmpty())
                    return drained;
            }
            return FluidStack.EMPTY;
        }
    }

    /** Slots 0-3 take recipe items (insert only), slots 4-12 give the products (extract only). */
    private class VatItems implements IItemHandler {

        @Override
        public int getSlots() {
            return INPUT_SLOTS + OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot < INPUT_SLOTS ? inputInv.getStackInSlot(slot) : outputInv.getStackInSlot(slot - INPUT_SLOTS);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot >= INPUT_SLOTS || !acceptsItem(stack))
                return stack;
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot < INPUT_SLOTS ? ItemStack.EMPTY : outputInv.extractItem(slot - INPUT_SLOTS, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot < INPUT_SLOTS ? inputInv.getSlotLimit(slot) : outputInv.getSlotLimit(slot - INPUT_SLOTS);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot < INPUT_SLOTS && acceptsItem(stack);
        }
    }
}
