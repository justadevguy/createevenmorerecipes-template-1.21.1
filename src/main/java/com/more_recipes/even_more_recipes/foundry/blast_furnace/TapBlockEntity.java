package com.more_recipes.even_more_recipes.foundry.blast_furnace;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.foundry.FoundryAdvancements;
import com.more_recipes.even_more_recipes.foundry.FoundryFluids;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Tap: the only place a Blast Furnace's molten tank drains (pipes on it pull the fluid out) and a second place its
 * output slots can be emptied (funnels, hoppers, arms). Both handlers forward to the formed controller and are
 * drain-only / extract-only; outside a formed furnace they are empty.
 */
public class TapBlockEntity extends BlastFurnacePartBlockEntity implements IHaveGoggleInformation {

    private final IItemHandler items = new TapItems();
    private final IFluidHandler fluids = new TapFluids();

    public TapBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IItemHandler itemHandler() {
        return items;
    }

    public IFluidHandler fluidHandler() {
        return fluids;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        String key = "createevenmorerecipes.foundry.blast_furnace.";
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        BlastFurnaceBlockEntity furnace = controller();
        if (furnace == null) {
            tooltip.add(Component.literal("    ").append(Component.translatable(key + "part_unformed")).withStyle(ChatFormatting.RED));
            return true;
        }
        tooltip.add(Component.literal("    ").append(Component.translatable(key + "temperature", furnace.temperature(),
            Component.translatable(furnace.band().langKey()))).withStyle(ChatFormatting.AQUA));
        containedFluidTooltip(tooltip, isPlayerSneaking, fluids);
        return true;
    }

    private class TapItems implements IItemHandler {

        private @Nullable BlastFurnaceBlockEntity furnace() {
            return controller();
        }

        @Override
        public int getSlots() {
            BlastFurnaceBlockEntity furnace = furnace();
            return furnace == null ? 0 : BlastFurnaceBlockEntity.OUTPUT_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            BlastFurnaceBlockEntity furnace = furnace();
            return furnace == null || slot < 0 || slot >= BlastFurnaceBlockEntity.OUTPUT_SLOTS ? ItemStack.EMPTY
                : furnace.outputInv.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            BlastFurnaceBlockEntity furnace = furnace();
            return furnace == null || slot < 0 || slot >= BlastFurnaceBlockEntity.OUTPUT_SLOTS ? ItemStack.EMPTY
                : furnace.outputInv.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    private class TapFluids implements IFluidHandler {

        private @Nullable IFluidHandler target() {
            BlastFurnaceBlockEntity furnace = controller();
            return furnace == null ? null : furnace.tankView();
        }

        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            IFluidHandler target = target();
            return target == null ? FluidStack.EMPTY : target.getFluidInTank(0);
        }

        @Override
        public int getTankCapacity(int tank) {
            IFluidHandler target = target();
            return target == null ? 0 : target.getTankCapacity(0);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return false;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            return 0;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            IFluidHandler target = target();
            return tapped(target == null ? FluidStack.EMPTY : target.drain(resource, action), action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            IFluidHandler target = target();
            return tapped(target == null ? FluidStack.EMPTY : target.drain(maxDrain, action), action);
        }

        /** Fires the "tap molten Cast Iron" advancement trigger for a real drain of molten Cast Iron. */
        private FluidStack tapped(FluidStack drained, FluidAction action) {
            if (action.execute() && !drained.isEmpty() && level != null
                && drained.getFluid() == FoundryFluids.MOLTEN_CAST_IRON.source().get())
                FoundryAdvancements.TAP_MOLTEN.get().triggerNear(level, worldPosition);
            return drained;
        }
    }
}
