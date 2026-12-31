package com.more_recipes.even_more_recipes.trolley;

import java.util.List;
import java.util.function.Predicate;

import com.more_recipes.even_more_recipes.travel.station.StationAnnouncerBlock;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNetwork;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticPackets;
import com.more_recipes.even_more_recipes.millworks.pneumatic.TubeItem;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A rail part: carries trolleys only. The parts that end a route (Trolley Depot, Loading Station) also launch trolleys
 * with {@link #launchTrolley}; a part that a trolley was sent to is {@link #reserve reserved} until it arrives, so two
 * trolleys are never sent to the same free station.
 */
public class RailPartBlockEntity extends PneumaticNodeBlockEntity {

    /** Game time until which a trolley is on its way here (0 = none). */
    private long reservedUntil;

    public RailPartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

    /** Whether a route can end here (a station, depot, buffer or Waypoint Post): a Route Card can name it as a stop. */
    public boolean isStop() {
        return isTerminal();
    }

    /**
     * What a Route Card says about this part: 0 = the trolley has no route, 1 = this is its next stop, -1 = its next stop
     * is elsewhere (a terminal then takes the trolley only when it is 0 or 1; see {@link Routes}).
     */
    protected final int routeCheck(ItemStack trolley) {
        return Routes.check(trolley, worldPosition);
    }

    /** The tier of this part when it is an Overhead Rail, else null. */
    protected RailTier railTier() {
        return getBlockState().getBlock() instanceof RailPartBlock<?> block ? block.railTier() : null;
    }

    /** A Hopper Trolley drops cargo into the inventory under a part it passes (never under a stop). */
    @Override
    protected void onEnter(TubeItem item) {
        if (level == null || isTerminal())
            return;
        if (item.stack.getItem() instanceof HopperTrolleyItem)
            HopperTrolleyItem.drop(level, worldPosition.below(), item.stack);
        else if (Trains.count(item.stack) > 0) {
            List<ItemStack> wagons = Trains.wagons(item.stack);
            boolean hopper = false;
            for (ItemStack wagon : wagons)
                if (wagon.getItem() instanceof HopperTrolleyItem) {
                    HopperTrolleyItem.drop(level, worldPosition.below(), wagon);
                    hopper = true;
                }
            if (hopper)
                Trains.setWagons(item.stack, wagons);
        }
    }

    /** Trolleys only; a rail also refuses a trolley (or a train with a wagon) that needs a higher tier than itself. */
    @Override
    protected boolean carries(ItemStack stack) {
        if (!(stack.getItem() instanceof TrolleyItem trolley))
            return false;
        RailTier tier = railTier();
        if (tier == null)
            return true;
        if (!tier.atLeast(trolley.minTier()))
            return false;
        for (ItemStack wagon : Trains.wagons(stack))
            if (wagon.getItem() instanceof TrolleyItem car && !tier.atLeast(car.minTier()))
                return false;
        return true;
    }

    /** A rail caps its line at its tier's speed; every other part does not cap. */
    @Override
    protected float speedCap() {
        RailTier tier = railTier();
        return tier != null ? tier.speed : Float.MAX_VALUE;
    }

    /** The fastest a part may speed a trolley up to: the best rail next to it (a Frontier rail when none). */
    protected float localCap() {
        float best = 0;
        for (net.minecraft.core.Direction dir : net.minecraft.core.Direction.values())
            if (level != null && RailPartBlock.connected(getBlockState(), dir)
                && level.getBlockEntity(worldPosition.relative(dir)) instanceof RailPartBlockEntity rail && rail.railTier() != null)
                best = Math.max(best, rail.railTier().speed);
        return best > 0 ? best : Trolleys.FRONTIER_SPEED;
    }

    /** Marks a trolley as on its way here for {@code ticks} ticks. */
    void reserve(long untilGameTime) {
        reservedUntil = Math.max(reservedUntil, untilGameTime);
    }

    void clearReservation() {
        reservedUntil = 0;
    }

    protected boolean isReserved() {
        return level != null && level.getGameTime() < reservedUntil;
    }

    /**
     * Plans a route for {@code trolley} from this part and launches it if the line has room, there is a destination
     * {@code accept} agrees with and the line gives a speed (a Drive Wheel, or gravity on a downhill route). Returns
     * whether it was launched; the caller then forgets the stack.
     */
    protected boolean launchTrolley(ItemStack trolley, Predicate<BlockPos> accept) {
        if (!(level instanceof ServerLevel server))
            return false;
        PneumaticNetwork network = network();
        if (!network.hasRoom())
            return false;
        Routes.skipStale(level, trolley, worldPosition);
        PneumaticNetwork.Plan plan = network.plan(level, this, trolley);
        if (plan == null || !accept.test(plan.destination()))
            return false;
        float speed = Trolleys.launchSpeed(level, network, plan, trolley);
        if (speed <= 0)
            return false;
        if (level.getBlockEntity(plan.destination()) instanceof RailPartBlockEntity target)
            target.reserve(level.getGameTime() + (long) Math.ceil(plan.route().length / speed) + 60);
        ItemStack sent = trolley.copy();
        TrolleyCondition.travel(sent, plan.route().length, TrolleyCondition.wearOn(level));
        Trains.travel(sent, plan.route().length, level);
        TubeItem flight = new TubeItem(level.getRandom().nextLong(), sent, plan.route(), worldPosition, speed, 0f);
        launch(flight);
        network.addFlight(1);
        PneumaticPackets.sendStart(server, flight);
        return true;
    }

    /** The trolley that reached this part has been taken in: it is no longer in flight. */
    protected void landed() {
        clearReservation();
        PneumaticNetwork network = networkIfValid();
        if (network != null) {
            network.addFlight(-1);
            network.recordArrival(level.getGameTime());
        }
        if (level != null && !level.isClientSide)
            StationBellBlock.ringAround(level, worldPosition);
        if (level != null)
            StationAnnouncerBlock.ringAround(level, worldPosition);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket && reservedUntil > 0)
            tag.putLong("ReservedUntil", reservedUntil);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            reservedUntil = tag.getLong("ReservedUntil");
    }
}
