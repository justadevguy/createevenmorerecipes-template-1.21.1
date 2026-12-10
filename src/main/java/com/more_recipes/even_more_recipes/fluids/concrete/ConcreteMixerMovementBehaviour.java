package com.more_recipes.even_more_recipes.fluids.concrete;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Contraption {@link MovementBehaviour} for the Concrete Mixer: while the contraption moves, it pulls dry ingredients
 * (Cement / Slag Cement, sand, gravel) and Water from the contraption's own inventory/fluid storage and mixes them
 * into Liquid Concrete pushed into the contraption's shared fluid tanks (and its own output tank fallback), so mobile
 * paving contraptions can mix concrete on the move.
 */
public class ConcreteMixerMovementBehaviour implements MovementBehaviour {

    /** Mixes at 64 RPM-equivalent speed while moving (4 progress per tick = 50 ticks for a 200-tick batch). */
    public static final int PROGRESS_PER_TICK = 4;

    @Override
    public void tick(MovementContext context) {
        Level level = context.world;
        if (level == null || level.isClientSide || context.contraption == null
            || context.motion == null || context.motion.lengthSqr() == 0)
            return;

        CompoundTag data = context.blockEntityData;
        if (data == null)
            return;

        IItemHandler items = context.contraption.getStorage().getAllItems();
        IFluidHandler fluids = context.contraption.getStorage().getFluids();
        if (items == null || fluids == null)
            return;

        ConcreteMixingRecipe recipe = findRecipe(level, items, fluids);
        if (recipe == null) {
            data.putFloat("Progress", 0f);
            return;
        }

        float progress = data.getFloat("Progress") + PROGRESS_PER_TICK;
        int time = recipe.getProcessingDuration() > 0 ? recipe.getProcessingDuration() : 200;
        if (progress < time) {
            data.putFloat("Progress", progress);
            return;
        }

        if (executeMix(recipe, items, fluids, level.registryAccess(), data))
            data.putFloat("Progress", 0f);
        else
            data.putFloat("Progress", time);
    }

    private static @Nullable ConcreteMixingRecipe findRecipe(Level level, IItemHandler items, IFluidHandler fluids) {
        RecipeType<ConcreteMixingRecipe> type = ConcreteWorks.MIXING.getType();
        for (RecipeHolder<ConcreteMixingRecipe> holder : level.getRecipeManager().getAllRecipesFor(type)) {
            ConcreteMixingRecipe r = holder.value();
            if (matches(r, items, fluids))
                return r;
        }
        return null;
    }

    private static boolean matches(ConcreteMixingRecipe r, IItemHandler items, IFluidHandler fluids) {
        // Check fluids first (cheap)
        for (SizedFluidIngredient fi : r.getFluidIngredients()) {
            int need = fi.amount();
            int found = 0;
            for (int t = 0; t < fluids.getTanks() && found < need; t++) {
                FluidStack fs = fluids.getFluidInTank(t);
                if (!fs.isEmpty() && fi.test(fs)) {
                    FluidStack sim = fluids.drain(new FluidStack(fs.getFluid(), need - found), IFluidHandler.FluidAction.SIMULATE);
                    found += sim.getAmount();
                }
            }
            if (found < need)
                return false;
        }
        // Simulate item extraction across contraption inventory
        int[] used = new int[items.getSlots()];
        for (Ingredient ing : r.getIngredients()) {
            boolean ok = false;
            for (int s = 0; s < items.getSlots(); s++) {
                ItemStack stack = items.getStackInSlot(s);
                if (stack.getCount() - used[s] > 0 && ing.test(stack)) {
                    used[s]++;
                    ok = true;
                    break;
                }
            }
            if (!ok)
                return false;
        }
        return true;
    }

    private static boolean executeMix(ConcreteMixingRecipe r, IItemHandler items, IFluidHandler fluids,
                                      HolderLookup.Provider registries, CompoundTag data) {
        if (r.getFluidResults().isEmpty())
            return false;
        FluidStack out = r.getFluidResults().get(0).copy();

        // Ensure output fits either in contraption shared fluid storage or the mixer's own output tank
        int filledContraption = fluids.fill(out, IFluidHandler.FluidAction.SIMULATE);
        FluidTank localOut = new FluidTank(8000).readFromNBT(registries, data.getCompound("OutputTank0"));
        int filledLocal = filledContraption < out.getAmount()
            ? localOut.fill(out.copyWithAmount(out.getAmount() - filledContraption), IFluidHandler.FluidAction.SIMULATE)
            : 0;
        if (filledContraption + filledLocal < out.getAmount())
            return false;

        // Consume items
        List<Integer> consumedSlots = new ArrayList<>();
        for (Ingredient ing : r.getIngredients()) {
            boolean took = false;
            for (int s = 0; s < items.getSlots(); s++) {
                ItemStack stack = items.getStackInSlot(s);
                if (!stack.isEmpty() && ing.test(stack) && !items.extractItem(s, 1, true).isEmpty()) {
                    items.extractItem(s, 1, false);
                    consumedSlots.add(s);
                    took = true;
                    break;
                }
            }
            if (!took)
                return false;
        }
        // Consume fluids
        for (SizedFluidIngredient fi : r.getFluidIngredients()) {
            int left = fi.amount();
            for (int t = 0; t < fluids.getTanks() && left > 0; t++) {
                FluidStack fs = fluids.getFluidInTank(t);
                if (!fs.isEmpty() && fi.test(fs)) {
                    FluidStack drained = fluids.drain(new FluidStack(fs.getFluid(), left), IFluidHandler.FluidAction.EXECUTE);
                    left -= drained.getAmount();
                }
            }
        }
        // Push output
        int pushed = fluids.fill(out, IFluidHandler.FluidAction.EXECUTE);
        if (pushed < out.getAmount()) {
            localOut.fill(out.copyWithAmount(out.getAmount() - pushed), IFluidHandler.FluidAction.EXECUTE);
            data.put("OutputTank0", localOut.writeToNBT(registries, new CompoundTag()));
        }
        return true;
    }
}
