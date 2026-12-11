package com.more_recipes.even_more_recipes.ironworks.cupola;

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
 * The Cupola Furnace: a heated, non-kinetic furnace with 4 input slots and one 8000 mB drain-only tank
 * that melts Cast Iron Offcuts/scrap into Molten Cast Iron ({@code cupola_melting} recipes).
 */
public class CupolaFurnaceBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, HeatDemander {

    public static final int TANK_CAPACITY = 8000;
    public static final int INPUT_SLOTS = 4;

    public final ItemStackHandler inputInv;
    public final FluidTank tank;
    private final IFluidHandler fluidHandler = new DrainOnly();
    private final IItemHandler itemHandler = new FurnaceItems();

    private float progress;
    private int recipeTime;
    private boolean active;
    private boolean stalled;
    private boolean running;
    private boolean needsHeat;
    private int boostTicks;
    private AutoclaveHeat heat = AutoclaveHeat.NONE;
    private boolean dirty;
    private boolean heatScanRequested = true;
    private boolean recheck = true;
    private @Nullable CupolaMeltingRecipe lastRecipe;

    public CupolaFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    public void requestHeatScan() {
        heatScanRequested = true;
    }

    public void boostAir(int ticks) {
        boostTicks = Math.max(boostTicks, ticks);
    }

    @Override
    public HeatCondition heatDemand() {
        if (!active || lastRecipe == null)
            return HeatCondition.NONE;
        return lastRecipe.heat();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (heatScanRequested) {
            heatScanRequested = false;
            heat = AutoclaveHeat.of(level.getBlockState(worldPosition.below()));
        }
        if (boostTicks > 0)
            boostTicks--;

        if (recheck) {
            recheck = false;
            lastRecipe = findRecipe();
            if (lastRecipe == null) {
                active = false;
                progress = 0;
                recipeTime = 0;
                stalled = false;
                needsHeat = false;
            } else {
                active = true;
                recipeTime = lastRecipe.time();
            }
            dirty = true;
        }

        boolean wasRunning = running;
        running = false;
        if (active && lastRecipe != null) {
            if (!lastRecipe.heatSatisfied(heat)) {
                needsHeat = true;
                stalled = false;
            } else {
                needsHeat = false;
                if (progress < recipeTime) {
                    progress += boostTicks > 0 ? 1.5f : 1f;
                    running = true;
                    stalled = false;
                    dirty = true;
                }
                if (progress >= recipeTime) {
                    FluidStack result = lastRecipe.result();
                    if (tank.fill(result.copy(), IFluidHandler.FluidAction.SIMULATE) == result.getAmount()) {
                        tank.fill(result.copy(), IFluidHandler.FluidAction.EXECUTE);
                        lastRecipe.consume(inputInv);
                        progress = 0;
                        stalled = false;
                        recheck = true;
                        dirty = true;
                    } else {
                        stalled = true;
                    }
                }
            }
        }

        if (wasRunning != running) {
            BlockState state = getBlockState();
            if (state.hasProperty(CupolaFurnaceBlock.LIT) && state.getValue(CupolaFurnaceBlock.LIT) != running)
                level.setBlock(worldPosition, state.setValue(CupolaFurnaceBlock.LIT, running), 3);
        }

        if (dirty) {
            dirty = false;
            sendData();
        }
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level != null && !level.isClientSide)
            heatScanRequested = true;
    }

    private @Nullable CupolaMeltingRecipe findRecipe() {
        if (level == null)
            return null;
        RecipeManager manager = level.getRecipeManager();
        for (RecipeHolder<CupolaMeltingRecipe> holder : manager.getAllRecipesFor(Cupolas.CUPOLA_MELTING.<SingleRecipeInput, CupolaMeltingRecipe>getType())) {
            if (holder.value().matches(inputInv))
                return holder.value();
        }
        return null;
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (level == null)
            return true;
        RecipeManager manager = level.getRecipeManager();
        for (RecipeHolder<CupolaMeltingRecipe> holder : manager.getAllRecipesFor(Cupolas.CUPOLA_MELTING.<SingleRecipeInput, CupolaMeltingRecipe>getType())) {
            if (holder.value().usesItem(stack))
                return true;
        }
        return false;
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level != null)
            ItemHelper.dropContents(level, worldPosition, inputInv);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Input", inputInv.serializeNBT(registries));
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.putFloat("Progress", progress);
        tag.putInt("RecipeTime", recipeTime);
        tag.putBoolean("Active", active);
        tag.putBoolean("Stalled", stalled);
        tag.putBoolean("Running", running);
        tag.putBoolean("NeedsHeat", needsHeat);
        tag.putInt("BoostTicks", boostTicks);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        inputInv.deserializeNBT(registries, tag.getCompound("Input"));
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        progress = tag.getFloat("Progress");
        recipeTime = tag.getInt("RecipeTime");
        active = tag.getBoolean("Active");
        stalled = tag.getBoolean("Stalled");
        running = tag.getBoolean("Running");
        needsHeat = tag.getBoolean("NeedsHeat");
        boostTicks = tag.getInt("BoostTicks");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        if (needsHeat && lastRecipe != null) {
            tooltip.add(Component.literal("  ")
                .append(Component.translatable("createevenmorerecipes.tooltip.cupola_furnace.needs_heat",
                    lastRecipe.heat() == HeatCondition.SUPERHEATED ? "Superheated" : "Heated")
                    .withStyle(ChatFormatting.RED)));
        } else if (stalled) {
            tooltip.add(Component.literal("  ")
                .append(Component.translatable("createevenmorerecipes.tooltip.cupola_furnace.stalled")
                    .withStyle(ChatFormatting.GOLD)));
        }
        return true;
    }

    private final class DrainOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return tank.getTanks();
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluidInTank(t);
        }

        @Override
        public int getTankCapacity(int t) {
            return tank.getTankCapacity(t);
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

    private final class FurnaceItems implements IItemHandler {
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
            return ItemStack.EMPTY;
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
