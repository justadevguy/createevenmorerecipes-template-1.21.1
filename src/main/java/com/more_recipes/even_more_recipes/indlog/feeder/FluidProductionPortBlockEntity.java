package com.more_recipes.even_more_recipes.indlog.feeder;

import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.more_recipes.even_more_recipes.canister.CanisterItem;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterStock;
import com.more_recipes.even_more_recipes.network.port.OutputOnlyHandler;
import com.more_recipes.even_more_recipes.network.port.ProductionPortBlockEntity;
import com.more_recipes.even_more_recipes.network.port.ProductionRecipes;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlock;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.RequestPromise;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Fluid Production Port: a Production Port that also keeps the machine's <em>fluid</em> ingredients stocked. The
 * network carries fluids as filled Canisters (Logistics II, {@link CanisterStock}), so it orders the canisters the
 * recipe needs for {@code Batches} crafts (the machine's tank must have room), and when a package of them is
 * unpacked it pours them into the machine's tank and keeps the empties. The empties go back to the network on their
 * own, addressed by a sign next to the port whose text starts with {@code Empties} (for example {@code Empties:
 * Fluid Depot}); without such a sign they use the product's address.
 */
public class FluidProductionPortBlockEntity extends ProductionPortBlockEntity {

    public static final int EMPTY_SLOTS = 18;

    private final ItemStackHandler empties = new ItemStackHandler(EMPTY_SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return CanisterStock.isEmptyCanister(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private boolean sendingEmpties;
    private int emptiesTimer;

    public FluidProductionPortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // --- the machine's tank ---

    @Nullable
    private IFluidHandler tank() {
        if (level == null)
            return null;
        Direction facing = getBlockState().getOptionalValue(PackagerBlock.FACING).orElse(Direction.UP);
        BlockPos at = machinePos();
        IFluidHandler handler = level.getCapability(Capabilities.FluidHandler.BLOCK, at, facing);
        return handler != null ? handler : level.getCapability(Capabilities.FluidHandler.BLOCK, at, null);
    }

    private static int amountIn(IFluidHandler tank, SizedFluidIngredient need) {
        int total = 0;
        for (int i = 0; i < tank.getTanks(); i++) {
            FluidStack inside = tank.getFluidInTank(i);
            if (!inside.isEmpty() && need.ingredient().test(inside))
                total += inside.getAmount();
        }
        return total;
    }

    // --- ordering ---

    @Override
    protected Status computeRequest() {
        Status items = super.computeRequest();
        switch (items) {
            case NO_MACHINE, NO_PRODUCT, NO_RECIPE, NO_FROGPORT, PAUSED, OUTPUT_ONLY -> {
                return items;
            }
            default -> {
            }
        }
        Status fluids = computeFluidRequest();
        if (fluids == null)
            return items;
        if (items == Status.MISSING)
            return items;
        if (fluids == Status.MISSING || fluids == Status.REQUESTED)
            return fluids;
        return items;
    }

    /** STOCKED / REQUESTED / MISSING for the recipe's fluid ingredients, or null when it has none to look after. */
    @Nullable
    private Status computeFluidRequest() {
        ProductionRecipes.Candidate recipe = recipe();
        IFluidHandler tank = tank();
        String address = receiveAddress();
        if (recipe == null || recipe.fluidNeeds().isEmpty() || tank == null || address == null)
            return null;
        int wanted = batches();
        if (isDispatched())
            wanted = Math.min(wanted, dispatchDemand());
        if (wanted <= 0)
            return null;

        InventorySummary stock = com.more_recipes.even_more_recipes.supply.control.Reservations.unreserved(network,
            LogisticsManager.getSummaryOfNetwork(network, true));
        List<BigItemStack> order = new ArrayList<>();
        ItemStack gap = ItemStack.EMPTY;
        for (SizedFluidIngredient need : recipe.fluidNeeds()) {
            FluidStack[] options = need.getFluids();
            if (options.length == 0)
                continue;
            FluidStack best = options[0];
            long bestStock = -1;
            for (FluidStack option : options) {
                long have = CanisterStock.inCanisters(stock, option);
                if (have > bestStock) {
                    best = option;
                    bestStock = have;
                }
            }
            int perCraft = need.amount();
            int inTank = amountIn(tank, need);
            int inFlight = inFlight(need);
            long deficit = (long) perCraft * wanted - inTank - inFlight;
            if (deficit <= 0)
                continue;
            int room = tank.fill(best.copyWithAmount(1_000_000), FluidAction.SIMULATE);
            deficit = Math.min(deficit, room - inFlight);
            if (deficit <= 0)
                continue;

            BigItemStack canisters = null;
            for (BigItemStack entry : stock.getStacks()) {
                FluidStack inside = CanisterStock.isCanister(entry.stack) ? CanisterItem.contents(entry.stack) : FluidStack.EMPTY;
                if (!inside.isEmpty() && FluidStack.isSameFluidSameComponents(inside, best)
                    && (canisters == null || entry.count > canisters.count))
                    canisters = entry;
            }
            if (canisters == null) {
                if (inTank + inFlight < perCraft && gap.isEmpty())
                    gap = new ItemStack(best.getFluid().getBucket());
                continue;
            }
            int each = Math.max(1, CanisterItem.contents(canisters.stack).getAmount());
            int count = (int) Math.min((deficit + each - 1) / each, canisters.count);
            order.add(new BigItemStack(canisters.stack.copyWithCount(1), count));
        }
        if (!gap.isEmpty()) {
            missing = gap;
            return Status.MISSING;
        }
        if (order.isEmpty())
            return Status.STOCKED;
        if (!LogisticsManager.broadcastPackageRequest(network, RequestType.RESTOCK, PackageOrderWithCrafts.simple(order),
            targetInventory.getIdentifiedInventory(), address))
            return Status.MISSING;
        for (BigItemStack entry : order)
            promises.add(new RequestPromise(new BigItemStack(entry.stack.copy(), entry.count)));
        return Status.REQUESTED;
    }

    /** mB of fluid matching {@code need} ordered as canisters and not unpacked yet. */
    private int inFlight(SizedFluidIngredient need) {
        List<ItemStack> seen = new ArrayList<>();
        long total = 0;
        for (RequestPromise promise : promises.flatten(false)) {
            ItemStack stack = promise.promisedStack.stack;
            FluidStack inside = CanisterStock.isCanister(stack) ? CanisterItem.contents(stack) : FluidStack.EMPTY;
            if (inside.isEmpty() || !need.ingredient().test(inside)
                || seen.stream().anyMatch(s -> ItemStack.isSameItemSameComponents(s, stack)))
                continue;
            seen.add(stack);
            total += (long) inside.getAmount() * promises.getTotalPromisedAndRemoveExpired(stack, PROMISE_EXPIRY);
        }
        return (int) Math.min(Integer.MAX_VALUE, total);
    }

    // --- unpacking: canisters go into the tank, empties are kept ---

    @Override
    public boolean unwrapBox(ItemStack box, boolean simulate) {
        List<ItemStack> items = ItemHelper.getNonEmptyStacks(PackageItem.getContents(box));
        if (items.stream().noneMatch(CanisterStock::isFilledCanister))
            return super.unwrapBox(box, simulate);
        if (animationTicks > 0)
            return false;
        IFluidHandler tank = tank();
        if (tank == null)
            return false;
        FluidStack fluid = FluidStack.EMPTY;
        long total = 0;
        ItemStackHandler room = new ItemStackHandler(EMPTY_SLOTS) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }
        };
        for (int i = 0; i < EMPTY_SLOTS; i++)
            room.setStackInSlot(i, empties.getStackInSlot(i).copy());
        for (ItemStack stack : items) {
            FluidStack inside = CanisterStock.isCanister(stack) ? CanisterItem.contents(stack) : FluidStack.EMPTY;
            if (inside.isEmpty())
                return false;
            if (fluid.isEmpty())
                fluid = inside;
            else if (!FluidStack.isSameFluidSameComponents(fluid, inside))
                return false;
            total += (long) inside.getAmount() * stack.getCount();
            for (int i = 0; i < stack.getCount(); i++)
                if (!ItemHandlerHelper.insertItemStacked(room, CanisterStock.emptied(stack), false).isEmpty())
                    return false;
        }
        if (total > Integer.MAX_VALUE || tank.fill(fluid.copyWithAmount((int) total), FluidAction.SIMULATE) < total)
            return false;
        if (simulate)
            return true;

        for (ItemStack stack : items) {
            FluidStack inside = CanisterItem.contents(stack);
            tank.fill(inside.copyWithAmount(inside.getAmount() * stack.getCount()), FluidAction.EXECUTE);
            for (int i = 0; i < stack.getCount(); i++)
                ItemHandlerHelper.insertItemStacked(empties, CanisterStock.emptied(stack), false);
            promises.itemEnteredSystem(stack, stack.getCount());
        }
        Tracking.delivered(level, worldPosition, box);
        previouslyUnwrapped = box;
        animationInward = true;
        animationTicks = CYCLE;
        notifyUpdate();
        requestIngredients();
        return true;
    }

    // --- sending the empties back ---

    /** The sign next to the port that starts with "Empties", without that word; null if there is none. */
    @Nullable
    private String emptiesAddress() {
        if (level == null)
            return null;
        for (Direction side : Direction.values()) {
            String text = super.getSign(side);
            if (text != null && isEmptiesSign(text))
                return text.substring("empties".length()).replaceFirst("^[\\s:]+", "").trim();
        }
        return null;
    }

    private static boolean isEmptiesSign(String text) {
        return text.toLowerCase(Locale.ROOT).startsWith("empties");
    }

    /** The product's address ignores the Empties sign. */
    @Override
    protected String getSign(Direction side) {
        String text = super.getSign(side);
        return text != null && isEmptiesSign(text) ? null : text;
    }

    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide)
            return;
        if (++emptiesTimer % SEND_INTERVAL == SEND_INTERVAL / 2)
            sendEmpties();
    }

    private void sendEmpties() {
        if (!heldBox.isEmpty() || animationTicks != 0 || !queuedExitingPackages.isEmpty())
            return;
        if (ItemHelper.extract(empties, s -> true, 1, true).isEmpty())
            return;
        String address = emptiesAddress();
        if (address != null && address.isBlank())
            address = null;
        updateSignAddress();
        if (address != null)
            signBasedAddress = address;
        sendingEmpties = true;
        try {
            attemptToSend(null);
        } finally {
            sendingEmpties = false;
            updateSignAddress();
        }
    }

    @Override
    protected IItemHandler outputsView(IItemHandler machine) {
        return sendingEmpties ? new OutputOnlyHandler(empties, s -> true) : super.outputsView(machine);
    }

    /** Empty canisters waiting to go back. */
    public int emptiesWaiting() {
        int total = 0;
        for (int i = 0; i < empties.getSlots(); i++)
            if (!empties.getStackInSlot(i).isEmpty())
                total++;
        return total;
    }

    // --- saving and drops ---

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Empties", empties.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Empties"))
            empties.deserializeNBT(registries, tag.getCompound("Empties"));
    }

    @Override
    public void destroy() {
        super.destroy();
        ItemHelper.dropContents(level, worldPosition, empties);
    }

    @Override
    public void clearContent() {
        super.clearContent();
        for (int slot = 0; slot < empties.getSlots(); slot++)
            empties.setStackInSlot(slot, ItemStack.EMPTY);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean shown = super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        int waiting = emptiesWaiting();
        if (waiting > 0)
            tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.fluid_production_port.empties")
                .withStyle(ChatFormatting.GRAY)).append(" ").append(Component.literal(String.valueOf(waiting)).withStyle(ChatFormatting.WHITE)));
        return shown;
    }
}
