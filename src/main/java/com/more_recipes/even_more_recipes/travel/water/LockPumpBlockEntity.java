package com.more_recipes.even_more_recipes.travel.water;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Fills or drains the walled chamber above it one layer at a time, and floats the boats in it up with the water. A layer
 * that is not walled in (more than {@link #MAX_CELLS} blocks) is never filled.
 */
public class LockPumpBlockEntity extends KineticBlockEntity {

    public static final int MAX_HEIGHT = 8;
    public static final int MAX_CELLS = 48;

    private int height = 3;
    /** Layers of water this pump keeps in the chamber, synced so the client can float its own boat. */
    private int filled;
    private int cooldown;
    private int minX, minZ, maxX, maxZ;

    public LockPumpBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    int cycleHeight() {
        height = height % MAX_HEIGHT + 1;
        notifyUpdate();
        return height;
    }

    @Override
    public void tick() {
        super.tick();
        boolean running = !isOverStressed() && Math.abs(getSpeed()) >= 16;
        if (!level.isClientSide && running && --cooldown <= 0) {
            cooldown = Math.max(10, (int) (1280 / Math.abs(getSpeed())));
            step();
        }
        if (filled > 0 && running)
            floatBoats();
    }

    private void step() {
        boolean fill = level.hasNeighborSignal(worldPosition);
        if (fill && filled < height)
            fillLayer(filled + 1);
        else if (filled > 0 && (!fill || filled > height))
            drainLayer(filled);
    }

    /** The open blocks of one layer that connect to the block above the pump, or empty when the layer is not walled in. */
    private Set<BlockPos> layer(int up) {
        Set<BlockPos> cells = new LinkedHashSet<>();
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>(List.of(worldPosition.above(up)));
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            if (!seen.add(pos))
                continue;
            BlockState state = level.getBlockState(pos);
            boolean open = state.is(Blocks.WATER) || state.canBeReplaced() && state.getFluidState().isEmpty();
            if (state.getBlock() instanceof LockGateBlock || !open)
                continue;
            cells.add(pos);
            if (cells.size() > MAX_CELLS)
                return Set.of();
            for (Direction side : Direction.Plane.HORIZONTAL)
                queue.add(pos.relative(side));
        }
        return cells;
    }

    private void fillLayer(int up) {
        Set<BlockPos> cells = layer(up);
        if (cells.isEmpty())
            return;
        if (up == 1) {
            minX = maxX = worldPosition.getX();
            minZ = maxZ = worldPosition.getZ();
        }
        for (BlockPos pos : cells) {
            minX = Math.min(minX, pos.getX());
            maxX = Math.max(maxX, pos.getX());
            minZ = Math.min(minZ, pos.getZ());
            maxZ = Math.max(maxZ, pos.getZ());
            level.setBlock(pos, Blocks.WATER.defaultBlockState(), Block.UPDATE_ALL);
        }
        filled = up;
        notifyUpdate();
    }

    private void drainLayer(int up) {
        for (BlockPos pos : layer(up))
            if (level.getBlockState(pos).is(Blocks.WATER))
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        filled = up - 1;
        notifyUpdate();
    }

    /** A boat left under rising water sinks and throws its rider out, so it is carried up to the surface. */
    private void floatBoats() {
        double surface = worldPosition.getY() + 1 + filled;
        Vec3 a = new Vec3(minX + 0.5, worldPosition.getY() + 1, minZ + 0.5);
        Vec3 b = new Vec3(maxX + 0.5, worldPosition.getY() + 1, maxZ + 0.5);
        double reach = Math.sqrt(a.distanceToSqr(b)) + 1;
        for (Boat boat : Boating.along(level, worldPosition, a, b, reach, 0.5, MAX_HEIGHT)) {
            if (!boat.isControlledByLocalInstance())
                continue;
            Vec3 local = SableCompat.toFrameOf(level, worldPosition, boat.position());
            if (local.x < minX || local.x > maxX + 1 || local.z < minZ || local.z > maxZ + 1
                || local.y >= surface - 0.2)
                continue;
            boat.setPos(boat.getX(), boat.getY() + Math.min(0.2, surface - 0.2 - local.y), boat.getZ());
            Vec3 motion = boat.getDeltaMovement();
            boat.setDeltaMovement(motion.x, Math.max(0, motion.y), motion.z);
        }
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Height", height);
        tag.putInt("Filled", filled);
        tag.putIntArray("Area", new int[] {minX - worldPosition.getX(), minZ - worldPosition.getZ(),
            maxX - worldPosition.getX(), maxZ - worldPosition.getZ()});
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        height = tag.contains("Height") ? tag.getInt("Height") : 3;
        filled = tag.getInt("Filled");
        int[] area = tag.getIntArray("Area");
        if (area.length == 4) {
            minX = worldPosition.getX() + area[0];
            minZ = worldPosition.getZ() + area[1];
            maxX = worldPosition.getX() + area[2];
            maxZ = worldPosition.getZ() + area[3];
        }
    }
}
