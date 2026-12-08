package com.more_recipes.even_more_recipes.fluids.bottler;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.content.fluids.spout.FillingBySpout;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * The Bottling Machine: fills up to 4 items per batch from its 4000 mB tank with Create's own Spout logic
 * ({@link FillingBySpout}: every {@code filling} recipe, glass bottles, buckets, canisters, any fluid container). It is
 * the Workshop base with one built-in recipe whose matching, consuming and result are the Spout's. 4 input slots,
 * 4 output slots, a fill-only tank (only drains if its fluid is stuck), 20 ticks per batch at 64 RPM (linear),
 * 8 SU per RPM. A batch fills as many items as the tank's fluid covers (the fill amounts depend on the item).
 */
public class BottlerBlockEntity extends WorkshopMachineBlockEntity<BottlingRecipe> {

    public static final double STRESS_IMPACT = 8;
    public static final int BATCH = 4;
    /** 20 ticks at 64 RPM = 80 ticks at the 16 RPM reference. */
    public static final int BASE_TIME = 80;
    public static final MachineLayout LAYOUT = MachineLayout.items(BATCH, BATCH).withInputTank(4000).withMaxRuns(BATCH);

    private static @Nullable RecipeHolder<BottlingRecipe> holder;

    public BottlerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, false, LAYOUT);
    }

    private static RecipeHolder<BottlingRecipe> holder() {
        if (holder == null)
            holder = new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "bottling/filling"),
                new StandardProcessingRecipe.Builder<>(BottlingRecipe::new,
                    ResourceLocation.fromNamespaceAndPath("createevenmorerecipes", "bottling/filling")).build());
        return holder;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return Bottlers.BOTTLING;
    }

    @Override
    protected List<RecipeHolder<BottlingRecipe>> recipes() {
        return List.of(holder());
    }

    /** Input slot of the first item the tank's fluid can fill (and has enough of), or -1. */
    private int fillSlot() {
        if (level == null || inputTank == null || inputTank.isEmpty())
            return -1;
        FluidStack fluid = inputTank.getFluid();
        for (int slot = 0; slot < inputInv.getSlots(); slot++) {
            ItemStack stack = inputInv.getStackInSlot(slot);
            if (stack.isEmpty())
                continue;
            ItemStack one = stack.copyWithCount(1);
            if (!FillingBySpout.canItemBeFilled(level, one))
                continue;
            int required = FillingBySpout.getRequiredAmountForItem(level, one, fluid);
            if (required > 0 && required <= fluid.getAmount())
                return slot;
        }
        return -1;
    }

    @Override
    protected boolean matches(BottlingRecipe recipe) {
        return fillSlot() >= 0;
    }

    @Override
    protected List<ItemStack> rollItemResults(BottlingRecipe recipe) {
        int slot = fillSlot();
        if (slot < 0)
            return List.of();
        ItemStack one = inputInv.getStackInSlot(slot).copyWithCount(1);
        FluidStack fluid = inputTank.getFluid().copy();
        int required = FillingBySpout.getRequiredAmountForItem(level, one, fluid);
        ItemStack filled = FillingBySpout.fillItem(level, required, one, fluid);
        return filled.isEmpty() ? List.of() : List.of(filled);
    }

    @Override
    protected List<ItemStack> remainders(BottlingRecipe recipe) {
        return List.of();
    }

    @Override
    protected List<ItemStack> consume(BottlingRecipe recipe) {
        int slot = fillSlot();
        if (slot >= 0) {
            int required = FillingBySpout.getRequiredAmountForItem(level, inputInv.getStackInSlot(slot).copyWithCount(1),
                inputTank.getFluid());
            inputInv.extractItem(slot, 1, false);
            inputTank.drain(required, IFluidHandler.FluidAction.EXECUTE);
        }
        return List.of();
    }

    @Override
    protected List<FluidStack> fluidResults(BottlingRecipe recipe) {
        return List.of();
    }

    @Override
    protected int processingTime(BottlingRecipe recipe) {
        return BASE_TIME;
    }

    @Override
    protected boolean canInsert(int slot, ItemStack stack) {
        return level != null && !stack.isEmpty() && FillingBySpout.canItemBeFilled(level, stack.copyWithCount(1));
    }

    /** Any fluid is taken (a fluid nothing can be filled with can be drained again). */
    @Override
    protected boolean acceptsFluid(FluidStack stack) {
        return !stack.isEmpty();
    }

    @Override
    protected void onRunsCompleted(BottlingRecipe recipe, int runs) {
        machineSound(SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 0.6f, 1f);
    }

    @Override
    protected void clientTick() {
        if (clientState() != State.RUNNING || level == null || level.random.nextInt(4) != 0)
            return;
        level.addParticle(ParticleTypes.FALLING_WATER, worldPosition.getX() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4,
            worldPosition.getY() + 0.8, worldPosition.getZ() + 0.5 + (level.random.nextDouble() - 0.5) * 0.4, 0, 0, 0);
    }
}
