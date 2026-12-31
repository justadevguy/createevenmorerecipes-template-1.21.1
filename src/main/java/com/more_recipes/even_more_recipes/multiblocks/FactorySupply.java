package com.more_recipes.even_more_recipes.multiblocks;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.annotation.Nullable;

import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlipData;
import com.more_recipes.even_more_recipes.logistics2.orders.OrderSlips;
import com.more_recipes.even_more_recipes.lubrication.Lubricant;
import com.more_recipes.even_more_recipes.supply.FluidStock;
import com.more_recipes.even_more_recipes.supply.control.Reservations;
import com.more_recipes.even_more_recipes.supply.tracking.Tracking;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The ordering and packing the Supply, Fluid Supply, Maintenance Bin and Dispatch hatches do. Hatches have no ticker:
 * the structure's controller calls these from its lazy tick. An order is only counted as covered until it arrives
 * (the hatch's handlers report arrivals) or a minute passes without one.
 */
public final class FactorySupply {

    /** Controller lazy ticks (seconds) between two orders or packing runs. */
    public static final int INTERVAL = 5;
    /** Seconds after which an order that never arrived is forgotten and may be sent again. */
    public static final int PENDING_TIMEOUT = 60;
    /** Lubricant kept in the maintenance tank (mB): ordered when it falls below half. */
    public static final int LUBRICANT_TARGET = 4000;
    /** Catalyst kept in the Catalyst Basket: ordered when it falls below a quarter. */
    public static final int CATALYST_TARGET = 32;

    public enum Status { IDLE, NOT_TUNED, NO_ADDRESS, NO_RECIPE, STOCKED, ORDERED, MISSING }

    private FactorySupply() {}

    /** True when this recipe makes what was chosen (a result item, or a fluid stand-in for a fluid result). */
    public static boolean produces(GrandMultiblockRecipe recipe, ItemStack choice) {
        if (FluidStock.is(choice)) {
            FluidStack fluid = FluidStock.fluid(choice);
            return recipe.getFluidResults().stream().anyMatch(f -> FluidStack.isSameFluid(f, fluid));
        }
        return recipe.getRollableResults().stream().anyMatch(out -> ItemStack.isSameItem(out.getStack(), choice));
    }

    private static @Nullable Status ready(MultiblockHatchBlockEntity hatch) {
        if (hatch.network() == null)
            return Status.NOT_TUNED;
        return hatch.address().isBlank() ? Status.NO_ADDRESS : null;
    }

    /** Orders what the recipe needs when the input inventory holds less than one cycle's worth. */
    static void orderItems(MultiblockHatchBlockEntity hatch, ItemStackHandler input, @Nullable GrandMultiblockRecipe recipe,
            int runs) {
        Status blocked = ready(hatch);
        if (blocked != null) {
            hatch.setStatus(blocked, "");
            return;
        }
        if (recipe == null) {
            hatch.setStatus(Status.NO_RECIPE, "");
            return;
        }
        UUID network = hatch.network();
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, false);
        Map<Ingredient, Integer> perRun = new LinkedHashMap<>();
        for (Ingredient ingredient : recipe.getIngredients())
            merge(perRun, ingredient);
        List<BigItemStack> order = new ArrayList<>();
        List<Item> missing = new ArrayList<>();
        String lacking = "";
        for (var entry : perRun.entrySet()) {
            Ingredient ingredient = entry.getKey();
            int per = entry.getValue();
            int have = hatch.pendingItems(ingredient);
            for (int slot = 0; slot < input.getSlots(); slot++)
                if (ingredient.test(input.getStackInSlot(slot)))
                    have += input.getStackInSlot(slot).getCount();
            BigItemStack best = null;
            for (BigItemStack stock : summary.getStacks()) {
                if (FluidStock.is(stock.stack) || !ingredient.test(stock.stack))
                    continue;
                int free = Reservations.free(network, stock.stack, stock.count);
                if (free > 0 && (best == null || free > best.count))
                    best = new BigItemStack(stock.stack.copyWithCount(1), free);
            }
            // One slot per ingredient: aim for two cycles, but never more than a stack of the item.
            int max = best == null ? 64 : best.stack.getMaxStackSize();
            int cycle = Math.min(per * runs, max);
            // A Cast Iron hatch keeps two cycles; every tier above keeps more.
            int ahead = 1 + hatch.tier().multiplier;
            if (have >= cycle)
                continue;
            if (best == null) {
                lacking = ingredient.getItems().length == 0 ? "?" : ingredient.getItems()[0].getHoverName().getString();
                continue;
            }
            int wanted = Math.min(Math.min(cycle * ahead, max * hatch.tier().multiplier) - have, best.count);
            int fits = wanted - ItemHandlerHelper.insertItemStacked(input, best.stack.copyWithCount(wanted), true).getCount();
            if (fits <= 0)
                continue;
            order.add(new BigItemStack(best.stack, fits));
        }
        send(hatch, network, order, lacking);
    }

    private static void merge(Map<Ingredient, Integer> map, Ingredient ingredient) {
        if (ingredient.isEmpty())
            return;
        for (Ingredient known : map.keySet())
            if (known.equals(ingredient)) {
                map.merge(known, 1, Integer::sum);
                return;
            }
        map.put(ingredient, 1);
    }

    /** Orders the recipe's fluids for the two input tanks, a stand-in entry (count in mB) for each. */
    static void orderFluids(MultiblockHatchBlockEntity hatch, FluidTank[] tanks, @Nullable GrandMultiblockRecipe recipe,
            int runs) {
        Status blocked = ready(hatch);
        if (blocked != null) {
            hatch.setStatus(blocked, "");
            return;
        }
        if (recipe == null) {
            hatch.setStatus(Status.NO_RECIPE, "");
            return;
        }
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(hatch.network(), false);
        List<BigItemStack> order = new ArrayList<>();
        String lacking = "";
        for (SizedFluidIngredient sized : recipe.fluidInputs()) {
            long have = hatch.pendingFluid(sized);
            FluidTank into = null;
            for (FluidTank tank : tanks) {
                if (!tank.isEmpty() && sized.ingredient().test(tank.getFluid())) {
                    have += tank.getFluidAmount();
                    into = tank;
                }
            }
            if (into == null)
                for (FluidTank tank : tanks)
                    if (tank.isEmpty())
                        into = tank;
            if (into == null)
                continue;
            int cycle = (int) Math.min((long) sized.amount() * runs, into.getCapacity() / 2);
            if (have >= cycle)
                continue;
            FluidStack found = null;
            for (FluidStack total : FluidStock.totals(summary))
                if (sized.ingredient().test(total)) {
                    found = total;
                    break;
                }
            if (found == null) {
                FluidStack[] sample = sized.getFluids();
                lacking = sample.length == 0 ? "?" : sample[0].getHoverName().getString();
                continue;
            }
            int wanted = (int) Math.min(
                Math.min(cycle * (1L + hatch.tier().multiplier), into.getCapacity()) - have, found.getAmount());
            if (wanted > 0)
                order.add(new BigItemStack(FluidStock.of(found), wanted));
        }
        send(hatch, hatch.network(), order, lacking);
    }

    /** Maintenance Supply Bin: keeps lubricant in the maintenance tank and catalyst in the Catalyst Basket. */
    static void orderMaintenance(MultiblockHatchBlockEntity hatch, FluidTank tank, @Nullable IItemHandler catalyst) {
        Status blocked = ready(hatch);
        if (blocked != null) {
            hatch.setStatus(blocked, "");
            return;
        }
        UUID network = hatch.network();
        InventorySummary summary = LogisticsManager.getSummaryOfNetwork(network, false);
        List<BigItemStack> order = new ArrayList<>();
        String lacking = "";
        int have = tank.getFluidAmount() + hatch.pendingLubricant();
        if (have < LUBRICANT_TARGET / 2) {
            FluidStack best = bestLubricant(summary, tank.getFluid());
            if (best == null)
                lacking = "lubricant";
            else
                order.add(new BigItemStack(FluidStock.of(best), Math.min(LUBRICANT_TARGET - have, best.getAmount())));
        }
        if (catalyst != null) {
            ItemStack inside = catalyst.getStackInSlot(0);
            int held = inside.getCount() + hatch.pendingItems(Ingredient.of(MultiblockControllerBlockEntity.CATALYSTS));
            if (held < CATALYST_TARGET / 4) {
                BigItemStack pick = null;
                for (BigItemStack stock : summary.getStacks()) {
                    if (!stock.stack.is(MultiblockControllerBlockEntity.CATALYSTS)
                            || (!inside.isEmpty() && !ItemStack.isSameItem(inside, stock.stack)))
                        continue;
                    int free = Reservations.free(network, stock.stack, stock.count);
                    if (free > 0 && (pick == null || free > pick.count))
                        pick = new BigItemStack(stock.stack.copyWithCount(1), free);
                }
                if (pick == null)
                    lacking = "catalyst";
                else
                    order.add(new BigItemStack(pick.stack, Math.min(CATALYST_TARGET - held, pick.count)));
            }
        }
        send(hatch, network, order, lacking);
    }

    /** The strongest lubricant on the network, or only more of what the tank already holds. */
    private static @Nullable FluidStack bestLubricant(InventorySummary summary, FluidStack held) {
        for (int i = Lubricant.FLUIDS.size() - 1; i >= 0; i--) {
            var fluid = Lubricant.FLUIDS.get(i).fluid().get();
            for (FluidStack total : FluidStock.totals(summary))
                if (total.is(fluid) && (held.isEmpty() || held.is(fluid)))
                    return total;
        }
        return null;
    }

    private static void send(MultiblockHatchBlockEntity hatch, UUID network, List<BigItemStack> order, String lacking) {
        if (!order.isEmpty()) {
            OrderSlips.Result result = OrderSlips.send(network,
                new OrderSlipData(PackageOrderWithCrafts.simple(order), hatch.address()), true, RequestType.REDSTONE);
            if (result == OrderSlips.Result.SENT || result == OrderSlips.Result.SENT_PARTIAL) {
                order.forEach(hatch::addPending);
                hatch.setStatus(lacking.isEmpty() ? Status.ORDERED : Status.MISSING, lacking);
                return;
            }
            hatch.setStatus(Status.MISSING, lacking);
            return;
        }
        hatch.setStatus(!lacking.isEmpty() ? Status.MISSING : hatch.hasPending() ? Status.ORDERED : Status.STOCKED, lacking);
    }

    /** Dispatch Hatch: packs up to nine slots of output into one addressed package, once the last one was taken. */
    static void pack(Level level, MultiblockHatchBlockEntity hatch, ItemStackHandler output) {
        if (!hatch.box.getStackInSlot(0).isEmpty()) {
            hatch.setStatus(Status.IDLE, "");
            return;
        }
        if (hatch.address().isBlank()) {
            hatch.setStatus(Status.NO_ADDRESS, "");
            return;
        }
        ItemStackHandler packed = new ItemStackHandler(PackageItem.SLOTS);
        int used = 0;
        for (int slot = 0; slot < output.getSlots() && used < PackageItem.SLOTS; slot++) {
            ItemStack out = output.getStackInSlot(slot);
            if (out.isEmpty())
                continue;
            packed.setStackInSlot(used++, output.extractItem(slot, out.getMaxStackSize(), false));
        }
        if (used == 0) {
            hatch.setStatus(Status.STOCKED, "");
            return;
        }
        ItemStack box = PackageItem.containing(packed);
        PackageItem.clearAddress(box);
        PackageItem.addAddress(box, hatch.address());
        Tracking.packed(level, hatch.getBlockPos(), box);
        hatch.box.setStackInSlot(0, box);
        hatch.setStatus(Status.IDLE, "");
    }
}
