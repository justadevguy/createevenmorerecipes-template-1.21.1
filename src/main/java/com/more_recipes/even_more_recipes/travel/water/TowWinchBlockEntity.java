package com.more_recipes.even_more_recipes.travel.water;

import java.util.ArrayList;
import java.util.List;

import com.more_recipes.even_more_recipes.travel.zip.CableAnchorBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Follows the cable from the anchor beside it (at each anchor, the straightest way on, never back) and tows the boats
 * under each span towards its far end. The server traces the line and syncs it, the player's client does the towing.
 */
public class TowWinchBlockEntity extends KineticBlockEntity {

    private static final int MAX_SPANS = 16;
    /** How far below the cable a boat is still hooked. */
    private static final double REACH_DOWN = 8;

    private final List<BlockPos> nodes = new ArrayList<>();
    private final List<Boolean> steel = new ArrayList<>();

    public TowWinchBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        setLazyTickRate(40);
    }

    @Override
    public void initialize() {
        super.initialize();
        trace();
    }

    @Override
    public void lazyTick() {
        super.lazyTick();
        trace();
    }

    private void trace() {
        if (level.isClientSide)
            return;
        List<BlockPos> found = new ArrayList<>();
        List<Boolean> kinds = new ArrayList<>();
        CableAnchorBlockEntity anchor = null;
        for (Direction side : Direction.values())
            if (anchor == null && level.getBlockEntity(worldPosition.relative(side)) instanceof CableAnchorBlockEntity a
                && !a.links().isEmpty())
                anchor = a;
        Vec3 heading = null;
        while (anchor != null && kinds.size() < MAX_SPANS) {
            BlockPos here = anchor.getBlockPos();
            if (found.isEmpty())
                found.add(here);
            CableAnchorBlockEntity.Link best = null;
            double score = -2;
            for (CableAnchorBlockEntity.Link link : anchor.links()) {
                BlockPos next = here.offset(link.offset());
                if (found.contains(next))
                    continue;
                Vec3 way = Vec3.atLowerCornerOf(link.offset()).normalize();
                double straight = heading == null ? 0 : way.dot(heading);
                if (straight > score) {
                    score = straight;
                    best = link;
                }
            }
            if (best == null)
                break;
            BlockPos next = here.offset(best.offset());
            heading = Vec3.atLowerCornerOf(best.offset()).normalize();
            found.add(next);
            kinds.add(best.steel());
            anchor = level.isLoaded(next) && level.getBlockEntity(next) instanceof CableAnchorBlockEntity a ? a : null;
        }
        if (!found.equals(nodes) || !kinds.equals(steel)) {
            nodes.clear();
            nodes.addAll(found);
            steel.clear();
            steel.addAll(kinds);
            sendData();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (isOverStressed() || Math.abs(getSpeed()) < 16 || level.hasNeighborSignal(worldPosition))
            return;
        for (int i = 0; i < steel.size(); i++) {
            double speed = Math.min(steel.get(i) ? 1.0 : 0.6, Math.abs(getSpeed()) / 256);
            Vec3 from = Vec3.atCenterOf(nodes.get(i));
            Vec3 to = Vec3.atCenterOf(nodes.get(i + 1));
            for (Boat boat : Boating.along(level, worldPosition, from, to, 2, REACH_DOWN, 1))
                Boating.steer(level, worldPosition, boat, from, to, speed);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        tag.putLongArray("Line", nodes.stream().mapToLong(p -> p.subtract(worldPosition).asLong()).toArray());
        byte[] kinds = new byte[steel.size()];
        for (int i = 0; i < kinds.length; i++)
            kinds[i] = (byte) (steel.get(i) ? 1 : 0);
        tag.putByteArray("Steel", kinds);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (!clientPacket)
            return;
        nodes.clear();
        for (long offset : tag.getLongArray("Line"))
            nodes.add(worldPosition.offset(BlockPos.of(offset)));
        steel.clear();
        for (byte kind : tag.getByteArray("Steel"))
            steel.add(kind != 0);
    }
}
