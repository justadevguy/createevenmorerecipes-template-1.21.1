package com.more_recipes.even_more_recipes.workshop.coke_oven;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.workshop.bellows.BellowsTarget;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * The block entity of a Coke Oven Valve. It has no state of its own: it looks for a formed controller of its tier
 * whose cube contains it (within reach, cached, searched again at most once a second) and forwards the item handler,
 * the fluid handler and the Bellows to it. With no controller the handlers are empty and refuse everything.
 */
public class CokeOvenValveBlockEntity extends BlockEntity implements BellowsTarget {

    private static final int SEARCH_INTERVAL = 20;

    private final boolean compressed;
    private @Nullable BlockPos controllerPos;
    private long lastSearch = Long.MIN_VALUE / 2;
    private final IItemHandler items = new ValveItems();
    private final IFluidHandler fluids = new ValveFluids();

    public CokeOvenValveBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, boolean compressed) {
        super(type, pos, state);
        this.compressed = compressed;
    }

    public IItemHandler itemHandler() {
        return items;
    }

    public IFluidHandler fluidHandler() {
        return fluids;
    }

    /** The formed controller this valve belongs to, or null. */
    public @Nullable CokeOvenBlockEntity controller() {
        if (level == null)
            return null;
        if (controllerPos != null) {
            CokeOvenBlockEntity cached = controllerAt(controllerPos);
            if (cached != null)
                return cached;
            controllerPos = null;
        }
        long time = level.getGameTime();
        if (time - lastSearch < SEARCH_INTERVAL)
            return null;
        lastSearch = time;
        int reach = CokeOvenStructure.reach(compressed);
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-reach, -reach, -reach), worldPosition.offset(reach, reach, reach))) {
            CokeOvenBlockEntity found = controllerAt(p);
            if (found != null) {
                controllerPos = p.immutable();
                return found;
            }
        }
        return null;
    }

    private @Nullable CokeOvenBlockEntity controllerAt(BlockPos pos) {
        if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof CokeOvenBlockEntity oven))
            return null;
        if (oven.compressed != compressed || !oven.isFormed())
            return null;
        return CokeOvenStructure.roleOf(pos, oven.front(), compressed, worldPosition) == CokeOvenStructure.Role.SHELL ? oven : null;
    }

    @Override
    public void onBellows(float strength) {
        CokeOvenBlockEntity oven = controller();
        if (oven != null)
            oven.onBellows(strength);
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        invalidateCapabilities();
    }

    private class ValveItems implements IItemHandler {

        private @Nullable IItemHandler target() {
            CokeOvenBlockEntity oven = controller();
            return oven == null ? null : oven.itemHandler();
        }

        @Override
        public int getSlots() {
            IItemHandler target = target();
            return target == null ? 0 : target.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            IItemHandler target = target();
            return target == null ? ItemStack.EMPTY : target.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            IItemHandler target = target();
            return target == null ? stack : target.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            IItemHandler target = target();
            return target == null ? ItemStack.EMPTY : target.extractItem(slot, amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            IItemHandler target = target();
            return target == null ? 0 : target.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            IItemHandler target = target();
            return target != null && target.isItemValid(slot, stack);
        }
    }

    private class ValveFluids implements IFluidHandler {

        private @Nullable IFluidHandler target() {
            CokeOvenBlockEntity oven = controller();
            return oven == null ? null : oven.fluidHandler();
        }

        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            IFluidHandler target = target();
            return target == null ? FluidStack.EMPTY : target.getFluidInTank(tank);
        }

        @Override
        public int getTankCapacity(int tank) {
            IFluidHandler target = target();
            return target == null ? 0 : target.getTankCapacity(tank);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            IFluidHandler target = target();
            return target != null && target.isFluidValid(tank, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            IFluidHandler target = target();
            return target == null ? 0 : target.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            IFluidHandler target = target();
            return target == null ? FluidStack.EMPTY : target.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            IFluidHandler target = target();
            return target == null ? FluidStack.EMPTY : target.drain(maxDrain, action);
        }
    }
}
