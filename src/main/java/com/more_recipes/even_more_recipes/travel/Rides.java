package com.more_recipes.even_more_recipes.travel;

import java.util.List;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.more_recipes.even_more_recipes.millworks.pneumatic.PneumaticNodeBlockEntity;
import com.more_recipes.even_more_recipes.trolley.RailPartBlock;
import com.more_recipes.even_more_recipes.trolley.RailTier;
import com.more_recipes.even_more_recipes.trolley.Trolleys;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Starting rides and calling seats. Server side only. */
public final class Rides {

    private Rides() {}

    /**
     * Blocks per tick a seat runs a route at: the line's Drive Wheel or, with none running, the trolleys' gravity rule
     * (never climbs, drops a block per {@link Trolleys#GRAVITY_SLOPE} parts); capped by the slowest rail on the route and
     * by the seat. 0 = it cannot move.
     */
    static float speed(Level level, BlockPos start, byte[] route, SeatTier tier) {
        PneumaticNodeBlockEntity node = PneumaticNodeBlockEntity.at(level, start);
        if (node == null)
            return 0;
        float cap = Float.MAX_VALUE;
        BlockPos pos = start;
        int ups = 0;
        int downs = 0;
        for (int i = 0; i <= route.length; i++) {
            if (level.getBlockState(pos).getBlock() instanceof RailPartBlock<?> part) {
                RailTier rail = part.railTier();
                if (rail != null)
                    cap = Math.min(cap, rail.speed);
            }
            if (i == route.length)
                break;
            Direction dir = Direction.from3DDataValue(route[i]);
            if (dir == Direction.UP)
                ups++;
            else if (dir == Direction.DOWN)
                downs++;
            pos = pos.relative(dir);
        }
        if (cap == Float.MAX_VALUE)
            cap = Trolleys.FRONTIER_SPEED;
        cap = Math.min(cap, tier.speed);
        float drive = node.network().speed(level);
        if (drive > 0)
            return Math.min(drive, cap);
        if (ups == 0 && downs > 0 && downs * Trolleys.GRAVITY_SLOPE >= route.length)
            return Math.min(Trolleys.GRAVITY_SPEED, cap);
        return 0;
    }

    static void say(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("createevenmorerecipes.travel." + key, args)
            .withStyle(ChatFormatting.GOLD), true);
    }

    static boolean inReach(ServerPlayer player, BlockPos pos) {
        return SableCompat.distanceSqr(player.level(), Vec3.atCenterOf(pos), player.position()) <= 64;
    }

    /** Where the player looks, turned into the frame of the block at {@code pos} (a sub-level may be rotated). */
    static Vec3 lookFrom(ServerPlayer player, BlockPos pos) {
        return SableCompat.toFrameOf(player.level(), pos, player.getEyePosition().add(player.getLookAngle()))
            .subtract(SableCompat.toFrameOf(player.level(), pos, player.getEyePosition()));
    }

    /** Ride the rail at {@code pos} the way the player looks, with the seat in {@code hand}. */
    static void freeRide(ServerPlayer player, BlockPos pos, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (player.isPassenger() || !(held.getItem() instanceof RiderSeatItem seat))
            return;
        byte[] route = RiderRoutes.follow(player.level(), pos, lookFrom(player, pos));
        if (route.length == 0) {
            say(player, "no_route");
            return;
        }
        float speed = speed(player.level(), pos, route, seat.tier());
        if (speed <= 0) {
            say(player, "no_power");
            return;
        }
        ItemStack taken = held.copyWithCount(1);
        held.shrink(1);
        RiderSeatEntity.spawn(player.level(), pos, route, speed, taken, player, false).takePartner(player);
    }

    /** Ride from the station to the station at {@code destination}. */
    static void rideTo(ServerPlayer player, BoardingStationBlockEntity station, BlockPos destination) {
        if (player.isPassenger() || player.isSpectator() || !inReach(player, station.getBlockPos()))
            return;
        Level level = player.level();
        Journeys.Leg leg = Journeys.plan(level, station.getBlockPos(), destination);
        if (leg == null) {
            say(player, "no_route");
            return;
        }
        if (leg.route().length == 0) {
            say(player, "walk_there");
            return;
        }
        ItemStack seat = ItemStack.EMPTY;
        for (InteractionHand hand : InteractionHand.values())
            if (seat.isEmpty() && player.getItemInHand(hand).getItem() instanceof RiderSeatItem)
                seat = player.getItemInHand(hand);
        for (int i = 0; seat.isEmpty() && i < player.getInventory().getContainerSize(); i++)
            if (player.getInventory().getItem(i).getItem() instanceof RiderSeatItem)
                seat = player.getInventory().getItem(i);
        boolean borrowed = seat.isEmpty();
        if (borrowed)
            seat = station.peek();
        if (!(seat.getItem() instanceof RiderSeatItem item)) {
            say(player, "no_seat");
            return;
        }
        float speed = speed(level, leg.board(), leg.route(), item.tier());
        if (speed <= 0) {
            say(player, "no_power");
            return;
        }
        ItemStack taken = seat.copyWithCount(1);
        if (borrowed)
            station.take();
        else
            seat.shrink(1);
        station.departed(destination);
        RiderSeatEntity ride = RiderSeatEntity.spawn(level, leg.board(), leg.route(), speed, taken, player, borrowed);
        ride.headFor(destination);
        ride.returnTo(station.getBlockPos());
        ride.takePartner(player);
    }

    /** Sends an empty seat from the nearest station that has one to {@code here}. */
    static void call(ServerPlayer player, BoardingStationBlockEntity here) {
        if (!here.peek().isEmpty()) {
            say(player, "seat_waiting");
            return;
        }
        Level level = player.level();
        List<RiderRoutes.Stop> stops = RiderRoutes.stations(level, here.getBlockPos());
        for (RiderRoutes.Stop stop : stops) {
            BoardingStationBlockEntity from = stop.station();
            if (!(from.peek().getItem() instanceof RiderSeatItem seat))
                continue;
            byte[] route = RiderRoutes.path(level, from.getBlockPos(), here.getBlockPos());
            if (route == null)
                continue;
            float speed = speed(level, from.getBlockPos(), route, seat.tier());
            if (speed <= 0)
                continue;
            RiderSeatEntity.spawn(level, from.getBlockPos(), route, speed, from.take(), null, true);
            say(player, "called", from.stationName());
            return;
        }
        say(player, "no_spare_seat");
    }
}
