package com.more_recipes.even_more_recipes.fluids.glass;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.industry.exchanger.HeatDemander;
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
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Glass Tank Furnace: a heated, non-kinetic furnace with 4 input slots and one 8000 mB drain-only tank that melts
 * sand and cullet into Molten Glass ({@code glass_melting} recipes). Same heat rules as the Steel Crucible: the heat of
 * the block below is read on lazy ticks and neighbour changes; a recipe whose heat is missing never progresses and
 * consumes nothing, and a Heat Exchanger or Thermal Store below sees its demand ({@link HeatDemander}). Progress is 1
 * per tick. When a run completes its inputs are used only if the whole result fits in the tank, otherwise the furnace
 * stalls with full progress. The block glows ({@link GlassTankFurnaceBlock#LIT}) while it makes progress.
 */
public class GlassTankFurnaceBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 8000;
    public static final int INPUT_SLOTS = 4;

    public final ItemStackHandler inputInv;
    public final FluidTank tank;
    private final IFluidHandler fluidHandler = new DrainOnly();
    private final IItemHandler itemHandler = new FurnaceItems();
    /** Client: the fill of the tank, smoothed. */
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
    private @Nullable GlassMeltingRecipe lastRecipe;

    public GlassTankFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(10);
        inputInv = new ItemStackHandler(INPUT_SLOTS) {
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
        tank = new FluidTank(TANK_CAPACITY) {
            @Override
            protected void onContentsChanged() {
                dirty = true;
                setChanged();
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

    public AutoclaveHeat heat() {
        return heat;
    }

    public boolean isRunning() {
        return running;
    }

    public enum State { IDLE, RUNNING, STALLED, NEEDS_HEAT }

    public State state() {
        if (stalled)
            return State.STALLED;
        if (!active)
            return State.IDLE;
        return needsHeat ? State.NEEDS_HEAT : State.RUNNING;
    }

    public int progressPercent() {
        return !active || recipeTime <= 0 ? 0 : Math.min(100, (int) (progress * 100 / recipeTime));
    }

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    /** What a Heat Exchanger or Thermal Store below should provide: the active recipe's heat (nothing while stalled or idle). */
    @Override
    public HeatCondition heatDemand() {
        return lastRecipe == null || stalled ? HeatCondition.NONE : lastRecipe.heat();
    }

    // ---- Processing -------------------------------------------------------------------------------------------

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
        dirty = true;
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            fluidLevel.tickChaser();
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

        GlassMeltingRecipe recipe = findRecipe();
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
        if (progress < time)
            progress = Math.min(time, progress + 1);
        if (progress < time) {
            setRunning(true);
            return;
        }
        FluidStack result = recipe.result();
        if (tank.fill(result, IFluidHandler.FluidAction.SIMULATE) == result.getAmount()) {
            recipe.consume(inputInv);
            tank.fill(result.copy(), IFluidHandler.FluidAction.EXECUTE);
            progress = 0;
            setStalled(false);
            setRunning(true);
            dirty = true;
        } else {
            setStalled(true);
            setRunning(false);
        }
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
        BlockState state = getBlockState();
        if (state.getBlock() instanceof GlassTankFurnaceBlock && state.getValue(GlassTankFurnaceBlock.LIT) != value)
            level.setBlock(worldPosition, state.setValue(GlassTankFurnaceBlock.LIT, value), 3);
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

    private void setRecipe(@Nullable GlassMeltingRecipe recipe) {
        if (recipe == lastRecipe)
            return;
        lastRecipe = recipe;
        progress = 0;
        recipeTime = recipe == null ? 0 : recipe.time();
        active = recipe != null;
        dirty = true;
        setChanged();
    }

    /** The recipe the slots satisfy, preferring one whose heat is met (so a Heated recipe runs while a Superheated one waits). */
    private @Nullable GlassMeltingRecipe findRecipe() {
        if (inputItemsEmpty()) {
            setRecipe(null);
            return null;
        }
        if (lastRecipe != null && lastRecipe.matches(inputInv) && (!recheck || lastRecipe.heatSatisfied(heat)))
            return lastRecipe;
        if (lastRecipe == null && !recheck)
            return null;
        recheck = false;
        GlassMeltingRecipe found = null;
        for (RecipeHolder<GlassMeltingRecipe> holder : recipes()) {
            GlassMeltingRecipe candidate = holder.value();
            if (!candidate.matches(inputInv))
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
    private static List<RecipeHolder<GlassMeltingRecipe>> cachedRecipes = List.of();

    private List<RecipeHolder<GlassMeltingRecipe>> recipes() {
        RecipeManager manager = level.getRecipeManager();
        if (manager != cachedManager) {
            cachedRecipes = manager.getAllRecipesFor(GlassTankFurnaces.MELTING.<SingleRecipeInput, GlassMeltingRecipe>getType());
            cachedManager = manager;
        }
        return cachedRecipes;
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<GlassMeltingRecipe> holder : recipes())
            if (holder.value().usesItem(stack))
                return true;
        return false;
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
        compound.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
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
        tank.readFromNBT(registries, compound.getCompound("Tank"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        recheck = true;
        heatScanRequested = true;
        super.read(compound, registries, clientPacket);
        if (clientPacket) {
            float target = tank.getFluidAmount() / (float) tank.getCapacity();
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
        tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.state",
            Component.translatable("createevenmorerecipes.crucible.state." + state().name().toLowerCase())
                .withStyle(stateColour())), ChatFormatting.GRAY));
        tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.heat",
            Component.translatable("createevenmorerecipes.crucible.heat." + heat.key())), ChatFormatting.GRAY));
        if (active && needsHeat)
            tooltip.add(line(Component.translatable("createevenmorerecipes.crucible.needs_heat"), ChatFormatting.RED));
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

    /** Pipes only take Molten Glass out: nothing fills the tank. */
    private class DrainOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getCapacity();
        }

        @Override
        public boolean isFluidValid(int t, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return tank.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return tank.drain(maxDrain, action);
        }
    }

    /** The four input slots: insert only items some recipe uses; a leftover no recipe uses may be taken back out. */
    private class FurnaceItems implements IItemHandler {
        @Override
        public int getSlots() {
            return inputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return inputInv.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return isRecipeItem(inputInv.getStackInSlot(slot)) ? ItemStack.EMPTY : inputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return inputInv.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return inputInv.isItemValid(slot, stack);
        }
    }
}
