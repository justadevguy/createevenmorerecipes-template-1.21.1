package com.more_recipes.even_more_recipes.gasworks.stove;

import com.more_recipes.even_more_recipes.fluids.ExpansionFluid;
import com.more_recipes.even_more_recipes.fluids.ExpansionFluids;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** 1000 mB of Propane, Butane or LPG; 1 mB per tick while cooking, at three times campfire speed. */
public class CampStoveBlockEntity extends BlockEntity {

    private final FluidTank tank = new FluidTank(1000, CampStoveBlockEntity::isFuel) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private ItemStack food = ItemStack.EMPTY;
    private int progress;

    public CampStoveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private static boolean isFuel(FluidStack stack) {
        for (ExpansionFluid f : new ExpansionFluid[] { ExpansionFluids.PROPANE, ExpansionFluids.BUTANE, ExpansionFluids.LPG })
            if (stack.getFluid() == f.source().get())
                return true;
        return false;
    }

    public FluidTank tank() {
        return tank;
    }

    public ItemStack food() {
        return food;
    }

    private int cookTime(ItemStack stack) {
        return level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, new SingleRecipeInput(stack), level)
            .map(r -> Math.max(1, r.value().getCookingTime() / 3)).orElse(0);
    }

    boolean startCooking(ItemStack held, boolean keep) {
        if (!food.isEmpty() || held.isEmpty() || tank.isEmpty() || cookTime(held) == 0)
            return false;
        if (!level.isClientSide) {
            food = keep ? held.copyWithCount(1) : held.split(1);
            progress = 0;
            setChanged();
        }
        return true;
    }

    void tickServer() {
        if (food.isEmpty() || tank.isEmpty())
            return;
        tank.drain(1, IFluidHandler.FluidAction.EXECUTE);
        if (++progress < cookTime(food))
            return;
        var input = new SingleRecipeInput(food);
        level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, input, level).ifPresent(r ->
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY() + 0.5, worldPosition.getZ(),
                r.value().assemble(input, level.registryAccess())));
        food = ItemStack.EMPTY;
        progress = 0;
        setChanged();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
        tag.put("Food", food.saveOptional(registries));
        tag.putInt("Progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
        food = ItemStack.parseOptional(registries, tag.getCompound("Food"));
        progress = tag.getInt("Progress");
    }
}
