package com.more_recipes.even_more_recipes.indlog.bulk;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.fluids.cylinder.GasCylinderItem;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * A rack of fluid-carrying items (Canister Rack: canisters and Tank Containers, Cylinder Rack: Gas Cylinders). Pipes
 * and tanks see ONE fluid handler with one tank per slot: in loading mode it only fills the items, in unloading mode
 * it only drains them (the block's {@link RackBlock#UNLOADING} state, flipped by a wrench). Automation (hoppers,
 * Packagers, Mechanical Arms) inserts any matching item, but takes out only the ones that are done: full while
 * loading, empty while unloading.
 */
public class RackBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public enum Kind {
        CANISTERS(6, "canister_rack"), CYLINDERS(8, "cylinder_rack");

        public final int slots;
        public final String id;

        Kind(int slots, String id) {
            this.slots = slots;
            this.id = id;
        }

        public boolean accepts(ItemStack stack) {
            return switch (this) {
                case CANISTERS -> stack.getItem() instanceof CanisterItem;
                case CYLINDERS -> stack.getItem() instanceof GasCylinderItem;
            };
        }
    }

    private static final int SYNC_INTERVAL = 5;

    private final Kind kind;
    private final ItemStackHandler items;
    private boolean dirty;

    private final IFluidHandler fluids = new RackFluids();
    private final IItemHandler automation = new RackItems();

    public RackBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, Kind kind) {
        super(type, pos, state);
        this.kind = kind;
        this.items = new ItemStackHandler(kind.slots) {
            @Override
            public boolean isItemValid(int slot, ItemStack stack) {
                return kind.accepts(stack);
            }

            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            protected void onContentsChanged(int slot) {
                changed();
            }
        };
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    public Kind kind() {
        return kind;
    }

    public ItemStackHandler items() {
        return items;
    }

    public IFluidHandler fluids() {
        return fluids;
    }

    public IItemHandler automation() {
        return automation;
    }

    public boolean unloading() {
        return getBlockState().getValue(RackBlock.UNLOADING);
    }

    private void changed() {
        dirty = true;
        setChanged();
    }

    @Nullable
    private IFluidHandlerItem fluidOf(int slot) {
        ItemStack stack = items.getStackInSlot(slot);
        return stack.isEmpty() ? null : stack.getCapability(Capabilities.FluidHandler.ITEM);
    }

    /** Done = full while loading, empty while unloading. Items without a fluid handler are always free to leave. */
    private boolean ready(ItemStack stack) {
        IFluidHandlerItem handler = stack.getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null)
            return true;
        FluidStack fluid = handler.getFluidInTank(0);
        return unloading() ? fluid.isEmpty() : fluid.getAmount() >= handler.getTankCapacity(0);
    }

    /** 0-15: the fluid held by every rack item compared with their total capacity. */
    public int comparator() {
        long amount = 0, capacity = 0;
        for (int i = 0; i < items.getSlots(); i++) {
            IFluidHandlerItem handler = fluidOf(i);
            if (handler == null)
                continue;
            amount += handler.getFluidInTank(0).getAmount();
            capacity += handler.getTankCapacity(0);
        }
        if (capacity == 0 || amount == 0)
            return 0;
        return 1 + (int) (14 * amount / capacity);
    }

    public int stored() {
        int n = 0;
        for (int i = 0; i < items.getSlots(); i++)
            if (!items.getStackInSlot(i).isEmpty())
                n++;
        return n;
    }

    private class RackFluids implements IFluidHandler {
        @Override
        public int getTanks() {
            return kind.slots;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            IFluidHandlerItem handler = fluidOf(tank);
            return handler == null ? FluidStack.EMPTY : handler.getFluidInTank(0);
        }

        @Override
        public int getTankCapacity(int tank) {
            IFluidHandlerItem handler = fluidOf(tank);
            return handler == null ? 0 : handler.getTankCapacity(0);
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            IFluidHandlerItem handler = fluidOf(tank);
            return handler != null && !unloading() && handler.isFluidValid(0, stack);
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (unloading() || resource.isEmpty())
                return 0;
            int total = 0;
            FluidStack rest = resource.copy();
            for (int i = 0; i < kind.slots && !rest.isEmpty(); i++) {
                IFluidHandlerItem handler = fluidOf(i);
                if (handler == null)
                    continue;
                int filled = handler.fill(rest, action);
                total += filled;
                rest.shrink(filled);
            }
            if (total > 0 && action.execute())
                changed();
            return total;
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (!unloading() || resource.isEmpty())
                return FluidStack.EMPTY;
            int total = 0;
            for (int i = 0; i < kind.slots && total < resource.getAmount(); i++) {
                IFluidHandlerItem handler = fluidOf(i);
                if (handler == null)
                    continue;
                FluidStack inside = handler.getFluidInTank(0);
                if (inside.isEmpty() || !FluidStack.isSameFluidSameComponents(inside, resource))
                    continue;
                total += handler.drain(resource.copyWithAmount(resource.getAmount() - total), action).getAmount();
            }
            if (total > 0 && action.execute())
                changed();
            return total == 0 ? FluidStack.EMPTY : resource.copyWithAmount(total);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            if (!unloading() || maxDrain <= 0)
                return FluidStack.EMPTY;
            for (int i = 0; i < kind.slots; i++) {
                FluidStack inside = getFluidInTank(i);
                if (!inside.isEmpty())
                    return drain(inside.copyWithAmount(maxDrain), action);
            }
            return FluidStack.EMPTY;
        }
    }

    private class RackItems implements IItemHandler {
        @Override
        public int getSlots() {
            return items.getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return items.getStackInSlot(slot);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return items.insertItem(slot, stack, simulate);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return ready(items.getStackInSlot(slot)) ? items.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return items.isItemValid(slot, stack);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (dirty && level != null && !level.isClientSide && level.getGameTime() % SYNC_INTERVAL == 0) {
            dirty = false;
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
            sendData();
        }
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level == null)
            return;
        for (int i = 0; i < items.getSlots(); i++)
            Containers.dropItemStack(level, worldPosition.getX() + 0.5, worldPosition.getY() + 0.5, worldPosition.getZ() + 0.5,
                items.getStackInSlot(i));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Items", items.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        items.deserializeNBT(registries, tag.getCompound("Items"));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.rack.mode." + (unloading() ? "unloading" : "loading"))).withStyle(ChatFormatting.GOLD));
        for (int i = 0; i < kind.slots; i++) {
            ItemStack stack = items.getStackInSlot(i);
            if (stack.isEmpty())
                continue;
            IFluidHandlerItem handler = fluidOf(i);
            FluidStack fluid = handler == null ? FluidStack.EMPTY : handler.getFluidInTank(0);
            Component line = fluid.isEmpty()
                ? Component.translatable("createevenmorerecipes.rack.slot_empty", stack.getHoverName())
                : Component.translatable("createevenmorerecipes.rack.slot", stack.getHoverName(), fluid.getHoverName(),
                    String.format("%,d", fluid.getAmount()), String.format("%,d", handler.getTankCapacity(0)));
            tooltip.add(Component.literal("    ").append(line).withStyle(ChatFormatting.GRAY));
        }
        return true;
    }
}
