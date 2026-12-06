package com.more_recipes.even_more_recipes.infrastructure.signals;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.more_recipes.even_more_recipes.compat.sable.SableCompat;
import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The latched Emergency Stops of one level (saved level data, so latches survive a reload). The static API is the whole
 * interface of the Infrastructure mixin on {@code GeneratingKineticBlockEntity}: while {@link #isStopped} is true for a
 * generator its generated speed must be 0.
 */
public final class EStopRegistry extends SavedData {

    /** Stop range in blocks (centre to centre). */
    public static final int RANGE = 16;
    private static final String NAME = "createevenmorerecipes_estops";

    private final Set<BlockPos> latched = new HashSet<>();

    private static final SavedData.Factory<EStopRegistry> FACTORY =
        new SavedData.Factory<>(EStopRegistry::new, EStopRegistry::load, DataFixTypes.LEVEL);

    private static EStopRegistry get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(FACTORY, NAME);
    }

    /** True when any latched E-Stop is within {@link #RANGE} blocks of the generator. Cheap: server only, empty set exits at once. */
    public static boolean isStopped(Level level, BlockPos generatorPos) {
        if (!(level instanceof ServerLevel server))
            return false;
        Set<BlockPos> set = get(server).latched;
        if (set.isEmpty())
            return false;
        for (BlockPos stop : set)
            if (SableCompat.distanceSqr(level, stop, generatorPos) <= RANGE * RANGE)
                return true;
        return false;
    }

    /** Latches or unlatches the E-Stop at {@code pos} and refreshes every generator within range (loaded chunks only). */
    public static void setLatched(ServerLevel level, BlockPos pos, boolean latch) {
        EStopRegistry registry = get(level);
        BlockPos key = pos.immutable();
        if (latch ? !registry.latched.add(key) : !registry.latched.remove(key))
            return;
        registry.setDirty();
        refreshGenerators(level, key);
    }

    /** Calls {@code updateGeneratedRotation()} on every generator within {@link #RANGE} blocks of {@code pos} in loaded chunks. */
    public static void refreshGenerators(ServerLevel level, BlockPos pos) {
        List<GeneratingKineticBlockEntity> found = new ArrayList<>();
        for (int cx = (pos.getX() - RANGE) >> 4; cx <= (pos.getX() + RANGE) >> 4; cx++) {
            for (int cz = (pos.getZ() - RANGE) >> 4; cz <= (pos.getZ() + RANGE) >> 4; cz++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(cx, cz);
                if (chunk == null)
                    continue;
                for (BlockEntity be : chunk.getBlockEntities().values())
                    if (be instanceof GeneratingKineticBlockEntity generator
                        && SableCompat.distanceSqr(level, pos, be.getBlockPos()) <= RANGE * RANGE)
                        found.add(generator);
            }
        }
        for (GeneratingKineticBlockEntity generator : found)
            generator.updateGeneratedRotation();
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (BlockPos pos : latched)
            list.add(LongTag.valueOf(pos.asLong()));
        tag.put("Latched", list);
        return tag;
    }

    private static EStopRegistry load(CompoundTag tag, HolderLookup.Provider registries) {
        EStopRegistry registry = new EStopRegistry();
        for (Tag entry : tag.getList("Latched", Tag.TAG_LONG))
            registry.latched.add(BlockPos.of(((LongTag) entry).getAsLong()));
        return registry;
    }

    private EStopRegistry() {}
}
