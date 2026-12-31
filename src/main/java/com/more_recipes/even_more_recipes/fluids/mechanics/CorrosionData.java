package com.more_recipes.even_more_recipes.fluids.mechanics;

import com.simibubi.create.AllParticleTypes;
import com.simibubi.create.content.fluids.particle.FluidParticleData;

import it.unimi.dsi.fastutil.longs.Long2ByteMap;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.fluids.FluidStack;
import org.joml.Vector3f;

/**
 * Corrosion stages of fluid blocks, per level: a sparse map of packed block positions to stage 1 (rusting),
 * 2 (leaking) or 3 (burst; the block is gone by then, so 3 is never stored). Entries are dropped when the block is
 * broken, patched, or (on the particle sweep) no longer a fluid block. Saved with the level.
 * <p>
 * Every {@link #SWEEP_INTERVAL} ticks the server sweeps the loaded entries and sends particles: rust dust for
 * stage 1, drips of the carried fluid for stage 2. The leak itself and stage changes happen on random ticks
 * ({@link FluidDecay}).
 */
public final class CorrosionData extends SavedData {

    public static final int RUSTING = 1;
    public static final int LEAKING = 2;
    public static final int BURST = 3;
    public static final int SWEEP_INTERVAL = 10;

    private static final String NAME = "createevenmorerecipes_corrosion";
    private static final DustParticleOptions RUST = new DustParticleOptions(new Vector3f(0.55f, 0.29f, 0.11f), 1.0f);

    private static final Factory<CorrosionData> FACTORY = new Factory<>(CorrosionData::new, CorrosionData::load, null);

    private final Long2ByteOpenHashMap stages = new Long2ByteOpenHashMap();
    /** Blocks armoured with a plated Ferrule or Collar (Bits & Bobs): they never advance a stage. */
    private final it.unimi.dsi.fastutil.longs.LongOpenHashSet plated = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();

    /** Blocks with a Tar Coating: mild corrosion does not touch them until they break. */
    private final it.unimi.dsi.fastutil.longs.LongOpenHashSet coated = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();

    public static CorrosionData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    public int stage(BlockPos pos) {
        return stages.get(pos.asLong());
    }

    /** Advances the stage by one and returns the new stage (3 = burst, not stored). */
    public int advance(BlockPos pos) {
        long key = pos.asLong();
        int next = stages.get(key) + 1;
        if (next >= BURST)
            stages.remove(key);
        else
            stages.put(key, (byte) next);
        setDirty();
        return next;
    }

    /** Lowers the stage by one (a Pipeline Pig scrubbing the pipe); returns whether anything changed. */
    public boolean reduce(BlockPos pos) {
        long key = pos.asLong();
        int stage = stages.get(key);
        if (stage <= 0)
            return false;
        if (stage == 1)
            stages.remove(key);
        else
            stages.put(key, (byte) (stage - 1));
        setDirty();
        return true;
    }

    public boolean isLeaking(BlockPos pos) {
        return stages.get(pos.asLong()) >= LEAKING;
    }

    public boolean isLeaking(long packedPos) {
        return stages.get(packedPos) >= LEAKING;
    }

    public boolean isEmpty() {
        return stages.isEmpty();
    }

    public void clear(BlockPos pos) {
        boolean changed = stages.remove(pos.asLong()) != 0;
        changed |= plated.remove(pos.asLong());
        changed |= coated.remove(pos.asLong());
        if (changed)
            setDirty();
    }

    /** Armours the block (and clears its corrosion): a plated clamp resists every corrosive fluid until the block breaks. */
    public void plate(BlockPos pos) {
        stages.remove(pos.asLong());
        plated.add(pos.asLong());
        setDirty();
    }

    public boolean isPlated(BlockPos pos) {
        return !plated.isEmpty() && plated.contains(pos.asLong());
    }

    /** Stops a leak and scrapes the rust off (Oakum); a plating or coating stays. */
    public void seal(BlockPos pos) {
        if (stages.remove(pos.asLong()) != 0)
            setDirty();
    }

    public void coat(BlockPos pos) {
        coated.add(pos.asLong());
        setDirty();
    }

    public boolean isCoated(BlockPos pos) {
        return coated.contains(pos.asLong());
    }

    /** Particle sweep, and cleanup of entries whose block is no longer a watched fluid block. */
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % SWEEP_INTERVAL != 0)
            return;
        CorrosionData data = level.getDataStorage().get(FACTORY, NAME);
        if (data == null || data.stages.isEmpty())
            return;
        RandomSource random = level.random;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        ObjectIterator<Long2ByteMap.Entry> it = data.stages.long2ByteEntrySet().iterator();
        while (it.hasNext()) {
            Long2ByteMap.Entry entry = it.next();
            pos.set(entry.getLongKey());
            if (!level.isLoaded(pos))
                continue;
            if (!FluidDecay.handles(level.getBlockState(pos).getBlock())) {
                it.remove();
                data.setDirty();
                continue;
            }
            if (random.nextFloat() > 0.4f)
                continue;
            double x = pos.getX() + 0.2 + random.nextDouble() * 0.6;
            double z = pos.getZ() + 0.2 + random.nextDouble() * 0.6;
            if (entry.getByteValue() >= LEAKING) {
                FluidStack fluid = FluidDecay.flowingFluid(level, pos);
                if (!fluid.isEmpty() && !FluidHazards.isGas(fluid))
                    level.sendParticles(new FluidParticleData(AllParticleTypes.FLUID_DRIP.get(), fluid), x,
                        pos.getY() + 0.05, z, 1, 0, 0, 0, 0);
                else
                    level.sendParticles(RUST, x, pos.getY() + 0.1, z, 2, 0.1, 0.05, 0.1, 0);
            } else {
                level.sendParticles(RUST, x, pos.getY() + 0.3 + random.nextDouble() * 0.4, z, 1, 0.05, 0.05, 0.05,
                    0);
            }
        }
    }

    /** A broken block takes its corrosion with it. */
    public static void onBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && FluidDecay.handles(event.getState().getBlock())) {
            CorrosionData data =
                level.getDataStorage().get(FACTORY, NAME);
            if (data != null)
                data.clear(event.getPos());
        }
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (Long2ByteMap.Entry entry : stages.long2ByteEntrySet()) {
            CompoundTag e = new CompoundTag();
            e.putLong("Pos", entry.getLongKey());
            e.putByte("Stage", entry.getByteValue());
            list.add(e);
        }
        tag.put("Stages", list);
        tag.putLongArray("Plated", plated.toLongArray());
        tag.putLongArray("Coated", coated.toLongArray());
        return tag;
    }

    private static CorrosionData load(CompoundTag tag, HolderLookup.Provider registries) {
        CorrosionData data = new CorrosionData();
        for (Tag t : tag.getList("Stages", Tag.TAG_COMPOUND)) {
            CompoundTag e = (CompoundTag) t;
            byte stage = e.getByte("Stage");
            if (stage > 0 && stage < BURST)
                data.stages.put(e.getLong("Pos"), stage);
        }
        for (long pos : tag.getLongArray("Plated"))
            data.plated.add(pos);
        for (long pos : tag.getLongArray("Coated"))
            data.coated.add(pos);
        return data;
    }
}
