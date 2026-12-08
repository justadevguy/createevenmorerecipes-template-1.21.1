package com.more_recipes.even_more_recipes.quartz.extras;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.kinetics.fan.AirCurrent;
import com.simibubi.create.content.kinetics.fan.IAirCurrentSource;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The Crystal Chimes' brain, server side only. Cost model: every 100 ticks (or after a neighbour changed) it looks
 * along the six axes for air current sources up to {@value #RANGE} blocks away (at most 72 block entity lookups) and
 * caches them; every 20 ticks it only asks those cached sources whether their current's bounds touch this block;
 * every other tick it does one integer compare. Checks are staggered by position so chimes do not all run together.
 */
public class CrystalChimesBlockEntity extends BlockEntity {
    public static final int RANGE = 12;
    private static final int CHECK = 20;
    private static final int RESCAN = 100;

    private final List<BlockPos> sources = new ArrayList<>();
    private boolean scanRequested = true;
    private long nextRing;

    public CrystalChimesBlockEntity(BlockPos pos, BlockState state) {
        super(QuartzExtras.CRYSTAL_CHIMES_BE.get(), pos, state);
    }

    public void requestScan() {
        scanRequested = true;
    }

    public void tick() {
        Level level = this.level;
        if (level == null)
            return;
        long time = level.getGameTime();
        boolean ringing = getBlockState().getValue(CrystalChimesBlock.RINGING);
        long shifted = time + Math.floorMod(worldPosition.asLong(), (long) CHECK);
        if (shifted % CHECK == 0) {
            if (scanRequested || shifted % RESCAN == 0) {
                scanRequested = false;
                scan(level);
            }
            boolean inCurrent = inCurrent(level);
            if (inCurrent != ringing) {
                ringing = inCurrent;
                level.setBlock(worldPosition, getBlockState().setValue(CrystalChimesBlock.RINGING, inCurrent), 3);
                nextRing = time;
            }
        }
        if (ringing && time >= nextRing) {
            nextRing = time + 20 + level.random.nextInt(21);
            level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.0f,
                0.6f + level.random.nextFloat() * 1.2f);
        }
    }

    /** Looks along the six axes for the first air current source in each (a full block stops the search). */
    private void scan(Level level) {
        sources.clear();
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        for (Direction dir : Direction.values()) {
            for (int i = 1; i <= RANGE; i++) {
                cursor.setWithOffset(worldPosition, dir.getStepX() * i, dir.getStepY() * i, dir.getStepZ() * i);
                if (!level.isLoaded(cursor))
                    break;
                if (level.getBlockEntity(cursor) instanceof IAirCurrentSource) {
                    sources.add(cursor.immutable());
                    break;
                }
                if (level.getBlockState(cursor).isCollisionShapeFullBlock(level, cursor))
                    break;
            }
        }
    }

    /** True if a cached source is running and its current's bounds cover this block. */
    private boolean inCurrent(Level level) {
        AABB me = new AABB(worldPosition);
        for (BlockPos pos : sources) {
            if (!level.isLoaded(pos) || !(level.getBlockEntity(pos) instanceof IAirCurrentSource source))
                continue;
            AirCurrent current = source.getAirCurrent();
            if (current != null && current.bounds.intersects(me))
                return true;
        }
        return false;
    }
}
