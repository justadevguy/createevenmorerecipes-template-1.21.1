package com.more_recipes.even_more_recipes.supply;

import com.more_recipes.even_more_recipes.logext.gauge.GaugePriorities;
import com.more_recipes.even_more_recipes.logext.gauge.GaugeExt;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.google.common.collect.Multimap;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterPackagerBlockEntity;
import com.more_recipes.even_more_recipes.logistics2.fluid.TankReadout;
import com.simibubi.create.content.logistics.BigItemStack;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour.RequestType;
import com.simibubi.create.content.logistics.packagerLink.LogisticsManager;
import com.simibubi.create.content.logistics.packagerLink.RequestPromise;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * Factory Gauge fluid mode: a gauge whose filter is a {@link FluidStock} stand-in (set with a Fluid Marker) counts in
 * buckets. Promises and orders are in mB, everything the gauge shows and compares is in buckets.
 * A restocker on a Fluid Packager or Tank Port fills that block's tank.
 */
public final class FluidGauge {

    public static final int BUCKET = 1000;
    /** Most one restock order asks for, in buckets. */
    public static final int RESTOCK_CAP = 16;

    private FluidGauge() {}

    public static boolean isFluid(FactoryPanelBehaviour panel) {
        return FluidStock.is(panel.getFilter());
    }

    /** Buckets of the filter fluid: in the restocked tank, or in the network's stock. */
    public static int level(FactoryPanelBehaviour panel) {
        ItemStack filter = panel.getFilter();
        FactoryPanelBlockEntity be = panel.panelBE();
        if (!be.restocker)
            return LogisticsManager.getSummaryOfNetwork(panel.network, false).getCountOf(filter) / BUCKET;
        if (!(be.getRestockedPackager() instanceof CanisterPackagerBlockEntity packager))
            return 0;
        TankReadout.Reading reading = TankReadout.read(packager.tank());
        return FluidStack.isSameFluidSameComponents(reading.fluid(), FluidStock.fluid(filter))
            ? (int) Math.min(Integer.MAX_VALUE, reading.amount() / BUCKET) : 0;
    }

    public static int buckets(int mb) {
        return (int) ((mb + (long) BUCKET - 1) / BUCKET);
    }

    public static int mb(int buckets) {
        return (int) Math.min(BigItemStack.INF, (long) buckets * BUCKET);
    }

    /** {@code BigItemStack}s of stand-ins with their counts turned from buckets into mB. */
    public static PackageOrderWithCrafts inMb(PackageOrderWithCrafts order) {
        if (order.stacks().stream().noneMatch(s -> FluidStock.is(s.stack)))
            return order;
        List<BigItemStack> stacks = order.stacks().stream()
            .map(s -> FluidStock.is(s.stack) ? new BigItemStack(s.stack, mb(s.count)) : s)
            .toList();
        return new PackageOrderWithCrafts(new com.simibubi.create.content.logistics.stockTicker.PackageOrder(stacks),
            order.orderedCrafts());
    }

    /** Create's {@code tryRestock} for a fluid filter: orders what the tank is short of. */
    public static void restock(FactoryPanelBehaviour panel) {
        FactoryPanelBlockEntity be = panel.panelBE();
        PackagerBlockEntity packager = be.getRestockedPackager();
        if (!(packager instanceof CanisterPackagerBlockEntity) || !packager.targetInventory.hasInventory())
            return;
        ItemStack filter = panel.getFilter();
        IdentifiedInventory own = packager.targetInventory.getIdentifiedInventory();
        // Gauge Priority holds fluid back in buckets, like every gauge amount.
        long available = FluidStockLinkBlockEntity.shippable(panel.network, filter, own)
            - (long) GaugePriorities.heldBack(panel.network, filter, GaugeExt.priorityOf(panel)) * BUCKET;
        if (available <= 0)
            return;
        int short_ = panel.getAmount() - level(panel) - panel.getPromised();
        int order = (int) Math.min(Math.min(short_, RESTOCK_CAP) * (long) BUCKET, available);
        if (order <= 0)
            return;
        // Not broadcastPackageRequest: it also says yes when no packager answered, and a promise for a package that never
        // left would stop the gauge for good. Only what is really packed is promised.
        Multimap<PackagerBlockEntity, PackagingRequest> requests = LogisticsManager.findPackagersForRequest(panel.network,
            PackageOrderWithCrafts.simple(List.of(new BigItemStack(filter, order))), own, panel.recipeAddress);
        int planned = requests.values().stream().mapToInt(PackagingRequest::getCount).sum();
        if (planned <= 0 || requests.keySet().stream().anyMatch(p -> p.isTooBusyFor(RequestType.RESTOCK)))
            return;
        LogisticsManager.performPackageRequests(requests);
        BigItemStack promised = new BigItemStack(filter, planned);
        panel.restockerPromises.add(new RequestPromise(promised));
        GaugeExt.promised(panel, promised);
    }

    /** Fluid unpacked into a tank fulfils the promises of the restocker gauges on that block. */
    public static void arrived(CanisterPackagerBlockEntity packager, FluidStack fluid, int amount) {
        if (amount <= 0 || fluid.isEmpty())
            return;
        ItemStack standIn = FluidStock.of(fluid);
        for (net.minecraft.core.Direction d : net.minecraft.core.Direction.values()) {
            if (!(packager.getLevel().getBlockEntity(packager.getBlockPos().relative(d))
                instanceof FactoryPanelBlockEntity panels) || panels.getRestockedPackager() != packager)
                continue;
            for (FactoryPanelBehaviour panel : panels.panels.values())
                if (panel.isActive())
                    panel.restockerPromises.itemEnteredSystem(standIn, amount);
        }
    }
}
