package com.more_recipes.even_more_recipes.homestead.dairy;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Evaporates water into salt in daylight with sky access (checked every 20 ticks, zero world scans).
 */
public class SolarPanBlockEntity extends BlockEntity implements IHaveGoggleInformation {

    private final boolean compressed;
    private final com.more_recipes.even_more_recipes.compressed_kinetics.CompressionTier compressionTier;
    private final FluidTank inputTank;
    private final ItemStackHandler outputInv = new ItemStackHandler(2) {
        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int tickCounter = 0;
    private int progress = 0;

    public SolarPanBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
        this.compressionTier = com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachines.tierOf(compressed, state);
        this.inputTank = new FluidTank(compressionTier.tanks(compressed ? 16000 : 2000)) {
            @Override
            protected void onContentsChanged() {
                setChanged();
            }
        };
    }

    public FluidTank inputTank() {
        return inputTank;
    }

    public ItemStackHandler outputInv() {
        return outputInv;
    }

    public void dropOutputs(Level level, BlockPos pos) {
        for (int i = 0; i < outputInv.getSlots(); i++) {
            ItemStack s = outputInv.getStackInSlot(i);
            if (!s.isEmpty()) Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), s);
        }
    }

    public void serverTick() {
        if (level == null || level.isClientSide) return;
        if (tickCounter++ % 20 != 0) return;

        if (!level.isDay() || level.isRaining() || !level.canSeeSky(worldPosition.above())) {
            return;
        }
        SolarEvaporatingRecipe recipe = findRecipe();
        if (recipe == null) {
            progress = 0;
            return;
        }
        int total = Math.max(20, recipe.getProcessingDuration());
        progress += compressed ? Math.round(40 * compressionTier.speedFactor() / com.more_recipes.even_more_recipes.compressed_kinetics.CompressedMachine.SPEED_MULTIPLIER) : 20;
        if (progress >= total) {
            List<ItemStack> results = recipe.rollResults(level.random);
            for (ItemStack out : results) {
                if (!outputInv.insertItem(0, out.copy(), true).isEmpty()) {
                    progress = total;
                    return;
                }
            }
            if (!recipe.getFluidIngredients().isEmpty()) {
                inputTank.drain(recipe.getFluidIngredients().get(0).amount(), IFluidHandler.FluidAction.EXECUTE);
            }
            for (ItemStack out : results) {
                outputInv.insertItem(0, out.copy(), false);
            }
            progress = 0;
            setChanged();
        }
    }

    @Nullable
    private SolarEvaporatingRecipe findRecipe() {
        if (level == null) return null;
        for (RecipeHolder<?> holder : level.getRecipeManager().getAllRecipesFor(HomesteadDairy.SOLAR_EVAPORATING.getType())) {
            if (holder.value() instanceof SolarEvaporatingRecipe r && !r.getFluidIngredients().isEmpty()) {
                if (r.getFluidIngredients().get(0).test(inputTank.getFluid())) {
                    return r;
                }
            }
        }
        return null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", inputTank.writeToNBT(registries, new CompoundTag()));
        tag.put("Outputs", outputInv.serializeNBT(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("Tank")) inputTank.readFromNBT(registries, tag.getCompound("Tank"));
        if (tag.contains("Outputs")) outputInv.deserializeNBT(registries, tag.getCompound("Outputs"));
        progress = tag.getInt("Progress");
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        compressionTier.addGoggleLine(tooltip);
        FluidStack fluid = inputTank.getFluid();
        if (!fluid.isEmpty()) {
            tooltip.add(Component.literal("    ").append(fluid.getHoverName()).append(": " + fluid.getAmount() + " mB")
                .withStyle(ChatFormatting.AQUA));
        }
        return true;
    }
}
