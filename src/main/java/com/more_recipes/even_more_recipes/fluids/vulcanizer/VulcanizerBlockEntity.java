package com.more_recipes.even_more_recipes.fluids.vulcanizer;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine;
import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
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
 * The Vulcanizer (Fluid Expansion B8): a heated, non-kinetic pressure vessel that cures items (and optionally a
 * fluid) into items (recipe type {@code createevenmorerecipes:vulcanizing}). Modelled on the Steel Crucible.
 * <p>
 * <b>Heat.</b> The block below is read on lazy ticks and neighbour changes ({@link AutoclaveHeat}); a recipe runs
 * only if the heat meets its {@code heat_requirement}. The Vulcanizer is a {@link HeatDemander}, so a Heat Exchanger
 * below it burns fuel for it. Without heat it never progresses and consumes nothing.
 * <p>
 * Parts: a 2000 mB input tank (fill only, only fluids some recipe takes), 2 input slots (only items some recipe
 * uses) and 9 output slots (extract only). A run completes after {@code processing_time} ticks and only if every
 * result fits (else it stalls at full progress and consumes nothing).
 * <p>
 * The {@code compressed} flag is for the F10 tier: {@value CompressedMachine#SPEED_MULTIPLIER}x faster, 8x tank.
 */
public class VulcanizerBlockEntity extends SmartBlockEntity implements CompressedMachine, IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 2000;
    public static final int COMPRESSED_FACTOR = 8;
    public static final int INPUT_SLOTS = 2;
    public static final int OUTPUT_SLOTS = 9;

    /** What the machine is doing, for goggles. */
    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    private final boolean compressed;
    public final ItemStackHandler inputInv;
    public final FluidTank input;
    public final ItemStackHandler outputInv;
    private final IFluidHandler fluidHandler = new VulcanizerFluids();
    private final IItemHandler itemHandler = new VulcanizerItems();
    /** Client: the fill of the pool, smoothed. */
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
    private boolean recheck = true;
    private @Nullable VulcanizingRecipe lastRecipe;

    public VulcanizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        setLazyTickRate(10);
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return isRecipeItem(stack);
            }

            @Override
            protected void onContentsChanged(int slot) {
                recheck = true;
                markDirty();
            }
        };
        input = new FluidTank(TANK_CAPACITY * (compressed ? COMPRESSED_FACTOR : 1)) {
            @Override
            protected void onContentsChanged() {
                recheck = true;
                markDirty();
            }
        };
        outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
            @Override
            protected void onContentsChanged(int slot) {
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

    public AutoclaveHeat heat() {
        return heat;
    }

    public boolean isRunning() {
        return running;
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
        AutoclaveHeat found = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        if (found.equals(heat))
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

        VulcanizingRecipe recipe = findRecipe();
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
            progress = Math.min(time, progress + (compressed ? SPEED_MULTIPLIER : 1));
        if (progress < time) {
            setFlags(false, false, true);
            return;
        }
        if (complete(recipe)) {
            progress = 0;
            setFlags(false, false, true);
        } else
            // Output is full: keep the progress and try again every tick.
            setFlags(false, true, false);
    }

    /** Steam puffs off the vessel's top while it works. */
    private void clientTick() {
        fluidLevel.tickChaser();
        if (!running || level.getGameTime() % 6 != 0)
            return;
        level.addParticle(ParticleTypes.CLOUD, worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4,
            worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4, 0, 0.03, 0);
    }

    private void setFlags(boolean needsHeat, boolean stalled, boolean running) {
        if (this.needsHeat == needsHeat && this.stalled == stalled && this.running == running)
            return;
        this.needsHeat = needsHeat;
        this.stalled = stalled;
        this.running = running;
        markDirty();
    }

    private boolean inputItemsEmpty() {
        for (int slot = 0; slot < inputInv.getSlots(); slot++)
            if (!inputInv.getStackInSlot(slot).isEmpty())
                return false;
        return true;
    }

    private void setRecipe(@Nullable VulcanizingRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        markDirty();
    }

    /** The recipe the slots and tank satisfy, preferring one whose heat is met. */
    private @Nullable VulcanizingRecipe findRecipe() {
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
        VulcanizingRecipe found = null;
        for (RecipeHolder<VulcanizingRecipe> holder : recipes()) {
            VulcanizingRecipe candidate = holder.value();
            if (!candidate.matches(inputInv, fluid))
                continue;
            // The most specific recipe whose heat is met wins (Oil Works: Latex + Sulfur + Carbon Black beats Latex + Sulfur).
            boolean heated = candidate.heatSatisfied(heat);
            boolean foundHeated = found != null && found.heatSatisfied(heat);
            if (found == null || (heated && !foundHeated)
                || (heated == foundHeated && candidate.getIngredients().size() > found.getIngredients().size()))
                found = candidate;
        }
        setRecipe(found);
        return found;
    }

    private static @Nullable RecipeManager cachedManager;
    private static List<RecipeHolder<VulcanizingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<VulcanizingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(Vulcanizers.VULCANIZING.<SingleRecipeInput, VulcanizingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    /** True if some recipe takes this fluid (of any amount). */
    private boolean isRecipeFluid(FluidStack fluid) {
        if (level == null || fluid.isEmpty())
            return false;
        for (RecipeHolder<VulcanizingRecipe> holder : recipes())
            if (holder.value().hasFluidInput() && holder.value().fluidInput().ingredient().test(fluid))
                return true;
        return false;
    }

    /** True if some recipe has an ingredient that takes this item. */
    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<VulcanizingRecipe> holder : recipes())
            if (holder.value().usesItem(stack))
                return true;
        return false;
    }

    /** Runs the recipe once if the inputs are there and every result fits. */
    private boolean complete(VulcanizingRecipe recipe) {
        if (!recipe.matches(inputInv, input.getFluid()))
            return false;
        List<ItemStack> items = new ArrayList<>(recipe.rollResults(level.random));
        if (!ProcessingOutputs.itemsFit(outputInv, items))
            return false;
        recipe.consume(inputInv);
        if (recipe.hasFluidInput())
            input.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
        for (ItemStack stack : items)
            ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
        markDirty();
        return true;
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
        compound.putInt("HeatLevel", heat.level().ordinal());
        compound.putBoolean("HeatUltra", heat.ultra());
        compound.put("Input", input.writeToNBT(registries, new CompoundTag()));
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
        HeatLevel[] levels = HeatLevel.values();
        heat = new AutoclaveHeat(levels[Math.max(0, Math.min(levels.length - 1, compound.getInt("HeatLevel")))],
            compound.getBoolean("HeatUltra"));
        input.readFromNBT(registries, compound.getCompound("Input"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        heatScanRequested = true;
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

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(line(Component.translatable("createevenmorerecipes.vulcanizer.state",
            Component.translatable("createevenmorerecipes.vulcanizer.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.vulcanizer.heat",
            Component.translatable("createevenmorerecipes.vulcanizer.heat." + heat.key())), ChatFormatting.GRAY));
        if (state() == State.RUNNING)
            tooltip.add(line(Component.translatable("createevenmorerecipes.vulcanizer.progress", progressPercent()),
                ChatFormatting.GREEN));
        if (active && needsHeat)
            tooltip.add(line(Component.translatable("createevenmorerecipes.vulcanizer.needs_heat"), ChatFormatting.RED));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (stalled)
            tooltip.add(line(Component.translatable("createevenmorerecipes.vulcanizer.stalled"), ChatFormatting.RED));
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

    // ---- Capabilities -------------------------------------------------------------------------------------------

    /** One tank: fill only, and only fluids some recipe takes (a stuck fluid no recipe takes can be drained). */
    private class VulcanizerFluids implements IFluidHandler {

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!input.isEmpty())
                return FluidStack.isSameFluidSameComponents(input.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        private boolean inputStuck() {
            return !input.isEmpty() && !isRecipeFluid(input.getFluid());
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return input.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return input.getCapacity();
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return accepts(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? input.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return inputStuck() ? input.drain(resource, action) : FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return inputStuck() ? input.drain(maxDrain, action) : FluidStack.EMPTY;
        }
    }

    /** Slots [0, 2) are the input slots (only items some recipe uses), the rest the output buffer (extract only). */
    private class VulcanizerItems implements IItemHandler {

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
