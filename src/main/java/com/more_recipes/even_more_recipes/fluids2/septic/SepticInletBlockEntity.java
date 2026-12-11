package com.more_recipes.even_more_recipes.fluids2.septic;

import java.util.List;

import com.more_recipes.even_more_recipes.fluids2.Fluids2;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The Septic Inlet: a 4000 mB Sewage tank (drain only) fed by waste items ({@code #createevenmorerecipes:septic_waste}:
 * Rotten Flesh, Spider Eyes, Poisonous Potatoes, Rich Compost) that each become {@value #MB_PER_ITEM} mB at once, while
 * there is room. Insert only through the item side (hoppers, funnels, belts, a click).
 */
public class SepticInletBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int CAPACITY = 4000;
    public static final int MB_PER_ITEM = 250;

    private final FluidTank tank = new FluidTank(CAPACITY, stack -> stack.getFluid().isSame(Fluids2.SEWAGE.source().get())) {
        @Override
        protected void onContentsChanged() {
            dirty = true;
            setChanged();
        }
    };
    private final IFluidHandler drainOnly = new DrainOnly();
    private final IItemHandler waste = new WasteIn();
    private boolean dirty;

    public SepticInletBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        behaviours.add(new DirectBeltInputBehaviour(this));
    }

    public IFluidHandler fluidHandler() {
        return drainOnly;
    }

    public IItemHandler itemHandler() {
        return waste;
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide && dirty && level.getGameTime() % 5 == 0) {
            dirty = false;
            sendData();
        }
    }

    @Override
    public void invalidate() {
        super.invalidate();
        invalidateCapabilities();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tank", tank.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tank.readFromNBT(registries, tag.getCompound("Tank"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        containedFluidTooltip(tooltip, isPlayerSneaking, drainOnly);
        return true;
    }

    /** One tank, drain only. */
    private final class DrainOnly implements IFluidHandler {
        @Override
        public int getTanks() {
            return 1;
        }

        @Override
        public FluidStack getFluidInTank(int t) {
            return tank.getFluid();
        }

        @Override
        public int getTankCapacity(int t) {
            return CAPACITY;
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

    /** One virtual slot that eats waste items while the tank has room for them. */
    private final class WasteIn implements IItemHandler {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return ItemStack.EMPTY;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !stack.is(Septic.WASTE))
                return stack;
            int use = Math.min(stack.getCount(), tank.getSpace() / MB_PER_ITEM);
            if (use <= 0)
                return stack;
            if (!simulate)
                tank.fill(new FluidStack(Fluids2.SEWAGE.source().get(), use * MB_PER_ITEM), IFluidHandler.FluidAction.EXECUTE);
            return use >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - use);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 64;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.is(Septic.WASTE);
        }
    }
}
