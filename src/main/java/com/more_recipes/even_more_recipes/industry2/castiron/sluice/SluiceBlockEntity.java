package com.more_recipes.even_more_recipes.industry2.castiron.sluice;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.ore_processing.ProcessingOutputs;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Sluice: takes one item per run and the recipe's water (100 mB) from a {@value #CAPACITY} mB water-only tank,
 * and after {@code processing_time} ticks puts the results into a {@value #OUTPUT_SLOTS}-slot buffer (only if they all
 * fit), which it pushes into the container at its low end. No power.
 */
public class SluiceBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 1000;
    public static final int OUTPUT_SLOTS = 6;
    public static final int INPUT_LIMIT = 16;

    public final ItemStackHandler inputInv = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isRecipeItem(stack);
        }

        @Override
        public int getSlotLimit(int slot) {
            return INPUT_LIMIT;
        }

        @Override
        protected void onContentsChanged(int slot) {
            recheck = true;
            setChanged();
        }
    };
    public final ItemStackHandler outputInv = new ItemStackHandler(OUTPUT_SLOTS) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    public final FluidTank water = new FluidTank(CAPACITY, stack -> stack.getFluid().isSame(Fluids.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            if (level != null && !level.isClientSide)
                sendData();
        }
    };
    private final IFluidHandler fluidHandler = new WaterOnly();
    private final IItemHandler itemHandler = new SluiceItems();

    private float progress;
    private boolean running;
    private boolean recheck = true;
    private @Nullable SluiceRecipe lastRecipe;

    public SluiceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public IFluidHandler fluidHandler() {
        return fluidHandler;
    }

    public IItemHandler itemHandler() {
        return itemHandler;
    }

    /** True if some Sluice recipe takes this item. */
    public boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<SluiceRecipe> holder : Sluices.recipes(level))
            if (holder.value().usesItem(stack))
                return true;
        return false;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (level.getGameTime() % 8 == 0)
            push();
        SluiceRecipe recipe = findRecipe();
        boolean now = false;
        if (recipe != null && water.getFluidAmount() >= recipe.fluidInput().amount()) {
            progress++;
            now = true;
            if (progress >= recipe.time()) {
                List<ItemStack> items = recipe.rollResults(level.random);
                if (ProcessingOutputs.itemsFit(outputInv, items)) {
                    inputInv.extractItem(0, 1, false);
                    water.drain(recipe.fluidInput().amount(), IFluidHandler.FluidAction.EXECUTE);
                    for (ItemStack stack : items)
                        ItemHandlerHelper.insertItemStacked(outputInv, stack, false);
                    progress = 0;
                } else {
                    progress = recipe.time();
                    now = false;
                }
            }
        } else if (recipe == null) {
            progress = 0;
        }
        if (now != running) {
            running = now;
            notifyUpdate();
        }
    }

    private @Nullable SluiceRecipe findRecipe() {
        ItemStack stack = inputInv.getStackInSlot(0);
        if (stack.isEmpty()) {
            lastRecipe = null;
            return null;
        }
        if (lastRecipe != null && lastRecipe.usesItem(stack))
            return lastRecipe;
        if (!recheck)
            return null;
        recheck = false;
        for (RecipeHolder<SluiceRecipe> holder : Sluices.recipes(level)) {
            if (holder.value().usesItem(stack)) {
                lastRecipe = holder.value();
                progress = 0;
                return lastRecipe;
            }
        }
        lastRecipe = null;
        return null;
    }

    /** Slides the results into the container at the low end. */
    private void push() {
        Direction facing = getBlockState().getValue(SluiceBlock.FACING);
        IItemHandler target = level.getCapability(Capabilities.ItemHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
        if (target == null)
            return;
        for (int slot = 0; slot < outputInv.getSlots(); slot++) {
            ItemStack inSlot = outputInv.getStackInSlot(slot);
            if (inSlot.isEmpty())
                continue;
            ItemStack left = ItemHandlerHelper.insertItemStacked(target, inSlot.copy(), false);
            outputInv.setStackInSlot(slot, left);
        }
    }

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
        compound.putBoolean("Running", running);
        compound.put("Water", water.writeToNBT(registries, new CompoundTag()));
        compound.put("InputItems", inputInv.serializeNBT(registries));
        compound.put("Items", outputInv.serializeNBT(registries));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getFloat("Progress");
        running = compound.getBoolean("Running");
        water.readFromNBT(registries, compound.getCompound("Water"));
        inputInv.deserializeNBT(registries, compound.getCompound("InputItems"));
        outputInv.deserializeNBT(registries, compound.getCompound("Items"));
        recheck = true;
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component state = running ? Component.translatable("createevenmorerecipes.sluice.running").withStyle(ChatFormatting.GOLD)
            : water.getFluidAmount() <= 0 ? Component.translatable("createevenmorerecipes.sluice.dry").withStyle(ChatFormatting.RED)
            : Component.translatable("createevenmorerecipes.sluice.idle").withStyle(ChatFormatting.GREEN);
        tooltip.add(Component.literal("    ").append(state));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Water in only. */
    private class WaterOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return water.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return water.isFluidValid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return water.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return FluidStack.EMPTY;
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return FluidStack.EMPTY;
        }
    }

    /** Slot 0 takes recipe items; the rest are extract-only results. */
    private class SluiceItems implements IItemHandler {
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
            return slot == 0 ? inputInv.insertItem(0, stack, simulate) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? ItemStack.EMPTY : outputInv.extractItem(slot - 1, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == 0 ? INPUT_LIMIT : outputInv.getSlotLimit(slot - 1);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 && inputInv.isItemValid(0, stack);
        }
    }
}
