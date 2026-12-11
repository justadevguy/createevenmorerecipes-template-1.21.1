package com.more_recipes.even_more_recipes.fluids2.fracking;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

/** The chunks whose deposit has already had the one-time frack budget cut (saved with the level). */
public final class FrackedChunks extends SavedData {

    private static final String NAME = "createevenmorerecipes_fracked_chunks";
    private final LongOpenHashSet chunks = new LongOpenHashSet();

    public static FrackedChunks get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(FrackedChunks::new, FrackedChunks::load, null), NAME);
    }

    /** Marks the chunk; true the first time. */
    public boolean markIfNew(ChunkPos pos) {
        boolean added = chunks.add(pos.toLong());
        if (added)
            setDirty();
        return added;
    }

    private static FrackedChunks load(CompoundTag tag, HolderLookup.Provider registries) {
        FrackedChunks data = new FrackedChunks();
        for (long value : tag.getLongArray("Chunks"))
            data.chunks.add(value);
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray("Chunks", chunks.toLongArray());
        return tag;
    }
}
