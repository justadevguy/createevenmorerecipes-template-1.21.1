package com.more_recipes.even_more_recipes.trolley;

import java.util.List;

import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.filter.PackageFilterItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.CenteredSideValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;

/**
 * A Fluid Station / Addressed Fluid Station. It works like a Loading Station but against the fluid tank it faces
 * (any block with a fluid handler) and with Tanker Trolleys only:
 * <ul>
 * <li><b>Load</b>: accepts an empty Tanker Trolley while the tank can give a fluid its tank holds ({@link TankerKind}),
 * moves {@value #PER_ROUND} mB every round, sends the trolley on when it is full or nothing moved for {@code IDLE_LIMIT} rounds.</li>
 * <li><b>Unload</b>: accepts a loaded Tanker Trolley while the tank takes its fluid, moves {@value #PER_ROUND} mB per round
 * and sends the empty trolley on.</li>
 * </ul>
 * The addressed one takes only trolleys whose address (its anvil name) matches its Package Filter, a blank filter being a
 * fallback for any named tanker, and sits in the middle of a line ({@link #passThrough}). A trolley's Lock needs a matching filter.
 */
public class FluidStationBlockEntity extends LoadingStationBlockEntity {

    /** Millibuckets moved per working round (every 10 ticks, so 2000 mB per second). */
    public static final int PER_ROUND = 1000;

    private FilteringBehaviour filtering;

    /** Millibuckets this station moves per working round (the Fluid Dock moves more). */
    protected int perRound() {
        return PER_ROUND;
    }

    public FluidStationBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public boolean addressed() {
        return getBlockState().getBlock() instanceof FluidStationBlock block && block.addressed();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
        if (!addressed())
            return;
        filtering = new FilteringBehaviour(this, new CenteredSideValueBoxTransform((state, side) -> side == AddressedStationBlockEntity.filterSide(state)))
            .withPredicate(stack -> stack.getItem() instanceof PackageFilterItem)
            .withCallback(stack -> invalidateNetwork());
        behaviours.add(filtering);
    }

    public boolean hasAddress() {
        return filtering != null && !filtering.getFilter().isEmpty();
    }

    public String address() {
        return hasAddress() ? PackageItem.getAddress(filtering.getFilter()) : "";
    }

    protected IFluidHandler tank() {
        Direction facing = getBlockState().getValue(LoadingStationBlock.FACING);
        return level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(facing), facing.getOpposite());
    }

    // ---- Rules --------------------------------------------------------------------------------------------------

    @Override
    protected boolean passThrough() {
        return addressed();
    }

    @Override
    protected boolean isFallback() {
        return addressed() && mode() == StationMode.UNLOAD && !hasAddress();
    }

    @Override
    protected boolean addressAccepted(ItemStack trolley) {
        return addressed() || TrolleyItem.address(trolley).isEmpty();
    }

    @Override
    protected boolean unloadsHere(ItemStack trolley, ItemStack cargo) {
        if (!addressed())
            return true;
        String address = TrolleyItem.address(trolley);
        return hasAddress() ? PackageItem.matchAddress(address, address()) : !address.isEmpty();
    }

    @Override
    protected boolean lockAllows(ItemStack trolley, ItemStack cargo) {
        String address = TrolleyItem.address(trolley);
        return addressed() && hasAddress() && !address.isEmpty() && PackageItem.matchAddress(address, address());
    }

    @Override
    protected int acceptedCount(ItemStack stack) {
        if (!TankerTrolleyItem.is(stack) || holdsTrolley() || isReserved())
            return 0;
        int route = routeCheck(stack);
        if (route < 0)
            return 0;
        IFluidHandler tank = tank();
        if (tank == null)
            return 0;
        if (route > 0)
            return 1; // a stop of the trolley's route: it works here whatever the mode, then goes on
        if (mode() == StationMode.LOAD) {
            if (!TrolleyItem.isEmpty(stack))
                return 0;
            FluidStack probe = tank.drain(perRound(), FluidAction.SIMULATE);
            return !probe.isEmpty() && TankerTrolleyItem.canTake(stack, probe) ? 1 : 0;
        }
        FluidStack fluid = TankerTrolleyItem.fluid(stack);
        if (fluid.isEmpty() || !addressAccepted(stack) || !unloadAllowed(stack, ItemStack.EMPTY))
            return 0;
        return tank.fill(fluid.copyWithAmount(1), FluidAction.SIMULATE) > 0 ? 1 : 0;
    }

    // ---- Working ------------------------------------------------------------------------------------------------

    @Override
    protected void work() {
        IFluidHandler tank = tank();
        if (tank == null)
            return;
        if (mode() == StationMode.LOAD)
            workLoad(tank);
        else
            workUnload(tank);
    }

    private void workLoad(IFluidHandler tank) {
        int moved = 0;
        FluidStack probe = tank.drain(perRound(), FluidAction.SIMULATE);
        if (!probe.isEmpty() && TankerTrolleyItem.canTake(held, probe)) {
            int fits = TankerTrolleyItem.fill(held, probe, true);
            if (fits > 0) {
                FluidStack taken = tank.drain(probe.copyWithAmount(fits), FluidAction.EXECUTE);
                if (!taken.isEmpty()) {
                    moved = TankerTrolleyItem.fill(held, taken, false);
                    if (moved < taken.getAmount()) // cannot happen after the simulation; never lose fluid
                        tank.fill(taken.copyWithAmount(taken.getAmount() - moved), FluidAction.EXECUTE);
                }
            }
        }
        if (moved > 0) {
            idle = 0;
            this.moved += moved;
            notifyChange();
            return;
        }
        idle++;
        // A routed trolley goes on after the idle rounds even when it is empty (nothing to load here).
        if (idle >= IDLE_LIMIT && Routes.routed(held) || !TrolleyItem.isEmpty(held) && (TrolleyItem.isFull(held) || idle >= IDLE_LIMIT))
            dispatch();
    }

    private void workUnload(IFluidHandler tank) {
        int moved = 0;
        FluidStack fluid = TankerTrolleyItem.drain(held, perRound(), true);
        if (!fluid.isEmpty() && unloadAllowed(held, ItemStack.EMPTY)) {
            int taken = tank.fill(fluid, FluidAction.EXECUTE);
            if (taken > 0) {
                TankerTrolleyItem.drain(held, taken, false);
                moved = taken;
            }
        }
        if (moved > 0) {
            idle = 0;
            this.moved += moved;
            notifyChange();
            return;
        }
        if (TrolleyItem.isEmpty(held) || !unloadAllowed(held, ItemStack.EMPTY))
            dispatch();
    }

    // ---- Goggles ------------------------------------------------------------------------------------------------

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    ").append(getBlockState().getBlock().getName()));
        tooltip.add(Component.literal("    ").append(Component.translatable(
            "createevenmorerecipes.trolley.station.mode." + mode().getSerializedName())).withStyle(ChatFormatting.AQUA));
        ItemStack trolley = heldTrolley();
        FluidStack fluid = trolley.isEmpty() ? FluidStack.EMPTY : TankerTrolleyItem.fluid(trolley);
        tooltip.add(Component.literal("    ").append(trolley.isEmpty()
            ? Component.translatable("createevenmorerecipes.trolley.station.waiting")
            : fluid.isEmpty() ? Component.translatable("createevenmorerecipes.trolley.tanker.empty")
                : Component.translatable("createevenmorerecipes.trolley.tanker.holds", fluid.getAmount(), fluid.getHoverName()))
            .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    ").append(Component.translatable("createevenmorerecipes.trolley.fluid_station.moved",
            itemsMoved())).withStyle(ChatFormatting.GRAY));
        if (addressed())
            tooltip.add(Component.literal("    ").append(hasAddress()
                ? Component.translatable("createevenmorerecipes.logistics2.tube.address", address())
                : Component.translatable("createevenmorerecipes.logistics2.tube.fallback")).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }
}
