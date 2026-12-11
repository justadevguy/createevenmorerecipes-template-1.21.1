package com.more_recipes.even_more_recipes.homestead.kitchen;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;

public class TripodKettleBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    private final ItemStackHandler inputInv = new ItemStackHandler(4) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final ItemStackHandler outputInv = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private final FluidTank inputTank = new FluidTank(2000) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final IItemHandler combinedInv = new CombinedInvWrapper(inputInv, outputInv);
    private int progress = 0;

    public TripodKettleBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler() {
        return combinedInv;
    }

    public IFluidHandler fluidHandler() {
        return inputTank;
    }

    public ItemStack insertInput(ItemStack stack) {
        for (int i = 0; i < inputInv.getSlots(); i++) {
            stack = inputInv.insertItem(i, stack, false);
            if (stack.isEmpty()) break;
        }
        return stack;
    }

    public ItemStack extractAnyOutput() {
        for (int i = 0; i < outputInv.getSlots(); i++) {
            ItemStack s = outputInv.extractItem(i, 64, false);
            if (!s.isEmpty()) return s;
        }
        return ItemStack.EMPTY;
    }

    public ItemStack extractAnyInput() {
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.extractItem(i, 64, false);
            if (!s.isEmpty()) return s;
        }
        return ItemStack.EMPTY;
    }

    public void dropAll(Level level, BlockPos pos) {
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.getStackInSlot(i);
            if (!s.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
        }
        for (int i = 0; i < outputInv.getSlots(); i++) {
            ItemStack s = outputInv.getStackInSlot(i);
            if (!s.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
        }
    }

    private int heatSpeed() {
        if (level == null) return 0;
        BlockState below = level.getBlockState(worldPosition.below());
        if (below.getBlock() instanceof CampfireBlock && below.getValue(CampfireBlock.LIT)) {
            return 1;
        }
        HeatLevel heat = BlazeBurnerBlock.getHeatLevelOf(below);
        if (heat == HeatLevel.SEETHING) return 3;
        if (heat.isAtLeast(HeatLevel.KINDLED)) return 2;
        return 0;
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        int speed = heatSpeed();
        if (speed <= 0) {
            progress = 0;
            return;
        }
        KettleCookingRecipe recipe = findMatchingRecipe();
        if (recipe == null) {
            progress = 0;
            return;
        }
        int total = Math.max(20, recipe.getProcessingDuration());
        progress += speed;
        if (progress >= total) {
            if (completeRecipe(recipe)) {
                progress = 0;
            } else {
                progress = total;
            }
        }
    }

    @Nullable
    private KettleCookingRecipe findMatchingRecipe() {
        if (level == null) return null;
        for (RecipeHolder<?> holder : level.getRecipeManager().getAllRecipesFor(HomesteadKitchen.KETTLE_COOKING.getType())) {
            if (holder.value() instanceof KettleCookingRecipe r && matches(r)) {
                return r;
            }
        }
        return null;
    }

    private boolean matches(KettleCookingRecipe recipe) {
        if (!recipe.getFluidIngredients().isEmpty()) {
            var fi = recipe.getFluidIngredients().get(0);
            if (!fi.test(inputTank.getFluid())) return false;
        }
        List<ItemStack> avail = new ArrayList<>();
        for (int i = 0; i < inputInv.getSlots(); i++) {
            ItemStack s = inputInv.getStackInSlot(i);
            if (!s.isEmpty()) avail.add(s.copy());
        }
        for (Ingredient ing : recipe.getIngredients()) {
            boolean found = false;
            for (ItemStack s : avail) {
                if (!s.isEmpty() && ing.test(s)) {
                    s.shrink(1);
                    found = true;
                    break;
                }
            }
            if (!found) return false;
        }
        return true;
    }

    private boolean completeRecipe(KettleCookingRecipe recipe) {
        List<ItemStack> results = recipe.rollResults(level.random);
        for (ItemStack out : results) {
            ItemStack rem = out.copy();
            for (int i = 0; i < outputInv.getSlots(); i++) {
                rem = outputInv.insertItem(i, rem, true);
                if (rem.isEmpty()) break;
            }
            if (!rem.isEmpty()) return false;
        }
        // Consume inputs
        if (!recipe.getFluidIngredients().isEmpty()) {
            var fi = recipe.getFluidIngredients().get(0);
            inputTank.drain(fi.amount(), IFluidHandler.FluidAction.EXECUTE);
        }
        for (Ingredient ing : recipe.getIngredients()) {
            for (int i = 0; i < inputInv.getSlots(); i++) {
                ItemStack s = inputInv.getStackInSlot(i);
                if (!s.isEmpty() && ing.test(s)) {
                    inputInv.extractItem(i, 1, false);
                    break;
                }
            }
        }
        for (ItemStack out : results) {
            ItemStack rem = out.copy();
            for (int i = 0; i < outputInv.getSlots(); i++) {
                rem = outputInv.insertItem(i, rem, false);
                if (rem.isEmpty()) break;
            }
        }
        setChanged();
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Inputs", inputInv.serializeNBT(registries));
        tag.put("Outputs", outputInv.serializeNBT(registries));
        tag.put("Tank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Inputs")) inputInv.deserializeNBT(registries, tag.getCompound("Inputs"));
        if (tag.contains("Outputs")) outputInv.deserializeNBT(registries, tag.getCompound("Outputs"));
        if (tag.contains("Tank")) inputTank.readFromNBT(registries, tag.getCompound("Tank"));
        progress = tag.getInt("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        FluidStack fluid = inputTank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.literal("    ").append(fluid.getHoverName()).append(": " + fluid.getAmount() + " mB")
                .withStyle(ChatFormatting.AQUA));
        }
        if (heatSpeed() == 0) {
            tooltip.add(Component.literal("    ")
                .append(Component.translatable("createevenmorerecipes.homestead.kettle.needs_heat"))
                .withStyle(ChatFormatting.RED));
        }
        return true;
    }
}
