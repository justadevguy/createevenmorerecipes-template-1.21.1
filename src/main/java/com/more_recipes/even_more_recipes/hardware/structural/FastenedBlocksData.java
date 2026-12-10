package com.more_recipes.even_more_recipes.hardware.structural;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Per-level set of block positions fastened with rivets or bolts.
 * Fastened blocks resist explosions and require sneaking to break, with zero per-tick cost.
 */
public final class FastenedBlocksData extends SavedData {

    private static final String NAME = "createevenmorerecipes_fastened_blocks";
    private static final String KEY = "Positions";
    private static final Factory<FastenedBlocksData> FACTORY =
        new Factory<>(FastenedBlocksData::new, FastenedBlocksData::load, null);

    private final LongOpenHashSet positions = new LongOpenHashSet();

    public static FastenedBlocksData get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    public boolean isFastened(BlockPos pos) {
        return positions.contains(pos.asLong());
    }

    public boolean fasten(BlockPos pos) {
        if (positions.add(pos.asLong())) {
            setDirty();
            return true;
        }
        return false;
    }

    public boolean unfasten(BlockPos pos) {
        if (positions.remove(pos.asLong())) {
            setDirty();
            return true;
        }
        return false;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putLongArray(KEY, positions.toLongArray());
        return tag;
    }

    private static FastenedBlocksData load(CompoundTag tag, HolderLookup.Provider registries) {
        FastenedBlocksData data = new FastenedBlocksData();
        for (long packed : tag.getLongArray(KEY)) {
            data.positions.add(packed);
        }
        return data;
    }
}
