package com.more_recipes.even_more_recipes.millworks.pneumatic;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A part of the Pneumatic Tube network (tube, junction, endpoint). It holds, saves and moves the {@link TubeItem}s whose
 * position is inside its block; a stack that crosses the middle of the block edge is handed to the next part of its
 * route. The server does all of this in {@link #serverTick()}, which returns at once when nothing is held. The graph
 * is {@link PneumaticNetwork}, built on demand and cached here until a part of it changes.
 */
public abstract class PneumaticNodeBlockEntity extends SmartBlockEntity {

    /** Most stacks in flight in one network. */
    public static final int MAX_IN_FLIGHT = 32;

    protected final List<TubeItem> items = new ArrayList<>();
    /** Client: flights read before the block entity had a level. */
    private List<TubeItem> clientPending;
    PneumaticNetwork network;
    /** Round robin offset of this part when the planner orders its exits. */
    int rr;

    protected PneumaticNodeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    // ---- Network ------------------------------------------------------------------------------------------------

    /** The network this part is in, rebuilt (server only) when something changed since it was last built. */
    public PneumaticNetwork network() {
        if (network == null || !network.valid)
            PneumaticNetwork.build(level, worldPosition);
        return network;
    }

    /** The cached network, or null when it is stale (no rebuild). */
    PneumaticNetwork networkIfValid() {
        return network != null && network.valid ? network : null;
    }

    public void invalidateNetwork() {
        if (network != null) {
            network.valid = false;
            network = null;
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        invalidateNetwork();
        if (level != null && level.isClientSide && clientPending != null) {
            for (TubeItem item : clientPending)
                ClientFlights.sync(item, level.getGameTime());
            clientPending = null;
        }
    }

    @Override
    public void invalidate() {
        invalidateNetwork();
        super.invalidate();
    }

    /** Stacks held, counted into the network's in-flight total when it is built. */
    int heldCount() {
        return items.size();
    }

    /** Whether the next part of a route may enter this part through its {@code side} face. */
    boolean acceptsFrom(Direction side) {
        return PneumaticBlock.connected(getBlockState(), side);
    }

    // ---- Moving stacks ------------------------------------------------------------------------------------------

    /** Adds a stack launched from here (the source endpoint). */
    void launch(TubeItem item) {
        items.add(item);
        setChanged();
    }

    @Override
    public void tick() {
        super.tick();
        if (level != null && !level.isClientSide)
            serverTick();
    }

    protected void serverTick() {
        if (items.isEmpty())
            return;
        long now = level.getGameTime();
        for (TubeItem item : new ArrayList<>(items)) {
            if (item.movedAt == now)
                continue;
            item.movedAt = now;
            advance(item);
        }
    }

    /** Moves one stack along its route, handing it on across block edges (several in a tick at high speed). */
    private void advance(TubeItem item) {
        float target = item.d + item.speed;
        PneumaticNodeBlockEntity holder = this;
        int k = item.holderIndex();
        int len = item.length();
        while (true) {
            if (k >= len) {
                if (target >= len) {
                    item.d = len;
                    holder.arrive(item);
                } else {
                    item.d = target;
                }
                return;
            }
            float boundary = k + 0.5f;
            if (target < boundary) {
                item.d = target;
                return;
            }
            Direction dir = Direction.from3DDataValue(item.route[k]);
            BlockPos nextPos = item.nodePos(k + 1);
            if (!level.isLoaded(nextPos)) {
                item.d = boundary - 0.001f;
                return;
            }
            if (!(level.getBlockEntity(nextPos) instanceof PneumaticNodeBlockEntity next) || !next.acceptsFrom(dir.getOpposite())) {
                holder.items.remove(item);
                holder.setChanged();
                holder.dropFlight(item);
                return;
            }
            holder.items.remove(item);
            holder.setChanged();
            next.items.add(item);
            next.setChanged();
            holder = next;
            k++;
            item.movedAt = level.getGameTime();
        }
    }

    /** A stack reached the end of its route in this part. Only an endpoint takes it in; others lose it as an item. */
    protected void arrive(TubeItem item) {
        items.remove(item);
        setChanged();
        dropFlight(item);
    }

    /** Drops a flight as an item entity at its position (its route broke) and tells the clients it is gone. */
    void dropFlight(TubeItem item) {
        if (!(level instanceof ServerLevel server))
            return;
        Vec3 at = item.position(Math.min(item.d, item.length()));
        Containers.dropItemStack(server, at.x, at.y, at.z, item.stack);
        PneumaticPackets.sendRemove(server, item);
        PneumaticNetwork valid = networkIfValid();
        if (valid != null)
            valid.inFlight = Math.max(0, valid.inFlight - 1);
    }

    @Override
    public void destroy() {
        super.destroy();
        if (level instanceof ServerLevel) {
            for (TubeItem item : new ArrayList<>(items))
                dropFlight(item);
            items.clear();
        }
    }

    // ---- Saving -------------------------------------------------------------------------------------------------

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (items.isEmpty())
            return;
        ListTag list = new ListTag();
        for (TubeItem item : items)
            list.add(item.save(registries));
        tag.put("Flights", list);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        List<TubeItem> read = new ArrayList<>();
        for (Tag entry : tag.getList("Flights", Tag.TAG_COMPOUND)) {
            TubeItem item = TubeItem.load((CompoundTag) entry, registries);
            if (item != null)
                read.add(item);
        }
        if (clientPacket) {
            // The client only draws flights: the server's record of this block's stacks becomes ClientFlights entries.
            if (level != null && level.isClientSide)
                for (TubeItem item : read)
                    ClientFlights.sync(item, level.getGameTime());
            else
                clientPending = read.isEmpty() ? null : read;
            return;
        }
        items.clear();
        items.addAll(read);
    }

    /** The block entity at {@code pos} if it is a part of the network (and loaded). */
    static PneumaticNodeBlockEntity at(net.minecraft.world.level.Level level, BlockPos pos) {
        if (!level.isLoaded(pos))
            return null;
        BlockEntity be = level.getBlockEntity(pos);
        return be instanceof PneumaticNodeBlockEntity node ? node : null;
    }
}
