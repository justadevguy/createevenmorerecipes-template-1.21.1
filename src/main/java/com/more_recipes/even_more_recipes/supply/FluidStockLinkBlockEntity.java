package com.more_recipes.even_more_recipes.supply;

import com.more_recipes.even_more_recipes.logistics2.fluid.TankReadout;
import com.more_recipes.even_more_recipes.logistics2.fluid.CanisterPackagerBlockEntity;
import com.simibubi.create.content.logistics.BigItemStack;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.GlobalPos;
import java.util.UUID;
import java.util.Set;
import java.util.Map;
import java.util.HashSet;
import java.util.HashMap;
import com.more_recipes.even_more_recipes.logistics2.fluid.FluidPackagerBlockEntity;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.packager.IdentifiedInventory;
import com.simibubi.create.content.logistics.packager.InventorySummary;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagingRequest;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBehaviour;
import com.simibubi.create.content.logistics.packagerLink.PackagerLinkBlockEntity;
import com.simibubi.create.content.logistics.packagerLink.RequestPromiseQueue;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import org.apache.commons.lang3.mutable.MutableBoolean;

import javax.annotation.Nullable;

/**
 * The Fluid Stock Link: a Stock Link on a Fluid Packager that offers the tank behind the packager as fluid stock
 * (a {@link FluidStock} stand-in, count = mB). Orders are packed by the Fluid Packager into its empty Canisters
 * ({@link FluidPacking}). Two links of one network on the same tank count it once.
 */
public class FluidStockLinkBlockEntity extends PackagerLinkBlockEntity {

    /** What the links planned so far for the order being placed (server thread, one order at a time), by tank and packager. */
    private static final Map<GlobalPos, Integer> PLANNED = new HashMap<>();
    private static int plannedOrder;

    /** The tank's level at the last look, -1 = unknown. */
    private long lastAmount = -1;
    private FluidStack lastFluid = FluidStack.EMPTY;

    public FluidStockLinkBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    @Nullable
    public PackagerBlockEntity getPackager() {
        PackagerBlockEntity packager = super.getPackager();
        return packager instanceof FluidPackagerBlockEntity ? packager : null;
    }

    @Nullable
    public FluidPackagerBlockEntity fluidPackager() {
        return getPackager() instanceof FluidPackagerBlockEntity packager ? packager : null;
    }

    /** The first fluid in the tank and how much of it can be drained, at most {@link BigItemStack#INF} (a creative tank). */
    public FluidStack available() {
        FluidPackagerBlockEntity packager = fluidPackager();
        IFluidHandler tank = packager == null ? null : packager.tank();
        return tank == null ? FluidStack.EMPTY : tank.drain(BigItemStack.INF, IFluidHandler.FluidAction.SIMULATE);
    }

    private boolean ignored(FluidPackagerBlockEntity packager, @Nullable IdentifiedInventory ignoredHandler) {
        BlockPos tank = packager.tankKey();
        if (tank == null)
            return true;
        if (ignoredHandler == null)
            return false;
        // A restocker on a Fluid Packager or Tank Port must not be served from the tank it fills.
        if (ignoredHandler.handler() instanceof CanisterPackagerBlockEntity.CanisterView view
            && view.owner().getLevel() == level && tank.equals(view.owner().tankKey()))
            return true;
        if (ignoredHandler.identifier() == null)
            return false;
        Direction facing = packager.getBlockState().getValue(com.simibubi.create.content.logistics.packager.PackagerBlock.FACING);
        return ignoredHandler.identifier().contains(
            new BlockFace(packager.getBlockPos().relative(facing.getOpposite()), facing));
    }

    /** Another Fluid Stock Link of this network with a lower id already reports the same tank. */
    private boolean shadowed(FluidPackagerBlockEntity packager) {
        BlockPos tank = packager.tankKey();
        for (LogisticallyLinkedBehaviour other : LogisticallyLinkedBehaviour.getAllPresent(behaviour.freqId, false)) {
            if (other.linkId >= behaviour.linkId || !(other.blockEntity instanceof FluidStockLinkBlockEntity link)
                || link.getLevel() != level)
                continue;
            FluidPackagerBlockEntity theirs = link.fluidPackager();
            if (theirs != null && tank != null && tank.equals(theirs.tankKey()))
                return true;
        }
        return false;
    }

    @Override
    public InventorySummary fetchSummaryFromPackager(@Nullable IdentifiedInventory ignoredHandler) {
        FluidPackagerBlockEntity packager = fluidPackager();
        if (packager == null || ignored(packager, ignoredHandler) || shadowed(packager))
            return InventorySummary.EMPTY;
        FluidStack fluid = available();
        if (fluid.isEmpty())
            return InventorySummary.EMPTY;
        InventorySummary summary = new InventorySummary();
        summary.add(FluidStock.of(fluid), fluid.getAmount());
        return summary;
    }

    @Override
    public Pair<PackagerBlockEntity, PackagingRequest> processRequest(net.minecraft.world.item.ItemStack stack, int amount,
        String address, int linkIndex, MutableBoolean finalLink, int orderId, @Nullable PackageOrderWithCrafts context,
        @Nullable IdentifiedInventory ignoredHandler) {
        if (!FluidStock.is(stack))
            return null;
        FluidPackagerBlockEntity packager = fluidPackager();
        if (packager == null || ignored(packager, ignoredHandler))
            return null;
        FluidStack fluid = available();
        if (fluid.isEmpty() || !FluidStack.isSameFluidSameComponents(fluid, FluidStock.fluid(stack)))
            return null;
        // Links of one order may share a tank or a packager: what an earlier link planned is spoken for.
        if (orderId != plannedOrder) {
            plannedOrder = orderId;
            PLANNED.clear();
        }
        GlobalPos tankKey = GlobalPos.of(level.dimension(), packager.tankKey());
        GlobalPos packagerKey = GlobalPos.of(level.dimension(), packager.getBlockPos());
        int planned = Math.min(amount, Math.min(fluid.getAmount() - PLANNED.getOrDefault(tankKey, 0),
            FluidPacking.emptyCapacity(packager) - PLANNED.getOrDefault(packagerKey, 0)));
        if (planned <= 0)
            return null;
        PLANNED.merge(tankKey, planned, Integer::sum);
        PLANNED.merge(packagerKey, planned, Integer::sum);
        return Pair.of(packager,
            PackagingRequest.create(stack, planned, address, linkIndex, finalLink, 0, orderId, context));
    }

    /**
     * mB of the stand-in's fluid the network can send right now: what its tanks hold, limited by the empty canisters of the
     * packagers on them. The stock itself (summary) is the tanks' whole content.
     */
    public static long shippable(UUID network, ItemStack standIn, @Nullable IdentifiedInventory ignoredHandler) {
        FluidStack wanted = FluidStock.fluid(standIn);
        Map<GlobalPos, long[]> tanks = new HashMap<>();
        Set<FluidPackagerBlockEntity> counted = new HashSet<>();
        for (LogisticallyLinkedBehaviour link : LogisticallyLinkedBehaviour.getAllPresent(network, false)) {
            if (!(link.blockEntity instanceof FluidStockLinkBlockEntity be))
                continue;
            FluidPackagerBlockEntity packager = be.fluidPackager();
            if (packager == null || be.ignored(packager, ignoredHandler) || !counted.add(packager))
                continue;
            FluidStack fluid = be.available();
            if (fluid.isEmpty() || !FluidStack.isSameFluidSameComponents(fluid, wanted))
                continue;
            long[] tank = tanks.computeIfAbsent(GlobalPos.of(be.level.dimension(), packager.tankKey()),
                k -> new long[] {fluid.getAmount(), 0});
            tank[1] += FluidPacking.emptyCapacity(packager);
        }
        return tanks.values().stream().mapToLong(t -> Math.min(t[0], t[1])).sum();
    }

    /** {@code moved} mB left this link's tank in packages: a rise after that is new fluid, not the difference. */
    void sent(int moved) {
        if (lastAmount >= 0)
            lastAmount = Math.max(0, lastAmount - moved);
    }

    /**
     * Fluid that enters the tank fulfils Factory Gauge promises, as items arriving at a packager do. Only the link that
     * reports the tank does it, and a tank that was out of reach (unloaded, link locked) starts over instead of counting
     * its whole content as an arrival.
     */
    @Override
    public void lazyTick() {
        super.lazyTick();
        if (level == null || level.isClientSide)
            return;
        FluidPackagerBlockEntity packager = fluidPackager();
        if (packager == null || TankReadout.read(packager.tank()).capacity() <= 0) {
            lastAmount = -1;
            return;
        }
        FluidStack fluid = available();
        long amount = fluid.getAmount();
        boolean same = FluidStack.isSameFluidSameComponents(fluid, lastFluid);
        long arrived = lastAmount < 0 ? 0 : same ? amount - lastAmount : amount;
        lastAmount = amount;
        lastFluid = fluid.copy();
        if (arrived <= 0 || fluid.isEmpty() || !Create.LOGISTICS.hasQueuedPromises(behaviour.freqId)
            || shadowed(packager))
            return;
        RequestPromiseQueue promises = Create.LOGISTICS.getQueuedPromises(behaviour.freqId);
        if (promises != null)
            promises.itemEnteredSystem(FluidStock.of(fluid), (int) arrived);
    }
}
