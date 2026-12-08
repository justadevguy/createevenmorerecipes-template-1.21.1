package com.more_recipes.even_more_recipes.redstone.amalgamator;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.redstone.RedstoneSynthesis;
import com.more_recipes.even_more_recipes.redstone.recipe.AmalgamatingRecipe;
import com.more_recipes.even_more_recipes.workshop.machine.MachineLayout;
import com.more_recipes.even_more_recipes.workshop.machine.WorkshopMachineBlockEntity;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Amalgamator (R3): a steel vat with a stirrer on a vertical shaft entering from the top. Runs
 * {@code createevenmorerecipes:amalgamating} recipes: up to 4 item ingredients (counts) and one fluid out of the
 * 2000 mB tank, 1 to 2 item results into 4 output slots. Progress per tick is |RPM| / {@value #REFERENCE} x the
 * Lubrication speed factor, so a recipe's {@code processing_time} is its length at {@value #REFERENCE} RPM. A finished
 * cycle waits (Stalled) while the results do not fit; the recipe is only searched again when an input changes (both
 * from the Workshop machine base). Sizes and speed come from the constructor so later tiers (R11) reuse the class.
 * <p>
 * <b>Capabilities</b>: items go in from the four sides and out from below (never the top); fluids go in from the four
 * sides and below. Comparator: output fill.
 */
public class AmalgamatorBlockEntity extends WorkshopMachineBlockEntity<AmalgamatingRecipe> {

    /** Stress per RPM. */
    public static final double STRESS_IMPACT = 8;
    /** RPM at which {@code processing_time} is the length in ticks. */
    public static final int REFERENCE = 32;
    /** 4 input slots, 4 output slots, a 2000 mB input tank, any speed above 0. */
    public static final MachineLayout LAYOUT = new MachineLayout(4, 4, 2000, 0, 0, 1, 0);
    /** Progress factor over the base's |RPM| / 16: 16 / 32. */
    public static final float SPEED_FACTOR = (float) WorkshopMachineBlockEntity.REFERENCE_RPM / REFERENCE;

    private final float speedFactor;
    private int lastSignal;

    public AmalgamatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout, float speedFactor) {
        this(type, pos, state, layout, speedFactor, false);
    }

    /** R11c: {@code compressed} marks the Compressed tier (goggles batch line); {@code speedFactor} already holds its x2. */
    public AmalgamatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, MachineLayout layout, float speedFactor,
                                  boolean compressed) {
        super(type, pos, state, compressed, layout);
        this.speedFactor = speedFactor;
    }

    @Override
    protected IRecipeTypeInfo recipeTypeInfo() {
        return RedstoneSynthesis.AMALGAMATING;
    }

    @Override
    protected float speedMultiplier() {
        return speedFactor;
    }

    // ---- Sides --------------------------------------------------------------------------------------------------

    /** The item handler seen from {@code side}: inputs from the sides, outputs from below, none on top. */
    public @Nullable IItemHandler itemHandler(@Nullable Direction side) {
        if (side == Direction.UP)
            return null;
        if (side == Direction.DOWN)
            return new Part(true);
        return new Part(false);
    }

    @Override
    public @Nullable net.neoforged.neoforge.fluids.capability.IFluidHandler fluidHandler(@Nullable Direction side) {
        return side == Direction.UP ? null : super.fluidHandler(side == Direction.DOWN ? Direction.NORTH : side);
    }

    /** Input slots only (insert) or output slots only (extract) of the machine's combined handler. */
    private class Part implements IItemHandler {
        private final boolean output;

        Part(boolean output) {
            this.output = output;
        }

        private int offset() {
            return output ? inputInv.getSlots() : 0;
        }

        @Override
        public int getSlots() {
            return output ? outputInv.getSlots() : inputInv.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return itemHandler().getStackInSlot(slot + offset());
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return output ? stack : itemHandler().insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return output ? itemHandler().extractItem(slot + offset(), amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return itemHandler().getSlotLimit(slot + offset());
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return !output && itemHandler().isItemValid(slot, stack);
        }
    }

    // ---- Comparator, goggles ------------------------------------------------------------------------------------

    /** Tells comparators when the output fill changes (checked on every save, only four slots). */
    @Override
    protected void markDirty() {
        super.markDirty();
        if (level == null || level.isClientSide)
            return;
        int signal = ItemHelper.calcRedstoneFromInventory(outputInv);
        if (signal != lastSignal) {
            lastSignal = signal;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    protected Component statusText(State state) {
        return switch (state) {
            case RUNNING -> Component.translatable("createevenmorerecipes.amalgamator.status.running", progressPercent())
                .withStyle(ChatFormatting.GREEN);
            case NO_POWER -> Component.translatable("createevenmorerecipes.amalgamator.status.no_power")
                .withStyle(ChatFormatting.GOLD);
            default -> super.statusText(state);
        };
    }
}
