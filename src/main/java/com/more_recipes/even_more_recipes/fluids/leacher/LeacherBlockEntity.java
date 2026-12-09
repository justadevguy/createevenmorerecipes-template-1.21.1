package com.more_recipes.even_more_recipes.fluids.leacher;

import java.util.List;

import org.jetbrains.annotations.Nullable;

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
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Lye Leacher: passive. One input slot, a {@value #WATER_CAPACITY} mB fill-only tank and a
 * {@value #OUTPUT_CAPACITY} mB drain-only output tank. While a {@code leaching} recipe matches (the item in the slot
 * and enough of its fluid in the tank) it progresses 1 per tick; when done it consumes one item and the fluid and
 * adds the result to the output tank, or waits (stalled) if that does not fit.
 */
public class LeacherBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int WATER_CAPACITY = 1000;
    public static final int OUTPUT_CAPACITY = 2000;

    public final ItemStackHandler inputInv = new ItemStackHandler(1) {
        @Override
        protected void onContentsChanged(int slot) {
            markDirty();
        }
    };
    public final FluidTank water = new FluidTank(WATER_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    public final FluidTank output = new FluidTank(OUTPUT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            markDirty();
        }
    };
    private final IFluidHandler fluidHandler = new LeacherFluids();
    private final IItemHandler itemHandler = new LeacherItems();

    private int progress;
    private int recipeTime;
    private boolean running;
    private boolean stalled;
    private boolean dirty;

    public LeacherBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

    private void markDirty() {
        dirty = true;
        setChanged();
    }

    private List<RecipeHolder<LeachingRecipe>> recipes() {
        return level.getRecipeManager().getAllRecipesFor(Leachers.LEACHING.<SingleRecipeInput, LeachingRecipe>getType());
    }

    private boolean isRecipeItem(ItemStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<LeachingRecipe> holder : recipes())
            if (holder.value().getIngredients().get(0).test(stack))
                return true;
        return false;
    }

    private boolean isRecipeFluid(FluidStack stack) {
        if (level == null || stack.isEmpty())
            return false;
        for (RecipeHolder<LeachingRecipe> holder : recipes())
            if (holder.value().getFluidIngredients().get(0).ingredient().test(stack))
                return true;
        return false;
    }

    private @Nullable LeachingRecipe findRecipe() {
        ItemStack item = inputInv.getStackInSlot(0);
        if (item.isEmpty() || water.isEmpty())
            return null;
        for (RecipeHolder<LeachingRecipe> holder : recipes()) {
            LeachingRecipe recipe = holder.value();
            if (recipe.getIngredients().get(0).test(item) && recipe.getFluidIngredients().get(0).test(water.getFluid()))
                return recipe;
        }
        return null;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            if (running && level.random.nextInt(6) == 0)
                level.addParticle(ParticleTypes.FALLING_WATER, worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.1,
                    worldPosition.getY() + 0.05, worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.1, 0, 0, 0);
            return;
        }
        if (dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
        LeachingRecipe recipe = findRecipe();
        if (recipe == null) {
            setState(0, 0, false, false);
            return;
        }
        int time = Math.max(1, recipe.getProcessingDuration());
        if (progress < time) {
            progress++;
            setState(progress, time, true, false);
            if (progress < time)
                return;
        }
        FluidStack result = recipe.getFluidResults().get(0);
        if (output.fill(result, IFluidHandler.FluidAction.SIMULATE) < result.getAmount()) {
            setState(progress, time, false, true);
            return;
        }
        inputInv.extractItem(0, 1, false);
        water.drain(recipe.getFluidIngredients().get(0).amount(), IFluidHandler.FluidAction.EXECUTE);
        output.fill(result.copy(), IFluidHandler.FluidAction.EXECUTE);
        setState(0, 0, false, false);
    }

    private void setState(int progress, int time, boolean running, boolean stalled) {
        if (this.progress == progress && this.running == running && this.stalled == stalled && recipeTime == time)
            return;
        this.progress = progress;
        this.recipeTime = time;
        this.running = running;
        this.stalled = stalled;
        markDirty();
    }

    public int progressPercent() {
        return recipeTime <= 0 ? 0 : Math.min(100, progress * 100 / recipeTime);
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
    }

    @Override
    public void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putInt("Progress", progress);
        compound.putInt("RecipeTime", recipeTime);
        compound.putBoolean("Running", running);
        compound.putBoolean("Stalled", stalled);
        compound.put("Item", inputInv.serializeNBT(registries));
        compound.put("Water", water.writeToNBT(registries, new CompoundTag()));
        compound.put("Output", output.writeToNBT(registries, new CompoundTag()));
        super.write(compound, registries, clientPacket);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        progress = compound.getInt("Progress");
        recipeTime = compound.getInt("RecipeTime");
        running = compound.getBoolean("Running");
        stalled = compound.getBoolean("Stalled");
        inputInv.deserializeNBT(registries, compound.getCompound("Item"));
        water.readFromNBT(registries, compound.getCompound("Water"));
        output.readFromNBT(registries, compound.getCompound("Output"));
        super.read(compound, registries, clientPacket);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        Component status = stalled ? Component.translatable("createevenmorerecipes.leacher.status.stalled").withStyle(ChatFormatting.RED)
            : running ? Component.translatable("createevenmorerecipes.leacher.status.running", progressPercent()).withStyle(ChatFormatting.GOLD)
            : Component.translatable("createevenmorerecipes.leacher.status.idle").withStyle(ChatFormatting.GREEN);
        tooltip.add(Component.literal("    ").append(status));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluidHandler);
        return true;
    }

    /** Two tanks: [0] water (fill only), [1] output (drain only). */
    private class LeacherFluids implements IFluidHandler {

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? water.getFluid() : output.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? WATER_CAPACITY : OUTPUT_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 && accepts(stack);
        }

        private boolean accepts(FluidStack stack) {
            if (stack.isEmpty())
                return false;
            if (!water.isEmpty())
                return FluidStack.isSameFluidSameComponents(water.getFluid(), stack);
            return isRecipeFluid(stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return accepts(resource) ? water.fill(resource, action) : 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            return output.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return output.drain(maxDrain, action);
        }
    }

    /** The input slot: insert only what a recipe takes, no extraction. */
    private class LeacherItems implements IItemHandler {

        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return isRecipeItem(stack) ? inputInv.insertItem(slot, stack, simulate) : stack;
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
            return isRecipeItem(stack);
        }
    }
}
