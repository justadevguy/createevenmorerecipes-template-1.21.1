package com.more_recipes.even_more_recipes.logistics2.fluid;

import com.more_recipes.even_more_recipes.supply.FluidStock;
import java.util.Comparator;
import java.util.List;

import com.more_recipes.even_more_recipes.supply.FluidPacking;
import com.simibubi.create.content.logistics.packager.PackagingRequest;

import com.simibubi.create.content.logistics.packager.PackagerItemHandler;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Fluid Packager: a packager on a tank that offers the tank's fluid to its network as filled Canisters.
 * <ul>
 * <li>It keeps up to {@link #BUFFER_SLOTS} empty canisters (from funnels, hoppers, a click, or the empties of packages
 * it receives). Its target inventory ({@link FilledView}) shows each of them filled to the brim with the tank's fluid,
 * as many as the tank can fill at once (smaller canisters fill gaps a bigger one leaves). Taking one drains the tank
 * and uses up the empty.</li>
 * <li>So with a Stock Link, Stock Tickers and gauges see "Steel Canister (Lava)" and can order it; with a redstone pulse
 * and a sign it packs and sends them like a Packager.</li>
 * <li>Packages of canisters it receives are emptied into the tank and the empties kept: a two-way fluid depot.</li>
 * </ul>
 */
public class FluidPackagerBlockEntity extends CanisterPackagerBlockEntity {

    private FilledView view;
    private BufferedHandler handler;

    public FluidPackagerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static void registerFluidPackagerCapabilities(RegisterCapabilitiesEvent event,
                                                         BlockEntityType<FluidPackagerBlockEntity> type) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, type, (be, side) -> be.handler());
    }

    private BufferedHandler handler() {
        if (handler == null)
            handler = new BufferedHandler(this);
        return handler;
    }

    /**
     * A fluid order (from a Fluid Stock Link) is packed by {@link FluidPacking}; canisters as Create packs them. An order
     * can ask for both when a Stock Link sits here too: Create's code gets the canister requests alone, because it does
     * not look at the link index and would leave that link's last package unmarked, so the order never completes.
     */
    @Override
    public void attemptToSend(List<PackagingRequest> queuedRequests) {
        if (queuedRequests == null || queuedRequests.stream().noneMatch(r -> FluidStock.is(r.item()))) {
            super.attemptToSend(queuedRequests);
            return;
        }
        queuedRequests.sort(Comparator.comparing(r -> FluidStock.is(r.item())));
        int canisters = (int) queuedRequests.stream().filter(r -> !FluidStock.is(r.item())).count();
        if (canisters == 0)
            FluidPacking.send(this, queuedRequests);
        else
            super.attemptToSend(queuedRequests.subList(0, canisters));
    }

    @Override
    protected IItemHandler canisterView() {
        if (view == null)
            view = new FilledView(this);
        return view;
    }

    /** Filled canisters the tank could give out right now. */
    public int readyCanisters() {
        IItemHandler shown = canisterView();
        int count = 0;
        for (int slot = 0; slot < shown.getSlots(); slot++)
            if (!shown.getStackInSlot(slot).isEmpty())
                count++;
        return count;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(Component.translatable("block.createevenmorerecipes.fluid_packager")));
        addTankLines(tooltip);
        if (tank() != null)
            tooltip.add(line("ready", value(readyCanisters())));
        if (signBasedAddress != null && !signBasedAddress.isBlank())
            tooltip.add(line("sends", value(signBasedAddress)));
        if (emptiesInBuffer() == 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fluid_packager.no_empties")
                .withStyle(ChatFormatting.GOLD)));
        return true;
    }

    /**
     * The buffer seen through the tank: slot i shows its empty filled with the tank's fluid if the tank holds enough
     * for it and every filled slot before it, else nothing. Recomputed once per tick or buffer change.
     */
    static final class FilledView implements CanisterView {

        private final FluidPackagerBlockEntity owner;
        private ItemStack[] shown = new ItemStack[0];
        private long shownTick = Long.MIN_VALUE;
        private int shownVersion = -1;

        FilledView(FluidPackagerBlockEntity owner) {
            this.owner = owner;
        }

        @Override
        public CanisterPackagerBlockEntity owner() {
            return owner;
        }

        private ItemStack[] shown() {
            long tick = owner.level == null ? 0 : owner.level.getGameTime();
            if (tick == shownTick && owner.bufferVersion == shownVersion)
                return shown;
            ItemStackHandler buffer = owner.buffer();
            ItemStack[] next = new ItemStack[buffer.getSlots()];
            IFluidHandler tank = owner.tank();
            FluidStack available = tank == null ? FluidStack.EMPTY : tank.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
            long left = available.getAmount();
            for (int slot = 0; slot < next.length; slot++) {
                ItemStack empty = buffer.getStackInSlot(slot);
                int capacity = CanisterStock.capacity(empty);
                if (empty.isEmpty() || available.isEmpty() || capacity <= 0 || capacity > left) {
                    next[slot] = ItemStack.EMPTY;
                    continue;
                }
                next[slot] = CanisterStock.filled(empty, available);
                left -= capacity;
            }
            shown = next;
            shownTick = tick;
            shownVersion = owner.bufferVersion;
            return shown;
        }

        @Override
        public int getSlots() {
            return owner.buffer().getSlots();
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            ItemStack[] all = shown();
            return slot < 0 || slot >= all.length ? ItemStack.EMPTY : all[slot];
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack full = getStackInSlot(slot);
            if (amount <= 0 || full.isEmpty())
                return ItemStack.EMPTY;
            if (simulate)
                return full.copy();
            IFluidHandler tank = owner.tank();
            FluidStack wanted = com.more_recipes.even_more_recipes.canister.CanisterItem.contents(full);
            if (tank == null || tank.drain(wanted, FluidAction.SIMULATE).getAmount() < wanted.getAmount())
                return ItemStack.EMPTY;
            tank.drain(wanted, FluidAction.EXECUTE);
            owner.buffer().setStackInSlot(slot, ItemStack.EMPTY);
            return full.copy();
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    }

    /**
     * The block's item handler: slot 0 is Create's packager slot (packages in, finished packages out), the rest take
     * empty canisters into the buffer (never give them back). It stays a {@link PackagerItemHandler}, which Create's
     * Frogport checks for when it pulls packages from the block below it.
     */
    static final class BufferedHandler extends PackagerItemHandler {

        private final FluidPackagerBlockEntity owner;

        BufferedHandler(FluidPackagerBlockEntity owner) {
            super(owner);
            this.owner = owner;
        }

        @Override
        public int getSlots() {
            return 1 + BUFFER_SLOTS;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return slot == 0 ? super.getStackInSlot(0) : owner.buffer().getStackInSlot(slot - 1);
        }

        @Override
        public void setStackInSlot(int slot, ItemStack stack) {
            if (slot == 0)
                super.setStackInSlot(0, stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot == 0)
                return super.insertItem(0, stack, simulate);
            if (!CanisterStock.isEmptyCanister(stack))
                return stack;
            return owner.buffer().insertItem(slot - 1, CanisterStock.emptied(stack), simulate).isEmpty()
                ? stack.copyWithCount(stack.getCount() - 1) : stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return slot == 0 ? super.extractItem(0, amount, simulate) : ItemStack.EMPTY;
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == 0 ? super.isItemValid(0, stack) : CanisterStock.isEmptyCanister(stack);
        }
    }
}
